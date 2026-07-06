package vip.jnmusic.ui.home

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
import vip.jnmusic.data.TrackRepository
import vip.jnmusic.data.TrackSummaryDTO
import vip.jnmusic.player.PlaybackController
import vip.jnmusic.ui.icons.Icon
import vip.jnmusic.ui.icons.IconName

@Page("home")
class HomePage : Pager() {
    private var isLoading: Boolean by observable(true)
    private var errorText: String by observable("")
    private val trackList by observableList<TrackSummaryDTO>()

    override fun pageDidAppear() {
        super.pageDidAppear()
        loadData()
    }

    private fun loadData() {
        addNextTickTask {
            try {
                val result = runBlocking { TrackRepository().browse(page = 1, pageSize = 30) }
                if (result.success && result.data != null) {
                    trackList.clear()
                    trackList.addAll(result.data!!.items)
                } else {
                    errorText = result.error?.message ?: "加载失败"
                }
            } catch (e: Exception) {
                errorText = e.message ?: "网络错误"
            }
            isLoading = false
        }
    }

    private fun openPlayer(index: Int) {
        // 用整个列表做队列，从当前项开始播放，然后跳转播放器页
        PlaybackController.instance.playFromSummaries(trackList.toList(), index)
        val trackId = trackList[index].trackId
        val data = JSONObject().apply { put("trackId", trackId) }
        acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage("player", data)
    }

    private fun openSearch() { acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage("search") }

    override fun body(): ViewBuilder = {
        val self = this@HomePage
        View {
            attr { flex(1f); backgroundColor(0xFFFFF6E9L) }
            View {
                attr { flexDirectionRow(); alignItemsCenter(); paddingTop(50f); paddingLeft(20f); paddingRight(20f); paddingBottom(12f) }
                View { attr { flex(1f) }
                    Text { attr { text("发现好听的"); fontSize(14f); color(0xFF999999L) } }
                    Text { attr { text("JNMusic"); fontSize(26f); fontWeightBold(); color(0xFF333333L) } }
                }
                View {
                    attr { width(40f); height(40f); borderRadius(20f); backgroundColor(0xFFFFB3C6L); justifyContentCenter(); alignItemsCenter() }
                    event { click { self.openSearch() } }
                    Icon(IconName.SEARCH, size = 20f, color = 0xFFFFFFFFL, strokeWidth = 2.4f)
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
                        View {
                            attr { flexDirectionRow(); alignItemsCenter(); paddingLeft(18f); paddingRight(18f); height(36f); borderRadius(18f); backgroundColor(0xFFA0E7E5L); justifyContentCenter() }
                            event { click { self.loadData() } }
                            Icon(IconName.RETRY, size = 16f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                            Text { attr { text("重试"); fontSize(14f); fontWeightBold(); color(0xFFFFFFFFL); marginLeft(6f) } }
                        }
                    }
                }
                velse {
                    List { attr { flex(1f) }
                        vforLazy({ self.trackList }) { item, index, _ ->
                            View {
                                attr { flexDirectionRow(); paddingLeft(20f); paddingRight(20f); paddingTop(8f); paddingBottom(8f); alignItemsCenter() }
                                event { click { self.openPlayer(index) } }
                                View { attr { width(28f); justifyContentCenter(); alignItemsCenter() }
                                    Text { attr { text("${index + 1}"); fontSize(13f); color(0xFF999999L) } }
                                }
                                vif({ !item.coverUrl.isNullOrEmpty() }) {
                                    Image { attr { width(52f); height(52f); borderRadius(12f); marginLeft(6f); src(item.coverUrl ?: "") } }
                                }
                                velse {
                                    View { attr { width(52f); height(52f); borderRadius(12f); marginLeft(6f); backgroundColor(0xFFA0E7E5L); justifyContentCenter(); alignItemsCenter() }
                                        Icon(IconName.MUSIC, size = 28f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                                    }
                                }
                                View { attr { flex(1f); marginLeft(12f) }
                                    Text { attr { text(item.name); fontSize(15f); fontWeightBold(); color(0xFF333333L) } }
                                    Text { attr { text("${item.artist} · ${item.album}"); fontSize(12f); color(0xFF999999L); marginTop(2f) } }
                                }
                                View { attr { width(34f); height(34f); borderRadius(17f); backgroundColor(0xFFFFB3C6L); justifyContentCenter(); alignItemsCenter() }
                                    Icon(IconName.PLAY, size = 14f, color = 0xFFFFFFFFL)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
