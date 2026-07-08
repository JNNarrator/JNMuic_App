package vip.jnmusic.ui.home

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.directives.velse
import com.tencent.kuikly.core.directives.vforLazy
import com.tencent.kuikly.core.directives.vif
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.reactive.handler.observableList
import com.tencent.kuikly.core.views.List
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import kotlinx.coroutines.runBlocking
import vip.jnmusic.data.TrackRepository
import vip.jnmusic.data.TrackWithUrlDTO
import vip.jnmusic.player.PlaybackController
import vip.jnmusic.ui.components.MiniPlayerBar
import vip.jnmusic.ui.components.NavigationBar
import vip.jnmusic.ui.icons.Icon
import vip.jnmusic.ui.icons.IconName

@Page("home")
class HomePage : Pager() {
    private var isLoading: Boolean by observable(true)
    private var errorText: String by observable("")
    private val trackWithUrlList by observableList<TrackWithUrlDTO>()
    private var loopModeVersion: Int by observable(0)  // 用于触发UI更新
    private val miniPlayer = MiniPlayerBar(this) { loopModeVersion++ }
    private var hasAttemptedLoad: Boolean by observable(false)

    override fun pageDidAppear() {
        super.pageDidAppear()
        loadData()
        miniPlayer.startSync()
    }

    override fun pageDidDisappear() {
        super.pageDidDisappear()
        miniPlayer.stopSync()
    }

    private fun loadData() {
        addNextTickTask {
            try {
                val result = runBlocking { TrackRepository().browseForApp(page = 1, pageSize = 30) }
                if (result.success && result.data != null) {
                    trackWithUrlList.clear()
                    trackWithUrlList.addAll(result.data!!.items)
                    errorText = ""
                } else {
                    errorText = "加载失败，请点击重试"
                }
            } catch (e: Exception) {
                errorText = "无法连接服务器，请检查网络后点击重试"
            }
            isLoading = false
            hasAttemptedLoad = true
        }
    }

    private fun playTrack(index: Int) {
        PlaybackController.instance.playFromTracksWithUrl(trackWithUrlList.toList(), index)
    }

    override fun body(): ViewBuilder = {
        val self = this@HomePage
        View {
            attr { flex(1f); backgroundColor(0xFFFFF6E9L) }
            // Header
            View {
                attr { flexDirectionRow(); alignItemsCenter(); paddingTop(50f); paddingLeft(20f); paddingRight(20f); paddingBottom(12f) }
                View { attr { flex(1f) }
                    Text { attr { text("发现好听的"); fontSize(14f); color(0xFF999999L) } }
                    Text { attr { text("JNMusic"); fontSize(26f); fontWeightBold(); color(0xFF333333L) } }
                }
            }
            // Content
            vif({ self.isLoading }) {
                View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                    Text { attr { text("加载中..."); fontSize(14f); color(0xFF999999L) } }
                }
            }
            velse {
                vif({ self.errorText.isNotEmpty() && self.hasAttemptedLoad }) {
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
                        vforLazy({ self.trackWithUrlList }) { item, index, _ ->
                            View {
                                attr { flexDirectionRow(); paddingLeft(20f); paddingRight(20f); paddingTop(8f); paddingBottom(8f); alignItemsCenter() }
                                event { click { self.playTrack(index) } }
                                View { attr { width(28f); justifyContentCenter(); alignItemsCenter() }
                                    Text { attr { text("${index + 1}"); fontSize(13f); color(0xFF999999L) } }
                                }
                                View { attr { width(52f); height(52f); borderRadius(12f); marginLeft(6f); backgroundColor(0xFFA0E7E5L); justifyContentCenter(); alignItemsCenter() }
                                    Icon(IconName.MUSIC, size = 28f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                                }
                                View { attr { flex(1f); marginLeft(12f) }
                                    Text { attr { text(item.name); fontSize(15f); fontWeightBold(); color(0xFF333333L) } }
                                    Text { attr { text(item.artist); fontSize(12f); color(0xFF999999L); marginTop(2f) } }
                                }
                            }
                        }
                    }
                }
            }
            // Mini player bar
            self.miniPlayer.render()()
            // Navigation bar
            NavigationBar.render(self, "home")()
        }
    }
}
