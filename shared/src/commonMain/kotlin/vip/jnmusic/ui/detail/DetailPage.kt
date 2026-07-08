package vip.jnmusic.ui.detail

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.directives.velse
import com.tencent.kuikly.core.directives.vif
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.timer.Timer
import com.tencent.kuikly.core.views.Image
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import vip.jnmusic.data.TrackDTO
import vip.jnmusic.player.PlaybackController
import vip.jnmusic.ui.icons.Icon
import vip.jnmusic.ui.icons.IconName

@Page("detail")
class DetailPage : Pager() {
    private val controller = PlaybackController.instance

    private var track: TrackDTO? by observable(null)
    private var errorText: String by observable("")
    private var isPlaying: Boolean by observable(false)

    private val syncTimer = Timer()

    override fun pageDidAppear() {
        super.pageDidAppear()
        val trackId = pageData.params.optString("trackId")
        if (trackId.isNotEmpty()) {
            loadTrack(trackId)
        } else {
            errorText = "缺少歌曲 ID"
        }
        syncTimer.schedule(0, 500) {
            syncFromController()
        }
    }

    override fun pageDidDisappear() {
        super.pageDidDisappear()
        syncTimer.cancel()
    }

    private fun syncFromController() {
        val current = controller.currentTrack()
        if (current != null && track != null && current.trackId == track!!.trackId) {
            isPlaying = controller.isPlaying()
            errorText = controller.errorTextFlow.value
        }
    }

    private fun loadTrack(trackId: String) {
        addNextTickTask {
            errorText = ""
            controller.playTrackId(trackId)
            // 延迟一下再检查状态，给异步加载一些时间
            addNextTickTask {
                val current = controller.currentTrack()
                if (current != null && current.trackId == trackId) {
                    track = current
                    isPlaying = controller.isPlaying()
                }
                errorText = controller.errorTextFlow.value
            }
        }
    }

    private fun playPause() {
        if (isPlaying) {
            controller.pause()
        } else {
            controller.resume()
        }
        isPlaying = controller.isPlaying()
    }

    private fun openPlayer() {
        val data = JSONObject().apply { put("trackId", track?.trackId) }
        acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage("player", data)
    }

    override fun body(): ViewBuilder = {
        val self = this@DetailPage
        View {
            attr { flex(1f); backgroundColor(0xFFFFF6E9L) }
            vif({ self.errorText.isNotEmpty() }) {
                View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                    View { attr { flexDirectionRow(); alignItemsCenter(); marginBottom(12f) }
                        Icon(IconName.WARNING, size = 18f, color = 0xFFFF6B6BL)
                        Text { attr { text(self.errorText); fontSize(14f); color(0xFFFF6B6BL); marginLeft(8f) } }
                    }
                    View { attr { flexDirectionRow(); alignItemsCenter(); paddingLeft(18f); paddingRight(18f); height(36f); borderRadius(18f); backgroundColor(0xFFA0E7E5L); justifyContentCenter() }
                        event { click { self.loadTrack(self.pageData.params.optString("trackId")) } }
                        Icon(IconName.RETRY, size = 16f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                        Text { attr { text("重试"); fontSize(14f); fontWeightBold(); color(0xFFFFFFFFL); marginLeft(6f) } }
                    }
                }
            }
            velse {
                vif({ self.controller.currentTrack() != null }) {
                    val t = self.controller.currentTrack()!!
                    // 如果还没有 track 引用，同步一下
                    if (self.track == null) self.track = t
                    View { attr { flex(1f); justifyContentCenter(); alignItemsCenter(); paddingTop(60f) }
                        vif({ !t.coverUrl.isNullOrEmpty() }) {
                            Image { attr { width(260f); height(260f); borderRadius(24f); marginBottom(28f); src(t.coverUrl ?: "") } }
                        }
                        velse {
                            View { attr { width(260f); height(260f); borderRadius(24f); backgroundColor(0xFFA0E7E5L); justifyContentCenter(); alignItemsCenter(); marginBottom(28f) }
                                Icon(IconName.MUSIC, size = 110f, color = 0xFFFFFFFFL, strokeWidth = 2.0f)
                            }
                        }
                        Text { attr { text(t.name); fontSize(24f); fontWeightBold(); color(0xFF333333L); marginBottom(6f) } }
                        Text { attr { text("${t.artist} · ${t.album}"); fontSize(14f); color(0xFF777777L); marginBottom(8f) } }
                        Text { attr { text("${t.duration} 秒"); fontSize(13f); color(0xFF999999L) } }
                    }
                    View { attr { paddingLeft(24f); paddingRight(24f); paddingBottom(48f); flexDirectionRow(); justifyContentSpaceAround(); alignItemsCenter() }
                        View { attr { flexDirectionRow(); alignItemsCenter(); justifyContentCenter(); width(130f); height(44f); borderRadius(22f); backgroundColor(0xFFFFFFFFL) }
                            event { click { self.playPause() } }
                            vif({ self.isPlaying }) {
                                Icon(IconName.PAUSE, size = 16f, color = 0xFFFFB3C6L)
                            }
                            velse {
                                Icon(IconName.PLAY, size = 16f, color = 0xFFFFB3C6L)
                            }
                            Text { attr { text(if (self.isPlaying) "暂停" else "播放"); fontSize(16f); fontWeightBold(); color(0xFFFFB3C6L); marginLeft(6f) } }
                        }
                        View { attr { flexDirectionRow(); alignItemsCenter(); justifyContentCenter(); width(130f); height(44f); borderRadius(22f); backgroundColor(0xFFFFB3C6L) }
                            event { click { self.openPlayer() } }
                            Text { attr { text("全屏播放"); fontSize(16f); fontWeightBold(); color(0xFFFFFFFFL); marginRight(6f) } }
                            Icon(IconName.ARROW_RIGHT, size = 14f, color = 0xFFFFFFFFL, strokeWidth = 2.4f)
                        }
                    }
                }
            }
        }
    }
}
