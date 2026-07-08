package vip.jnmusic.ui.search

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
import com.tencent.kuikly.core.views.Input
import com.tencent.kuikly.core.views.List
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import kotlinx.coroutines.runBlocking
import vip.jnmusic.data.SearchHistoryRepository
import vip.jnmusic.data.TrackRepository
import vip.jnmusic.data.TrackWithUrlDTO
import vip.jnmusic.player.PlaybackController
import vip.jnmusic.ui.components.MiniPlayerBar
import vip.jnmusic.ui.components.NavigationBar
import vip.jnmusic.ui.icons.Icon
import vip.jnmusic.ui.icons.IconName

@Page("search")
class SearchPage : Pager() {
    private var query: String by observable("")
    private var isSearching: Boolean by observable(false)
    private val results by observableList<TrackWithUrlDTO>()
    private val history by observableList<String>()
    private var errorText: String by observable("")
    private var hasSearched: Boolean by observable(false)
    private val miniPlayer = MiniPlayerBar(this)

    override fun pageDidAppear() {
        super.pageDidAppear()
        miniPlayer.startSync()
        addNextTickTask {
            try {
                val res = runBlocking { SearchHistoryRepository().list(20) }
                if (res.success && res.data != null) {
                    val newHistory = res.data!!.map { it.keyword }.toMutableList()
                    history.clear()
                    history.addAll(newHistory)
                }
            } catch (_: Exception) { }
        }
    }

    override fun pageDidDisappear() {
        super.pageDidDisappear()
        miniPlayer.stopSync()
    }

    private fun doSearch() {
        val q = query.trim()
        if (q.isEmpty()) return
        hasSearched = true
        isSearching = true
        errorText = ""
        addNextTickTask {
            try {
                val res = runBlocking { TrackRepository().searchForApp(q) }
                if (res.success && res.data != null) {
                    results.clear()
                    results.addAll(res.data!!.items)
                } else {
                    errorText = res.error?.message ?: "搜索失败"
                    results.clear()
                }
                val historyRepo = SearchHistoryRepository()
                runBlocking { historyRepo.record(q) }
                val newHistory = mutableListOf<String>().apply { add(q); addAll(history) }.distinct().take(20)
                history.clear()
                history.addAll(newHistory)
            } catch (e: Exception) {
                errorText = e.message ?: "网络错误"
                results.clear()
            }
            isSearching = false
        }
    }

    private fun openPlayer(index: Int) {
        val list = results.toList()
        if (index !in list.indices) return
        PlaybackController.instance.playFromTracksWithUrl(list, index)
        val data = JSONObject().apply { put("trackId", list[index].trackId) }
        acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage("player", data)
    }

    private fun clearHistory() {
        addNextTickTask {
            try {
                runBlocking { SearchHistoryRepository().clear() }
                history.clear()
            } catch (_: Exception) { }
        }
    }

    override fun body(): ViewBuilder = {
        val self = this@SearchPage
        View {
            attr { flex(1f); backgroundColor(0xFFFFF6E9L) }
            // Search bar
            View {
                attr { flexDirectionRow(); alignItemsCenter(); paddingTop(50f); paddingLeft(16f); paddingRight(16f); paddingBottom(12f) }
                View { attr { flex(1f); height(40f); backgroundColor(0xFFFFFFFFL); borderRadius(20f); paddingLeft(14f); paddingRight(16f); alignItemsCenter(); flexDirectionRow() }
                    Icon(IconName.SEARCH, size = 16f, color = 0xFF999999L, strokeWidth = 2.2f)
                    View { attr { flex(1f); marginLeft(8f) }
                        Input {
                            attr { placeholder("搜索歌曲、歌手、专辑"); text(self.query); fontSize(14f) }
                            event { textDidChange { params -> self.query = params.text ?: "" }; inputReturn { self.doSearch() } }
                        }
                    }
                }
            }
            // Content
            vif({ !self.hasSearched }) {
                vif({ self.history.isNotEmpty() }) {
                    View { attr { flexDirectionRow(); justifyContentSpaceBetween(); alignItemsCenter(); paddingLeft(20f); paddingRight(20f); paddingTop(16f); paddingBottom(8f) }
                        Text { attr { text("搜索历史"); fontSize(16f); fontWeightBold(); color(0xFF333333L) } }
                        View { attr { flexDirectionRow(); alignItemsCenter(); paddingLeft(10f); paddingRight(10f); height(28f); borderRadius(14f); backgroundColor(0xFFFF6B6BL); justifyContentCenter() }
                            event { click { self.clearHistory() } }
                            Icon(IconName.TRASH, size = 12f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                            Text { attr { text("清空"); fontSize(12f); fontWeightBold(); color(0xFFFFFFFFL); marginLeft(4f) } }
                        }
                    }
                    List { attr { flex(1f) }
                        vforLazy({ self.history }) { item, _, _ ->
                            View { attr { flexDirectionRow(); paddingLeft(20f); paddingRight(20f); paddingTop(8f); paddingBottom(8f); alignItemsCenter() }
                                event { click { self.query = item; self.doSearch() } }
                                Icon(IconName.CLOCK, size = 14f, color = 0xFFAAAAAAL, strokeWidth = 1.8f)
                                Text { attr { text(item); fontSize(14f); color(0xFF666666L); marginLeft(10f) } }
                            }
                        }
                    }
                }
                velse {
                    View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                        Icon(IconName.SEARCH, size = 44f, color = 0xFFCCCCCCL, strokeWidth = 2f)
                        Text { attr { text("搜索歌曲、歌手或专辑"); fontSize(14f); color(0xFF999999L); marginTop(12f) } }
                    }
                }
            }
            velse {
                vif({ self.isSearching }) {
                    View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                        Text { attr { text("搜索中..."); fontSize(14f); color(0xFF999999L) } }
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
                                event { click { self.doSearch() } }
                                Icon(IconName.RETRY, size = 16f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                                Text { attr { text("重试"); fontSize(14f); fontWeightBold(); color(0xFFFFFFFFL); marginLeft(6f) } }
                            }
                        }
                    }
                    velse {
                        vif({ self.results.isEmpty() }) {
                            View { attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                                Icon(IconName.SEARCH, size = 44f, color = 0xFFCCCCCCL, strokeWidth = 2f)
                                Text { attr { text("没有找到相关歌曲"); fontSize(14f); color(0xFF999999L); marginTop(12f) } }
                            }
                        }
                        velse {
                            List { attr { flex(1f) }
                                vforLazy({ self.results }) { item, index, _ ->
                                    View { attr { flexDirectionRow(); paddingLeft(20f); paddingRight(20f); paddingTop(8f); paddingBottom(8f); alignItemsCenter() }
                                        event { click { self.openPlayer(index) } }
                                        View { attr { width(52f); height(52f); borderRadius(12f); backgroundColor(0xFFA0E7E5L); justifyContentCenter(); alignItemsCenter() }
                                            Icon(IconName.MUSIC, size = 28f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
                                        }
                                        View { attr { flex(1f); marginLeft(12f) }
                                            Text { attr { text(item.name); fontSize(15f); fontWeightBold(); color(0xFF333333L) } }
                                            Text { attr { text(item.artist); fontSize(12f); color(0xFF999999L); marginTop(2f) } }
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
            // Mini player bar
            self.miniPlayer.render()()
            // Navigation bar
            NavigationBar.render(self, "search")()
        }
    }
}
