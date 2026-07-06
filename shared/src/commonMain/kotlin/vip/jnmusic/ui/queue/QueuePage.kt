package vip.jnmusic.ui.queue

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.directives.velse
import com.tencent.kuikly.core.directives.vforLazy
import com.tencent.kuikly.core.directives.vif
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.reactive.handler.observableList
import com.tencent.kuikly.core.views.Image
import com.tencent.kuikly.core.views.List
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import kotlinx.coroutines.runBlocking
import vip.jnmusic.data.QueueRepository
import vip.jnmusic.data.TrackDTO
import vip.jnmusic.player.PlaybackController
import vip.jnmusic.ui.icons.Icon
import vip.jnmusic.ui.icons.IconName

@Page("queue")
class QueuePage : Pager() {
    private var isLoading: Boolean by observable(true)
    private var errorText: String by observable("")
    private val queue by observableList<TrackDTO>()

    override fun pageDidAppear() {
        super.pageDidAppear()
        loadQueue(reset = true)
    }

    private fun loadQueue(reset: Boolean = false) {
        addNextTickTask {
            if (reset) { isLoading = true; errorText = ""; queue.clear() }
            try {
                val res = runBlocking { QueueRepository().get() }
                if (res.success && res.data != null) {
                    queue.clear()
                    queue.addAll(res.data!!.mapNotNull { it.track })
                } else {
                    errorText = res.error?.message ?: "加载队列失败"
                }
            } catch (e: Exception) {
                errorText = e.message ?: "网络错误"
            }
            isLoading = false
        }
    }

    private fun openPlayer(index: Int) {
        val list = queue.toList()
        if (index !in list.indices) return
        PlaybackController.instance.playFromTracks(list, index)
        val data = JSONObject().apply { put("trackId", list[index].trackId) }
        acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage("player", data)
    }

    private fun removeFromQueue(trackId: String, index: Int) {
        addNextTickTask {
            try {
                runBlocking { QueueRepository().remove(trackId) }
                queue.removeAt(index)
            } catch (_: Exception) { }
        }
    }

    override fun body(): ViewBuilder = {
        val self = this@QueuePage
        View {
            attr { flex(1f); backgroundColor(0xFFFFF6E9L) }
            View { attr { paddingTop(50f); paddingLeft(20f); paddingRight(20f); paddingBottom(12f); flexDirectionRow(); justifyContentSpaceBetween(); alignItemsCenter() }
                View { attr { flexDirectionRow(); alignItemsCenter() }
                    Icon(IconName.LIST, size = 20f, color = 0xFF333333L, strokeWidth = 2.2f)
                    Text { attr { text("播放队列"); fontSize(24f); fontWeightBold(); color(0xFF333333L); marginLeft(8f) } }
                }
                vif({ !self.isLoading }) { Text { attr { text("${self.queue.size} 首"); fontSize(13f); color(0xFF999999L) } } }
            }
            vif({ self.isLoading }) {
                View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                    Text { attr { text("加载中..."); fontSize(14f); color(0xFF999999L) } }
                }
            }
            velse {
                vif({ self.errorText.isNotEmpty() }) {
                    View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                        View { attr { flexDirectionRow(); alignItemsCenter(); marginBottom(12f) }
                            Icon(IconName.WARNING, size = 18f, color = 0xFFFF6B6BL)
                            Text { attr { text(self.errorText); fontSize(14f); color(0xFFFF6B6BL); marginLeft(8f) } }
                        }
                        View { attr { flexDirectionRow(); alignItemsCenter(); paddingLeft(18f); paddingRight(18f); height(36f); borderRadius(18f); backgroundColor(0xFFA0E7E5L); justifyContentCenter() }
                            event { click { self.loadQueue(true) } }
                            Icon(IconName.RETRY, size = 16f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                            Text { attr { text("重试"); fontSize(14f); fontWeightBold(); color(0xFFFFFFFFL); marginLeft(6f) } }
                        }
                    }
                }
                velse {
                    vif({ self.queue.isEmpty() }) {
                        View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                            Icon(IconName.LIST, size = 48f, color = 0xFFCCCCCCL, strokeWidth = 2f)
                            Text { attr { text("播放队列为空"); fontSize(14f); color(0xFF999999L); marginTop(12f) } }
                        }
                    }
                    velse {
                        List { attr { flex(1f) }
                            vforLazy({ self.queue }) { item, index, _ ->
                                View { attr { flexDirectionRow(); paddingLeft(20f); paddingRight(20f); paddingTop(8f); paddingBottom(8f); alignItemsCenter() }
                                    event { click { self.openPlayer(index) } }
                                    View { attr { width(28f); justifyContentCenter(); alignItemsCenter() }
                                        Text { attr { text("${index + 1}"); fontSize(13f); color(0xFF999999L) } }
                                    }
                                    vif({ !item.coverUrl.isNullOrEmpty() }) {
                                        Image { attr { width(52f); height(52f); borderRadius(12f); marginLeft(8f); src(item.coverUrl ?: "") } }
                                    }
                                    velse {
                                        View { attr { width(52f); height(52f); borderRadius(12f); marginLeft(8f); backgroundColor(0xFFA0E7E5L); justifyContentCenter(); alignItemsCenter() }
                                            Icon(IconName.MUSIC, size = 28f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                                        }
                                    }
                                    View { attr { flex(1f); marginLeft(12f) }
                                        Text { attr { text(item.name); fontSize(15f); fontWeightBold(); color(0xFF333333L) } }
                                        Text { attr { text("${item.artist} · ${item.album}"); fontSize(12f); color(0xFF999999L); marginTop(2f) } }
                                    }
                                    View { attr { width(32f); height(32f); borderRadius(16f); backgroundColor(0xFFFF6B6BL); justifyContentCenter(); alignItemsCenter() }
                                        event { click { self.removeFromQueue(item.trackId, index) } }
                                        Icon(IconName.CLOSE, size = 14f, color = 0xFFFFFFFFL, strokeWidth = 2.4f)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
