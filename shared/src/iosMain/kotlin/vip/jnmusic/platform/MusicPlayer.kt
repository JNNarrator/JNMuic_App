@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package vip.jnmusic.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.play
import platform.AVFoundation.pause
import platform.AVFoundation.seekToTime
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSURL

actual class MusicPlayer {
    private val _stateFlow = MutableStateFlow(PlayerState.IDLE)
    actual val stateFlow: StateFlow<PlayerState> = _stateFlow

    private var player: AVPlayer? = null

    actual fun setSource(url: String) {
        _stateFlow.value = PlayerState.LOADING
        val nsUrl = NSURL.URLWithString(url) ?: return
        player = AVPlayer.playerWithURL(nsUrl)
    }

    actual fun play() {
        player?.play()
        _stateFlow.value = PlayerState.PLAYING
    }

    actual fun pause() {
        player?.pause()
        _stateFlow.value = PlayerState.PAUSED
    }

    actual fun seek(ms: Long) {
        player?.seekToTime(CMTimeMakeWithSeconds(ms.toDouble() / 1000.0, 1))
    }

    actual fun release() {
        player?.pause()
        player = null
        _stateFlow.value = PlayerState.IDLE
    }
}
