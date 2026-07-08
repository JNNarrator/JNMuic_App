package vip.jnmusic.ui.player

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.Color
import com.tencent.kuikly.core.base.Size
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.directives.velse
import com.tencent.kuikly.core.directives.vif
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.timer.Timer
import com.tencent.kuikly.core.views.Slider
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import vip.jnmusic.data.TrackDTO
import vip.jnmusic.player.LoopMode
import vip.jnmusic.player.PlaybackController
import vip.jnmusic.ui.icons.Icon
import vip.jnmusic.ui.icons.IconName
import vip.jnmusic.ui.components.NavigationBar

@Page("player")
class PlayerPage : Pager() {
    private val controller = PlaybackController.instance

    private var trackName: String by observable(controller.currentTrack()?.name ?: "")
    private var trackArtist: String by observable(controller.currentTrack()?.artist ?: "")
    private var isPlaying: Boolean by observable(controller.isPlaying())
    private var progress: Float by observable(0f)
    private var currentSec: Double by observable(0.0)
    private var durationSec: Double by observable(0.0)
    private var errorText: String by observable(controller.errorTextFlow.value)
    private var loopMode: LoopMode by observable(controller.loopMode())
    private var isSeeking: Boolean by observable(false)
    private var pendingSeek: Float = 0f
    private var hasTrack: Boolean by observable(controller.currentTrack() != null)

    private val progressTimer = Timer()

    override fun pageDidAppear() {
        super.pageDidAppear()
        val requestedId = pageData.params.optString("trackId")
        val current = controller.currentTrack()
        if (requestedId.isNotEmpty() && (current == null || current.trackId != requestedId)) {
            addNextTickTask { controller.playTrackId(requestedId) }
        }
        syncFromController()
        progressTimer.schedule(0, 500) {
            syncFromController()
        }
    }

    override fun pageDidDisappear() {
        super.pageDidDisappear()
        progressTimer.cancel()
    }

    private fun syncFromController() {
        val t = controller.currentTrack()
        hasTrack = t != null
        trackName = t?.name ?: ""
        trackArtist = t?.artist ?: ""
        isPlaying = controller.isPlaying()
        loopMode = controller.loopMode()
        errorText = controller.errorTextFlow.value
        val dur = controller.player.durationSec()
        durationSec = dur
        val pos = controller.player.currentPositionSec()
        currentSec = pos
        if (!isSeeking) {
            progress = if (dur > 0.0) (pos / dur).toFloat().coerceIn(0f, 1f) else 0f
        }
    }

    private fun doPrev() {
        controller.prev()
        addNextTickTask { syncFromController() }
    }

    private fun doNext() {
        controller.next()
        addNextTickTask { syncFromController() }
    }

    private fun doSeek(fraction: Float) {
        val f = fraction.coerceIn(0f, 1f)
        controller.seekFraction(f)
        progress = f
        if (durationSec > 0.0) {
            currentSec = durationSec * f.toDouble()
        }
        isSeeking = false
    }

    private fun formatTime(sec: Double): String {
        if (sec.isNaN() || sec <= 0.0) return "00:00"
        val total = sec.toInt()
        val m = total / 60
        val s = total % 60
        val ms = if (m < 10) "0$m" else "$m"
        val ss = if (s < 10) "0$s" else "$s"
        return "$ms:$ss"
    }

    private fun loopLabel(mode: LoopMode): String = when (mode) {
        LoopMode.LIST -> "列表循环"
        LoopMode.SINGLE -> "单曲循环"
        LoopMode.SHUFFLE -> "随机播放"
    }

    override fun body(): ViewBuilder = {
        val self = this@PlayerPage
        View {
            attr { flex(1f); backgroundColor(0xFFFFF6E9L) }
            vif({ self.errorText.isNotEmpty() && !self.hasTrack }) {
                View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                    View { attr { flexDirectionRow(); alignItemsCenter(); marginBottom(12f) }
                        Icon(IconName.WARNING, size = 18f, color = 0xFFFF6B6BL)
                        Text { attr { text(self.errorText); fontSize(14f); color(0xFFFF6B6BL); marginLeft(8f) } }
                    }
                    View {
                        attr { flexDirectionRow(); alignItemsCenter(); paddingLeft(18f); paddingRight(18f); height(36f); borderRadius(18f); backgroundColor(0xFFA0E7E5L); justifyContentCenter() }
                        event { click {
                            val id = self.pageData.params.optString("trackId")
                            if (id.isNotEmpty()) self.controller.playTrackId(id)
                            self.syncFromController()
                        } }
                        Icon(IconName.RETRY, size = 16f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                        Text { attr { text("重试"); fontSize(14f); fontWeightBold(); color(0xFFFFFFFFL); marginLeft(6f) } }
                    }
                }
            }
            // Navigation bar
            velse {
                vif({ self.hasTrack }) {
                    View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                        View { attr { width(200f); height(200f); borderRadius(20f); backgroundColor(0xFFA0E7E5L); justifyContentCenter(); alignItemsCenter(); marginBottom(24f) }
                            Icon(IconName.MUSIC, size = 80f, color = 0xFFFFFFFFL, strokeWidth = 2.0f)
                        }
                        Text { attr { text(self.trackName); fontSize(20f); fontWeightBold(); color(0xFF333333L); textAlignCenter(); marginLeft(24f); marginRight(24f) } }
                        Text { attr { text(self.trackArtist); fontSize(14f); color(0xFF999999L); marginTop(6f) } }
                    }
                    View { attr { paddingLeft(24f); paddingRight(24f); paddingBottom(40f) }
                        Slider {
                            attr {
                                width(320f)
                                height(28f)
                                trackThickness(6f)
                                thumbSize(Size(14f, 14f))
                                trackColor(Color(0x30FFB3C6))
                                progressColor(Color(0xFFFFB3C6))
                                thumbColor(Color(0xFFFFB3C6))
                                currentProgress(self.progress)
                            }
                            event {
                                beginDragSlider {
                                    self.isSeeking = true
                                }
                                progressDidChanged { value ->
                                    self.pendingSeek = value
                                    if (self.durationSec > 0.0) {
                                        self.currentSec = self.durationSec * value.toDouble()
                                    }
                                }
                                endDragSlider {
                                    self.doSeek(self.pendingSeek)
                                }
                            }
                        }
                        View { attr { flexDirectionRow(); justifyContentSpaceBetween(); marginTop(6f) }
                            Text { attr { text(self.formatTime(self.currentSec)); fontSize(11f); color(0xFF999999L) } }
                            Text { attr { text(self.formatTime(self.durationSec)); fontSize(11f); color(0xFF999999L) } }
                        }
                        View { attr { flexDirectionRow(); alignItemsCenter(); justifyContentSpaceAround(); marginTop(20f) }
                            View {
                                attr { flexDirectionRow(); alignItemsCenter(); justifyContentCenter(); width(44f); height(44f); borderRadius(22f); backgroundColor(0xFFFFFFFFL) }
                                event { click { self.controller.toggleLoopMode(); self.loopMode = self.controller.loopMode() } }
                                vif({ self.loopMode == LoopMode.LIST }) {
                                    Icon(IconName.REPEAT, size = 20f, color = 0xFF666666L, strokeWidth = 2.0f)
                                }
                                vif({ self.loopMode == LoopMode.SINGLE }) {
                                    Icon(IconName.REPEAT_ONE, size = 20f, color = 0xFF666666L, strokeWidth = 2.0f)
                                }
                                vif({ self.loopMode == LoopMode.SHUFFLE }) {
                                    Icon(IconName.SHUFFLE, size = 20f, color = 0xFF666666L, strokeWidth = 2.0f)
                                }
                            }
                            View {
                                attr { width(48f); height(48f); borderRadius(24f); backgroundColor(0xFFFFFFFFL); justifyContentCenter(); alignItemsCenter() }
                                event { click { self.doPrev() } }
                                Icon(IconName.PREV, size = 22f, color = 0xFF333333L)
                            }
                            View {
                                attr { width(64f); height(64f); borderRadius(32f); backgroundColor(0xFFFFB3C6L); justifyContentCenter(); alignItemsCenter() }
                                event { click { self.controller.togglePlay(); self.syncFromController() } }
                                vif({ self.isPlaying }) {
                                    Icon(IconName.PAUSE, size = 26f, color = 0xFFFFFFFFL)
                                }
                                velse {
                                    Icon(IconName.PLAY, size = 26f, color = 0xFFFFFFFFL)
                                }
                            }
                            View {
                                attr { width(48f); height(48f); borderRadius(24f); backgroundColor(0xFFFFFFFFL); justifyContentCenter(); alignItemsCenter() }
                                event { click { self.doNext() } }
                                Icon(IconName.NEXT, size = 22f, color = 0xFF333333L)
                            }
                            View {
                                attr { width(44f); height(44f); borderRadius(22f); backgroundColor(0xFFFFFFFFL); justifyContentCenter(); alignItemsCenter() }
                                event { click { } }
                                Icon(IconName.LIST, size = 18f, color = 0xFF666666L, strokeWidth = 2f)
                            }
                        }
                        View { attr { alignItemsCenter(); marginTop(10f) }
                            Text { attr { text(self.loopLabel(self.loopMode)); fontSize(11f); color(0xFFAAAAAAL) } }
                        }
                    }
                }
            }
            // Navigation bar
            NavigationBar.render(self, "home")()
        }
    }
}
