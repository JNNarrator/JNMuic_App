package vip.jnmusic.ui

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.coroutines.launch
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import vip.jnmusic.data.TrackRepository

@Page("router")
class RouterPage : Pager() {
    private var statusText: String by observable("JNMusic 启动中…")
    private var subText: String by observable("正在连接后端服务")

    override fun pageDidAppear() {
        super.pageDidAppear()
        lifecycleScope.launch {
            try {
                val repo = TrackRepository()
                val result = repo.browse(page = 1, pageSize = 5)
                if (result.success && result.data != null) {
                    val count = result.data.items.size
                    statusText = "JNMusic 就绪"
                    subText = "已加载 $count 首歌曲"
                } else {
                    statusText = "后端响应异常"
                    subText = result.error?.message ?: "未知错误"
                }
            } catch (e: Exception) {
                statusText = "无法连接后端"
                subText = e.message ?: "网络错误"
            }
        }
    }

    private fun openHome() {
        acquireModule<RouterModule>(RouterModule.MODULE_NAME)
            .openPage("home")
    }

    private fun openFavorites() {
        acquireModule<RouterModule>(RouterModule.MODULE_NAME)
            .openPage("favorites")
    }

    private fun openHistory() {
        acquireModule<RouterModule>(RouterModule.MODULE_NAME)
            .openPage("history")
    }

    private fun openQueue() {
        acquireModule<RouterModule>(RouterModule.MODULE_NAME)
            .openPage("queue")
    }

    override fun body(): ViewBuilder = {
        val self = this@RouterPage
        View {
            attr {
                flex(1f)
                justifyContentCenter()
                alignItemsCenter()
                backgroundColor(0xFFFFF6E9L)
            }
            View {
                attr {
                    width(120f); height(120f)
                    borderRadius(60f)
                    backgroundColor(0xFFFFB3C6L)
                    justifyContentCenter()
                    alignItemsCenter()
                    marginBottom(24f)
                }
                Text {
                    attr {
                        text("🎵")
                        fontSize(60f)
                    }
                }
            }
            Text {
                attr {
                    text("JNMusic")
                    fontSize(28f)
                    fontWeightBold()
                    color(0xFF333333L)
                    marginBottom(8f)
                }
            }
            Text {
                attr {
                    text(self.statusText)
                    fontSize(16f)
                    color(0xFF666666L)
                    textAlignCenter()
                    marginBottom(4f)
                }
            }
            Text {
                attr {
                    text(self.subText)
                    fontSize(13f)
                    color(0xFF999999L)
                    textAlignCenter()
                    marginLeft(24f); marginRight(24f); marginBottom(32f)
                }
            }
            View {
                attr {
                    width(200f); height(48f)
                    borderRadius(24f)
                    backgroundColor(0xFFA0E7E5L)
                    justifyContentCenter()
                    alignItemsCenter()
                }
                event {
                    click { self.openHome() }
                }
                Text {
                    attr {
                        text("进入音乐世界")
                        fontSize(16f)
                        fontWeightBold()
                        color(0xFFFFFFFFL)
                    }
                }
            }
            View {
                attr {
                    flexDirectionRow()
                    justifyContentSpaceAround()
                    alignItemsCenter()
                    marginTop(36f)
                }
                View {
                    attr {
                        width(96f); height(38f); borderRadius(19f)
                        backgroundColor(0xFFFFFFFFL)
                        justifyContentCenter(); alignItemsCenter()
                    }
                    event { click { self.openFavorites() } }
                    Text { attr { text("♥ 收藏"); fontSize(13f); color(0xFFFF6B6BL) } }
                }
                View {
                    attr {
                        width(96f); height(38f); borderRadius(19f)
                        backgroundColor(0xFFFFFFFFL)
                        justifyContentCenter(); alignItemsCenter()
                    }
                    event { click { self.openHistory() } }
                    Text { attr { text("🕒 历史"); fontSize(13f); color(0xFF333333L) } }
                }
                View {
                    attr {
                        width(96f); height(38f); borderRadius(19f)
                        backgroundColor(0xFFFFFFFFL)
                        justifyContentCenter(); alignItemsCenter()
                    }
                    event { click { self.openQueue() } }
                    Text { attr { text("▶ 队列"); fontSize(13f); color(0xFFA0E7E5L) } }
                }
            }
        }
    }
}
