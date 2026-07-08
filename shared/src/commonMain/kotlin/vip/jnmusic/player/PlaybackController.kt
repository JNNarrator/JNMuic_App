package vip.jnmusic.player

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import vip.jnmusic.app.AppConfig
import vip.jnmusic.data.HistoryRepository
import vip.jnmusic.data.MediaUrlDTO
import vip.jnmusic.data.QueueItemRequest
import vip.jnmusic.data.QueueRepository
import vip.jnmusic.data.TrackDTO
import vip.jnmusic.data.TrackRepository
import vip.jnmusic.data.TrackSummaryDTO
import vip.jnmusic.data.TrackWithUrlDTO
import vip.jnmusic.platform.MusicPlayer
import vip.jnmusic.platform.NowPlayingMeta
import vip.jnmusic.platform.PlayerState

enum class LoopMode { LIST, SINGLE, SHUFFLE }

/**
 * 全应用共享的播放控制器：管理播放队列、当前曲目、循环模式和播放器实例。
 * UI 层通过 [instance] 获取全局单例；不同页面共享同一 MusicPlayer 与队列状态。
 */
class PlaybackController private constructor() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _queue = MutableStateFlow<List<TrackDTO>>(emptyList())
    val queueFlow: StateFlow<List<TrackDTO>> = _queue

    private val _currentIndex = MutableStateFlow(-1)
    val currentIndexFlow: StateFlow<Int> = _currentIndex

    private val _currentTrack = MutableStateFlow<TrackDTO?>(null)
    val currentTrackFlow: StateFlow<TrackDTO?> = _currentTrack

    private val _isPlaying = MutableStateFlow(false)
    val isPlayingFlow: StateFlow<Boolean> = _isPlaying

    private val _loopMode = MutableStateFlow(LoopMode.LIST)
    val loopModeFlow: StateFlow<LoopMode> = _loopMode

    private val _errorText = MutableStateFlow("")
    val errorTextFlow: StateFlow<String> = _errorText

    val player: MusicPlayer = MusicPlayer()

    private var remoteBound = false
    private val shuffleHistory = mutableListOf<Int>()
    private val mediaUrlCache = mutableMapOf<String, String>()

    init {
        player.setOnCompletion {
            handleTrackCompletion()
        }
    }

    private fun ensureRemote() {
        if (remoteBound) return
        player.setRemoteHandlers(
            onPlay = { resume() },
            onPause = { pause() },
            onNext = { next() },
            onPrev = { prev() },
            onSeek = { sec -> player.seek((sec * 1000).toLong()) }
        )
        remoteBound = true
    }

    fun currentTrack(): TrackDTO? = _currentTrack.value
    fun queue(): List<TrackDTO> = _queue.value
    fun loopMode(): LoopMode = _loopMode.value
    fun isPlaying(): Boolean = _isPlaying.value
    fun currentIndex(): Int = _currentIndex.value

    fun setLoopMode(mode: LoopMode) {
        _loopMode.value = mode
    }

    fun toggleLoopMode() {
        _loopMode.value = when (_loopMode.value) {
            LoopMode.LIST -> LoopMode.SINGLE
            LoopMode.SINGLE -> LoopMode.SHUFFLE
            LoopMode.SHUFFLE -> LoopMode.LIST
        }
    }

    fun playFromSummaries(items: List<TrackSummaryDTO>, index: Int) {
        val tracks = items.map { it.toTrack() }
        playFromTracks(tracks, index)
    }

    fun playFromTracksWithUrl(items: List<TrackWithUrlDTO>, index: Int) {
        if (items.isEmpty() || index !in items.indices) return
        // Cache media URLs from the APP endpoint to avoid redundant requests
        for (item in items) {
            if (!item.mediaUrl.isNullOrEmpty()) {
                mediaUrlCache[item.trackId] = item.mediaUrl!!
            }
        }
        val tracks = items.map { it.toTrack() }
        _queue.value = tracks
        shuffleHistory.clear()
        scope.launch {
            try {
                QueueRepository().replace(tracks.mapIndexed { i, t ->
                    QueueItemRequest(t.trackId, i)
                })
            } catch (_: Throwable) {}
        }
        playIndex(index)
    }

    private fun TrackWithUrlDTO.toTrack(): TrackDTO = TrackDTO(
        trackId = trackId,
        name = name,
        artist = artist,
        format = format,
        fileSize = fileSize
    )

    fun playFromTracks(items: List<TrackDTO>, index: Int) {
        if (items.isEmpty() || index !in items.indices) return
        _queue.value = items
        shuffleHistory.clear()
        scope.launch {
            try {
                QueueRepository().replace(items.mapIndexed { i, t ->
                    QueueItemRequest(t.trackId, i)
                })
            } catch (_: Throwable) {}
        }
        playIndex(index)
    }

    fun playSingle(track: TrackDTO) {
        val queueList = _queue.value
        val existingIdx = queueList.indexOfFirst { it.trackId == track.trackId }
        if (existingIdx >= 0) {
            playIndex(existingIdx)
        } else {
            _queue.value = listOf(track)
            playIndex(0)
        }
    }

    fun playTrackId(trackId: String) {
        _errorText.value = ""
        scope.launch {
            try {
                val detailRes = TrackRepository().detail(trackId)
                if (!detailRes.success || detailRes.data == null) {
                    _errorText.value = detailRes.error?.message ?: "歌曲不存在"
                    return@launch
                }
                playSingle(detailRes.data)
            } catch (e: Throwable) {
                _errorText.value = e.message ?: "加载失败"
            }
        }
    }

    fun playIndex(index: Int) {
        val list = _queue.value
        if (index !in list.indices) return
        _currentIndex.value = index
        val track = list[index]
        _currentTrack.value = track
        loadAndPlay(track)
    }

    private fun loadAndPlay(track: TrackDTO) {
        _errorText.value = ""
        scope.launch {
            try {
                // Use cached media URL if available (from /tracks/app endpoint)
                val cachedUrl = mediaUrlCache[track.trackId]
                val mediaUrl: String = if (cachedUrl != null) {
                    cachedUrl
                } else {
                    val mediaRes = TrackRepository().mediaUrl(track.trackId)
                    if (!mediaRes.success || mediaRes.data == null) {
                        _errorText.value = mediaRes.error?.message ?: "无法获取播放地址"
                        _isPlaying.value = false
                        return@launch
                    }
                    mediaRes.data.mediaUrl
                }
                player.setSource(AppConfig.rewriteMediaUrl(mediaUrl))
                player.play()
                _isPlaying.value = true
                ensureRemote()
                pushNowPlaying(track)
                try {
                    HistoryRepository().record(track.trackId)
                } catch (_: Throwable) {}
            } catch (e: Throwable) {
                _errorText.value = e.message ?: "加载失败"
                _isPlaying.value = false
            }
        }
    }

    fun togglePlay() {
        if (_currentTrack.value == null) return
        if (_isPlaying.value) pause() else resume()
    }

    fun pause() {
        player.pause()
        _isPlaying.value = false
    }

    fun resume() {
        if (_currentTrack.value == null) return
        player.play()
        _isPlaying.value = true
    }

    fun seekMs(ms: Long) {
        player.seek(ms)
    }

    fun seekFraction(fraction: Float) {
        val dur = player.durationSec()
        if (dur <= 0.0) return
        val ms = (dur * fraction.coerceIn(0f, 1f) * 1000).toLong()
        player.seek(ms)
    }

    fun next() {
        val list = _queue.value
        if (list.isEmpty()) return
        val cur = _currentIndex.value
        val nextIdx = when (_loopMode.value) {
            LoopMode.SINGLE -> if (cur < 0) 0 else (cur + 1) % list.size
            LoopMode.LIST -> if (cur < 0) 0 else (cur + 1) % list.size
            LoopMode.SHUFFLE -> pickShuffleIndex(cur, list.size)
        }
        playIndex(nextIdx)
    }

    fun prev() {
        val list = _queue.value
        if (list.isEmpty()) return
        val cur = _currentIndex.value
        val prevIdx = when (_loopMode.value) {
            LoopMode.SINGLE -> cur.coerceAtLeast(0)
            LoopMode.LIST -> if (cur <= 0) list.size - 1 else cur - 1
            LoopMode.SHUFFLE -> {
                if (shuffleHistory.size >= 2) {
                    shuffleHistory.removeAt(shuffleHistory.lastIndex)
                    shuffleHistory.last()
                } else pickShuffleIndex(cur, list.size)
            }
        }
        playIndex(prevIdx)
    }

    private fun pickShuffleIndex(cur: Int, size: Int): Int {
        if (size <= 1) return 0
        var candidate = (0 until size).random()
        var guard = 0
        while (candidate == cur && guard < 6) {
            candidate = (0 until size).random()
            guard++
        }
        shuffleHistory.add(candidate)
        return candidate
    }

    private fun handleTrackCompletion() {
        val mode = _loopMode.value
        val list = _queue.value
        val cur = _currentIndex.value
        when (mode) {
            LoopMode.SINGLE -> playIndex(cur)
            LoopMode.LIST -> {
                if (list.isEmpty()) {
                    _isPlaying.value = false
                    return
                }
                playIndex((cur + 1) % list.size)
            }
            LoopMode.SHUFFLE -> playIndex(pickShuffleIndex(cur, list.size))
        }
    }

    private fun pushNowPlaying(track: TrackDTO) {
        val meta = NowPlayingMeta(
            title = track.name,
            artist = track.artist,
            album = track.album,
            coverUrl = track.coverUrl,
            durationSec = track.duration.toDouble()
        )
        player.setNowPlaying(meta)
    }

    fun state(): PlayerState = player.stateFlow.value

    companion object {
        val instance: PlaybackController by lazy { PlaybackController() }
    }
}

private fun TrackSummaryDTO.toTrack(): TrackDTO = TrackDTO(
    trackId = trackId,
    name = name,
    artist = artist,
    album = album,
    coverUrl = coverUrl,
    duration = duration
)
