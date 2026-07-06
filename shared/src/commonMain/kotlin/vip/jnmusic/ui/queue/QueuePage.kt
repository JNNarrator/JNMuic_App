package vip.jnmusic.ui.queue

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.coroutines.launch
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
import vip.jnmusic.data.QueueRepository
import vip.jnmusic.data.TrackSummaryDTO

@Page("queue")
class QueuePage : Pager() {
    private var isLoading: Boolean by observable(true)
    private var errorText: String by observable("")
    private val queue by observableList<TrackSummaryDTO>()

    override fun pageDidAppear() {
        super.pageDidAppear()
        loadQueue(reset = true)
    }

    private fun loadQueue(reset: Boolean = false) {
        lifecycleScope.launch {
            if (reset) {
                isLoading = true
                errorText = ""
                queue.clear()
            }
            try {
                val res = QueueRepository().get()
                if (res.success && res.data != null) {
                    queue.clear()
                    queue.addAll(res.data!!.map { it.track })
                } else {
                    errorText = res.error?.message ?: "加载队列失败"
                }
            } catch (e: Exception) {
                errorText = e.message ?: "网络错误"
            }
            isLoading = false
        }
    }

    private fun openDetail(trackId: String) {
        val data = JSONObject().apply { put("trackId", trackId) }
        acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage("detail", data)
    }

    private fun playNext(trackId: String, index: Int) {
        lifecycleScope.launch {
            try {
                val items = queue.mapIndexed { position, item ->
                    vip.jnmusic.data.QueueItemRequest(item.trackId, position)
                }
                QueueRepository().replace(items)
            } catch (_: Exception) { }
            openDetail(trackId)
        }
    }

    override fun body(): ViewBuilder = {
        val self = this@QueuePage
        View {
            attr { flex(1f); backgroundColor(0xFFFFF6E9L) }
            View {
                attr { paddingTop(50f); paddingLeft(20f); paddingRight(20f); paddingBottom(12f); flexDirectionRow(); justifyContentSpaceBetween(); alignItemsCenter() }
                Text {
                    attr {
                        text("播放队列")
                        fontSize(24f); fontWeightBold(); color(0xFF333333L)
                    }
                }
                View {
                    attr {
                        width(96f); height(32f); borderRadius(16f)
                        backgroundColor(0xFFA0E7E5L)
                        justifyContentCenter(); alignItemsCenter()
                    }
                    event { click { self.loadQueue(reset = true) } }
                    Text { attr { text("刷新"); fontSize(13f); fontWeightBold(); color(0xFFFFFFFFL) } }
                }
            }
            vif({ self.isLoading }) {
                View {
                    attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                    Text { attr { text("加载中..."); fontSize(14f); color(0xFF999999L) } }
                }
            }
            velse {
                vif({ self.errorText.isNotEmpty() }) {
                    View {
                        attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                        Text { attr { text("⚠️ ${self.errorText}"); fontSize(14f); color(0xFFFF6B6BL); marginBottom(12f) } }
                        View {
                            attr {
                                width(120f); height(36f); borderRadius(18f)
                                backgroundColor(0xFFA0E7E5L)
                                justifyContentCenter(); alignItemsCenter()
                            }
                            event { click { self.loadQueue(reset = true) } }
                            Text { attr { text("重试"); fontSize(14f); fontWeightBold(); color(0xFFFFFFFFL) } }
                        }
                    }
                }
                velse {
                    vif({ self.queue.isEmpty() }) {
                        View {
                            attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                            Text { attr { text("播放队列为空"); fontSize(14f); color(0xFF999999L) } }
                        }
                    }
                    velse {
                        List {
                            attr { flex(1f) }
                            vforLazy({ self.queue }) { item, index, _ ->
                                View {
                                    attr { flexDirectionRow(); paddingLeft(20f); paddingRight(20f); paddingTop(10f); paddingBottom(10f); alignItemsCenter() }
                                    event { click { self.playNext(item.trackId, index) } }
                                    View {
                                        attr { width(28f); justifyContentCenter(); alignItemsCenter() }
                                        Text { attr { text("${index + 1}"); fontSize(13f); color(0xFF999999L) } }
                                    }
                                    vif({ !item.coverUrl.isNullOrEmpty() }) {
                                        Image {
                                            attr {
                                                width(52f); height(52f); borderRadius(8f); marginLeft(8f)
                                                src(item.coverUrl ?: "")
                                            }
                                        }
                                    }
                                    velse {
                                        View {
                                            attr {
                                                width(52f); height(52f); borderRadius(8f); marginLeft(8f)
                                                backgroundColor(0xFFA0E7E5L)
                                                justifyContentCenter(); alignItemsCenter()
                                            }
                                            Text { attr { text("🎵"); fontSize(24f) } }
                                        }
                                    }
                                    View {
                                        attr { flex(1f); marginLeft(12f) }
                                        Text { attr { text(item.name); fontSize(15f); fontWeightBold(); color(0xFF333333L) } }
                                        Text { attr { text("${item.artist} · ${item.album}"); fontSize(12f); color(0xFF999999L); marginTop(2f) } }
                                    }
                                    View {
                                        attr {
                                            width(32f); height(32f); borderRadius(16f)
                                            backgroundColor(0xFFFFB3C6L)
                                            justifyContentCenter(); alignItemsCenter()
                                        }
                                        Text { attr { text("▶"); fontSize(12f); color(0xFFFFFFFFL) } }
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
