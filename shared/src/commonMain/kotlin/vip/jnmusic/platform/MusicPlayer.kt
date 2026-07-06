package vip.jnmusic.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class PlayerState { IDLE, LOADING, PLAYING, PAUSED, ERROR }

expect class MusicPlayer {
    val stateFlow: StateFlow<PlayerState>
    fun setSource(url: String)
    fun play()
    fun pause()
    fun seek(ms: Long)
    fun release()
}
