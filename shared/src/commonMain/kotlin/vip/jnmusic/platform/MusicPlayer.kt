package vip.jnmusic.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class PlayerState { IDLE, LOADING, PLAYING, PAUSED, COMPLETED, ERROR }

/**
 * 播放器锁屏 / 控制中心元数据。
 */
data class NowPlayingMeta(
    val title: String,
    val artist: String,
    val album: String,
    val coverUrl: String?,
    val durationSec: Double
)

/**
 * 跨平台音乐播放器。iOS 端基于 AVPlayer，Android 端在集成阶段再补。
 */
expect class MusicPlayer() {
    val stateFlow: StateFlow<PlayerState>

    /** 当前秒（浮点） */
    fun currentPositionSec(): Double
    /** 当前源时长（秒），未就绪返回 0 */
    fun durationSec(): Double

    fun setSource(url: String)
    fun play()
    fun pause()
    fun seek(ms: Long)
    fun release()

    /** 播放结束回调（一次性 or 多次触发都可，由平台层保证被调用） */
    fun setOnCompletion(callback: () -> Unit)

    /** 更新锁屏 / 控制中心显示的元数据 */
    fun setNowPlaying(meta: NowPlayingMeta)

    /** 绑定锁屏 / 控制中心的远程命令 */
    fun setRemoteHandlers(
        onPlay: () -> Unit,
        onPause: () -> Unit,
        onNext: () -> Unit,
        onPrev: () -> Unit,
        onSeek: (Double) -> Unit
    )
}
