package vip.jnmusic.ui.components

import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.directives.velse
import com.tencent.kuikly.core.directives.vif
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.timer.Timer
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import vip.jnmusic.player.LoopMode
import vip.jnmusic.player.PlaybackController
import vip.jnmusic.ui.icons.Icon
import vip.jnmusic.ui.icons.IconName

/**
 * Persistent mini player bar with next track and loop mode.
 */
class MiniPlayerBar(private val pager: Pager, private val onLoopModeChanged: () -> Unit = {}) {
    private val controller = PlaybackController.instance

    private var trackName: String by observable("未播放")
    private var trackArtist: String by observable("")
    private var isPlaying: Boolean by observable(false)
    private var hasTrack: Boolean by observable(false)
    private var loopMode: LoopMode by observable(controller.loopMode())
    private var isNavigating: Boolean = false

    private val syncTimer = Timer()

    fun startSync() {
        syncFromController()
        syncTimer.schedule(0, 1000) {
            syncFromController()
        }
    }

    fun stopSync() {
        syncTimer.cancel()
    }

    private fun syncFromController() {
        val t = controller.currentTrack()
        hasTrack = t != null
        trackName = t?.name ?: "未播放"
        trackArtist = t?.artist ?: ""
        isPlaying = controller.isPlaying()
        val newLoopMode = controller.loopMode()
        if (loopMode != newLoopMode) {
            loopMode = newLoopMode
            onLoopModeChanged()
        }
    }

    fun openPlayer() {
        if (!hasTrack) return
        if (isNavigating) return
        isNavigating = true
        val t = controller.currentTrack() ?: return
        val data = JSONObject().apply { put("trackId", t.trackId) }
        pager.acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage("player", data)
    }

    private fun doNext() {
        controller.next()
        syncFromController()
    }

    private fun toggleLoop() {
        controller.toggleLoopMode()
        loopMode = controller.loopMode()
        onLoopModeChanged()
    }

    private fun loopIcon(): String = when (loopMode) {
        LoopMode.LIST -> IconName.REPEAT
        LoopMode.SINGLE -> IconName.REPEAT_ONE
        LoopMode.SHUFFLE -> IconName.SHUFFLE
    }

    fun render(): ViewBuilder = {
        val self = this@MiniPlayerBar
        View {
            attr {
                flexDirectionRow()
                alignItemsCenter()
                height(64f)
                paddingLeft(12f)
                paddingRight(12f)
                backgroundColor(0xFFFFFFFFL)
            }
            // Album art - click to open player
            View {
                attr {
                    width(44f)
                    height(44f)
                    borderRadius(8f)
                    backgroundColor(0xFFA0E7E5L)
                    justifyContentCenter()
                    alignItemsCenter()
                    marginRight(10f)
                }
                event { click { self.openPlayer() } }
                Icon(IconName.MUSIC, size = 22f, color = 0xFFFFFFFFL, strokeWidth = 2.0f)
            }
            // Track info - click to open player
            View {
                attr { flex(1f); marginRight(8f) }
                event { click { self.openPlayer() } }
                Text {
                    attr {
                        text(self.trackName)
                        fontSize(13f)
                        fontWeightBold()
                        color(0xFF333333L)
                    }
                }
                Text {
                    attr {
                        text(self.trackArtist)
                        fontSize(11f)
                        color(0xFF999999L)
                        marginTop(1f)
                    }
                }
            }
            // Loop mode button
            View {
                attr {
                    width(32f)
                    height(32f)
                    borderRadius(16f)
                    justifyContentCenter()
                    alignItemsCenter()
                    marginRight(4f)
                }
                event { click { self.toggleLoop() } }
                Icon(self.loopIcon(), size = 16f, color = 0xFF666666L, strokeWidth = 2.0f)
            }
            // Play/Pause button
            View {
                attr {
                    width(36f)
                    height(36f)
                    borderRadius(18f)
                    backgroundColor(0xFFFFB3C6L)
                    justifyContentCenter()
                    alignItemsCenter()
                    marginRight(4f)
                }
                event {
                    click {
                        self.controller.togglePlay()
                        self.isPlaying = self.controller.isPlaying()
                    }
                }
                vif({ self.isPlaying }) {
                    Icon(IconName.PAUSE, size = 16f, color = 0xFFFFFFFFL)
                }
                velse {
                    Icon(IconName.PLAY, size = 16f, color = 0xFFFFFFFFL)
                }
            }
            // Next track button
            View {
                attr {
                    width(32f)
                    height(32f)
                    borderRadius(16f)
                    justifyContentCenter()
                    alignItemsCenter()
                }
                event { click { self.doNext() } }
                Icon(IconName.NEXT, size = 18f, color = 0xFF333333L)
            }
        }
    }
}
