package vip.jnmusic.ui.history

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
import vip.jnmusic.data.HistoryRepository
import vip.jnmusic.data.TrackDTO
import vip.jnmusic.player.PlaybackController
import vip.jnmusic.ui.icons.Icon
import vip.jnmusic.ui.icons.IconName

@Page("history")
class HistoryPage : Pager() {
    private var isLoading: Boolean by observable(true)
    private var errorText: String by observable("")
    private val items by observableList<TrackDTO>()

    override fun pageDidAppear() {
        super.pageDidAppear()
        loadHistory()
    }

    private fun loadHistory() {
        addNextTickTask {
            isLoading = true
            errorText = ""
            try {
                val res = runBlocking { HistoryRepository().list(1, 50) }
                if (res.success && res.data != null) {
                    items.clear()
                    items.addAll(res.data!!.items.mapNotNull { it.track })
                } else {
                    errorText = res.error?.message ?: "加载历史失败"
                }
            } catch (e: Exception) {
                errorText = e.message ?: "网络错误"
            }
            isLoading = false
        }
    }

    private fun openPlayer(index: Int) {
        val list = items.toList()
        if (index !in list.indices) return
        PlaybackController.instance.playFromTracks(list, index)
        val data = JSONObject().apply { put("trackId", list[index].trackId) }
        acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage("player", data)
    }

    private fun clearHistory() {
        addNextTickTask {
            try {
                runBlocking { HistoryRepository().clear() }
                items.clear()
            } catch (_: Exception) { }
        }
    }

    override fun body(): ViewBuilder = {
        val self = this@HistoryPage
        View {
            attr { flex(1f); backgroundColor(0xFFFFF6E9L) }
            View { attr { paddingTop(50f); paddingLeft(20f); paddingRight(20f); paddingBottom(12f); flexDirectionRow(); justifyContentSpaceBetween(); alignItemsCenter() }
                View { attr { flexDirectionRow(); alignItemsCenter() }
                    Icon(IconName.CLOCK, size = 20f, color = 0xFF333333L, strokeWidth = 2.2f)
                    Text { attr { text("听歌历史"); fontSize(24f); fontWeightBold(); color(0xFF333333L); marginLeft(8f) } }
                }
                View { attr { flexDirectionRow(); alignItemsCenter(); paddingLeft(12f); paddingRight(14f); height(32f); borderRadius(16f); backgroundColor(0xFFFF6B6BL); justifyContentCenter() }
                    event { click { self.clearHistory() } }
                    Icon(IconName.TRASH, size = 14f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                    Text { attr { text("清空"); fontSize(13f); fontWeightBold(); color(0xFFFFFFFFL); marginLeft(4f) } }
                }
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
                            event { click { self.loadHistory() } }
                            Icon(IconName.RETRY, size = 16f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                            Text { attr { text("重试"); fontSize(14f); fontWeightBold(); color(0xFFFFFFFFL); marginLeft(6f) } }
                        }
                    }
                }
                velse {
                    vif({ self.items.isEmpty() }) {
                        View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                            Icon(IconName.CLOCK, size = 48f, color = 0xFFCCCCCCL)
                            Text { attr { text("还没有播放记录"); fontSize(14f); color(0xFF999999L); marginTop(12f) } }
                        }
                    }
                    velse {
                        List { attr { flex(1f) }
                            vforLazy({ self.items }) { item, index, _ ->
                                View { attr { flexDirectionRow(); paddingLeft(20f); paddingRight(20f); paddingTop(10f); paddingBottom(10f); alignItemsCenter() }
                                    event { click { self.openPlayer(index) } }
                                    View { attr { width(28f); justifyContentCenter(); alignItemsCenter() }
                                        Icon(IconName.CLOCK, size = 16f, color = 0xFFAAAAAAL, strokeWidth = 1.8f)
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
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
