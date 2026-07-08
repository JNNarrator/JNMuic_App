@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package vip.jnmusic.platform

import kotlinx.cinterop.ObjCAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.seekToTime
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL
import platform.MediaPlayer.MPMediaItemPropertyAlbumTitle
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyPlaybackDuration
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoCenter
import platform.MediaPlayer.MPNowPlayingInfoPropertyElapsedPlaybackTime
import platform.MediaPlayer.MPNowPlayingInfoPropertyPlaybackRate
import platform.MediaPlayer.MPRemoteCommandCenter
import platform.MediaPlayer.MPRemoteCommandEvent
import platform.MediaPlayer.MPRemoteCommandHandlerStatusSuccess
import platform.MediaPlayer.MPChangePlaybackPositionCommandEvent
actual class MusicPlayer actual constructor() {
    private val _stateFlow = MutableStateFlow(PlayerState.IDLE)
    actual val stateFlow: StateFlow<PlayerState> = _stateFlow

    private var player: AVPlayer? = null
    private var completionCallback: (() -> Unit)? = null
    private var pendingMeta: NowPlayingMeta? = null

    private var onPlay: (() -> Unit)? = null
    private var onPause: (() -> Unit)? = null
    private var onNext: (() -> Unit)? = null
    private var onPrev: (() -> Unit)? = null
    private var onSeek: ((Double) -> Unit)? = null

    private var remoteBound = false
    private var currentObservedItem: AVPlayerItem? = null

    init {
        ensureAudioSession()
    }

    private fun ensureAudioSession() {
        try {
            val session = AVAudioSession.sharedInstance()
            session.setCategory(AVAudioSessionCategoryPlayback, null)
            session.setActive(true, null)
        } catch (_: Throwable) {
            // 忽略：非致命，锁屏控制不可用不影响本地播放
        }
    }

    actual fun currentPositionSec(): Double {
        val p = player ?: return 0.0
        val t = CMTimeGetSeconds(p.currentTime())
        return if (t.isNaN() || t.isInfinite()) 0.0 else t
    }

    actual fun durationSec(): Double {
        val item = player?.currentItem ?: return 0.0
        val t = CMTimeGetSeconds(item.duration)
        return if (t.isNaN() || t.isInfinite()) 0.0 else t
    }

    actual fun setSource(url: String) {
        _stateFlow.value = PlayerState.LOADING
        val nsUrl = NSURL.URLWithString(url) ?: run {
            _stateFlow.value = PlayerState.ERROR
            return
        }
        val item = AVPlayerItem.playerItemWithURL(nsUrl)
        if (player == null) {
            player = AVPlayer.playerWithPlayerItem(item)
        } else {
            player!!.replaceCurrentItemWithPlayerItem(item)
        }
        removeEndObserver()
        currentObservedItem = item
        NSNotificationCenter.defaultCenter.addObserverForName(
            name = AVPlayerItemDidPlayToEndTimeNotification,
            `object` = item,
            queue = NSOperationQueue.mainQueue,
            usingBlock = { _ ->
                _stateFlow.value = PlayerState.COMPLETED
                completionCallback?.invoke()
            }
        )
    }

    private fun removeEndObserver() {
        currentObservedItem?.let {
            NSNotificationCenter.defaultCenter.removeObserver(
                observer = this,
                name = AVPlayerItemDidPlayToEndTimeNotification,
                `object` = it
            )
        }
        currentObservedItem = null
    }

    actual fun play() {
        player?.play()
        _stateFlow.value = PlayerState.PLAYING
        refreshNowPlaying()
    }

    actual fun pause() {
        player?.pause()
        _stateFlow.value = PlayerState.PAUSED
        refreshNowPlaying()
    }

    actual fun seek(ms: Long) {
        val cm = CMTimeMakeWithSeconds(ms.toDouble() / 1000.0, 1_000_000)
        player?.seekToTime(cm)
        refreshNowPlaying()
    }

    actual fun release() {
        player?.pause()
        removeEndObserver()
        player?.replaceCurrentItemWithPlayerItem(null)
        _stateFlow.value = PlayerState.IDLE
        clearNowPlaying()
    }

    actual fun setOnCompletion(callback: () -> Unit) {
        completionCallback = callback
    }

    actual fun setNowPlaying(meta: NowPlayingMeta) {
        println("[MusicPlayer] setNowPlaying called: title=${meta.title}, artist=${meta.artist}")
        pendingMeta = meta
        val info = mutableMapOf<Any?, Any>()
        info[MPMediaItemPropertyTitle] = meta.title
        info[MPMediaItemPropertyArtist] = meta.artist
        info[MPMediaItemPropertyAlbumTitle] = meta.album
        info[MPMediaItemPropertyPlaybackDuration] = meta.durationSec
        info[MPNowPlayingInfoPropertyElapsedPlaybackTime] = currentPositionSec()
        info[MPNowPlayingInfoPropertyPlaybackRate] = if (_stateFlow.value == PlayerState.PLAYING) 1.0 else 0.0
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = info as Map<Any?, *>
    }

    private fun refreshNowPlaying() {
        println("[MusicPlayer] refreshNowPlaying called")
        pendingMeta?.let { setNowPlaying(it) }
    }

    private fun clearNowPlaying() {
        MPNowPlayingInfoCenter.defaultCenter().nowPlayingInfo = null
    }

    actual fun setRemoteHandlers(
        onPlay: () -> Unit,
        onPause: () -> Unit,
        onNext: () -> Unit,
        onPrev: () -> Unit,
        onSeek: (Double) -> Unit
    ) {
        this.onPlay = onPlay
        println("[MusicPlayer] setRemoteHandlers called")
        this.onPause = onPause
        this.onNext = onNext
        this.onPrev = onPrev
        this.onSeek = onSeek
        if (remoteBound) return
        val center = MPRemoteCommandCenter.sharedCommandCenter()
        center.playCommand.setEnabled(true)
        center.playCommand.addTargetWithHandler { _ ->
            this.onPlay?.invoke()
            MPRemoteCommandHandlerStatusSuccess
        }
        center.pauseCommand.setEnabled(true)
        center.pauseCommand.addTargetWithHandler { _ ->
            this.onPause?.invoke()
            MPRemoteCommandHandlerStatusSuccess
        }
        center.nextTrackCommand.setEnabled(true)
        center.nextTrackCommand.addTargetWithHandler { _ ->
            this.onNext?.invoke()
            MPRemoteCommandHandlerStatusSuccess
        }
        center.previousTrackCommand.setEnabled(true)
        center.previousTrackCommand.addTargetWithHandler { _ ->
            this.onPrev?.invoke()
            MPRemoteCommandHandlerStatusSuccess
        }
        center.changePlaybackPositionCommand.setEnabled(true)
        center.changePlaybackPositionCommand.addTargetWithHandler { evt ->
            val e = evt as? MPChangePlaybackPositionCommandEvent
            if (e != null) this.onSeek?.invoke(e.positionTime)
            MPRemoteCommandHandlerStatusSuccess
        }
        remoteBound = true
    }
}
