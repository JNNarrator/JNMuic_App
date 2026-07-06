package vip.jnmusic.ui.search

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
import com.tencent.kuikly.core.views.Input
import com.tencent.kuikly.core.views.List
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import vip.jnmusic.data.SearchHistoryRepository
import vip.jnmusic.data.TrackRepository
import vip.jnmusic.data.TrackSummaryDTO

@Page("search")
class SearchPage : Pager() {
    private var query: String by observable("")
    private var isSearching: Boolean by observable(false)
    private val results by observableList<TrackSummaryDTO>()
    private val history by observableList<String>()
    private var errorText: String by observable("")
    private var hasSearched: Boolean by observable(false)

    override fun pageDidAppear() {
        super.pageDidAppear()
        lifecycleScope.launch {
            try {
                val repo = SearchHistoryRepository()
                val res = repo.list(20)
                if (res.success && res.data != null) {
                    val newHistory = res.data!!.map { it.keyword }.toMutableList()
                    history.clear()
                    history.addAll(newHistory)
                }
            } catch (_: Exception) { }
        }
    }

    private fun doSearch() {
        val q = query.trim()
        if (q.isEmpty()) return
        lifecycleScope.launch {
            hasSearched = true
            isSearching = true
            errorText = ""
            try {
                val repo = TrackRepository()
                val res = repo.search(q)
                if (res.success && res.data != null) {
                    results.clear()
                    results.addAll(res.data!!.items)
                } else {
                    errorText = res.error?.message ?: "搜索失败"
                    results.clear()
                }
                val historyRepo = SearchHistoryRepository()
                historyRepo.record(q)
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

    private fun openDetail(trackId: String) {
        val data = JSONObject().apply { put("trackId", trackId) }
        acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage("player", data)
    }

    private fun clearHistory() {
        lifecycleScope.launch {
            try {
                SearchHistoryRepository().clear()
                history.clear()
            } catch (_: Exception) { }
        }
    }

    override fun body(): ViewBuilder = {
        val self = this@SearchPage
        View {
            attr {
                flex(1f)
                backgroundColor(0xFFFFF6E9L)
            }
            View {
                attr {
                    flexDirectionRow()
                    alignItemsCenter()
                    paddingTop(50f)
                    paddingLeft(16f); paddingRight(16f); paddingBottom(12f)
                }
                View {
                    attr {
                        flex(1f)
                        height(40f)
                        backgroundColor(0xFFFFFFFFL)
                        borderRadius(20f)
                        paddingLeft(16f); paddingRight(16f)
                        alignItemsCenter()
                        flexDirectionRow()
                    }
                    Input {
                        attr {
                            placeholder("搜索歌曲、歌手、专辑")
                            text(self.query)
                            fontSize(14f)
                            color(0xFF333333L)
                        }
                        event {
                            textDidChange { _, text -> self.query = text ?: "" }
                            inputReturn { self.doSearch() }
                        }
                    }
                }
            }
            vif({ !self.hasSearched }) {
                vif({ self.history.isNotEmpty() }) {
                    View {
                        attr { paddingLeft(20f); paddingRight(20f); paddingTop(8f) }
                        View {
                            attr {
                                flexDirectionRow()
                                justifyContentSpaceBetween()
                                alignItemsCenter()
                                marginBottom(10f)
                            }
                            Text {
                                attr {
                                    text("搜索历史")
                                    fontSize(15f); fontWeightBold()
                                    color(0xFF333333L)
                                }
                            }
                            Text {
                                attr {
                                    text("清空")
                                    fontSize(13f)
                                    color(0xFF999999L)
                                }
                                event { click { self.clearHistory() } }
                            }
                        }
                        View {
                            attr { flexDirectionRow(); flexWrapWrap() }
                            self.history.forEach { kw ->
                                View {
                                    attr {
                                        paddingLeft(12f); paddingRight(12f)
                                        paddingTop(8f); paddingBottom(8f)
                                        marginRight(8f); marginBottom(8f)
                                        backgroundColor(0xFFFFFFFFL)
                                        borderRadius(16f)
                                    }
                                    event { click { self.query = kw; self.doSearch() } }
                                    Text {
                                        attr {
                                            text(kw)
                                            fontSize(13f)
                                            color(0xFF666666L)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            velse {
                vif({ self.isSearching }) {
                    View {
                        attr {
                            flex(1f)
                            justifyContentCenter(); alignItemsCenter()
                        }
                        Text {
                            attr {
                                text("搜索中...")
                                fontSize(14f); color(0xFF999999L)
                            }
                        }
                    }
                }
                velse {
                    vif({ self.errorText.isNotEmpty() }) {
                        View {
                            attr {
                                flex(1f)
                                justifyContentCenter(); alignItemsCenter()
                            }
                            Text {
                                attr {
                                    text("⚠️ ${self.errorText}")
                                    fontSize(14f); color(0xFFFF6B6BFFL)
                                    marginBottom(12f)
                                }
                            }
                            View {
                                attr {
                                    width(120f); height(36f); borderRadius(18f)
                                    backgroundColor(0xFFA0E7E5L)
                                    justifyContentCenter(); alignItemsCenter()
                                }
                                event { click { self.doSearch() } }
                                Text {
                                    attr {
                                        text("重试"); fontSize(14f)
                                        fontWeightBold(); color(0xFFFFFFFFL)
                                    }
                                }
                            }
                        }
                    }
                    velse {
                        vif({ self.results.isEmpty() }) {
                            View {
                                attr {
                                    flex(1f)
                                    justifyContentCenter(); alignItemsCenter()
                                }
                                Text {
                                    attr {
                                        text("没有找到相关歌曲")
                                        fontSize(14f); color(0xFF999999L)
                                    }
                                }
                            }
                        }
                        velse {
                            List {
                                attr { flex(1f) }
                                vforLazy({ self.results }) { item, index, _ ->
                                    View {
                                        attr {
                                            flexDirectionRow()
                                            paddingLeft(20f); paddingRight(20f)
                                            paddingTop(8f); paddingBottom(8f)
                                            alignItemsCenter()
                                        }
                                        event { click { self.openDetail(item.trackId) } }
                                        vif({ !item.coverUrl.isNullOrEmpty() }) {
                                            Image {
                                                attr {
                                                    width(52f); height(52f)
                                                    borderRadius(8f)
                                                    src(item.coverUrl ?: "")
                                                }
                                            }
                                        }
                                        velse {
                                            View {
                                                attr {
                                                    width(52f); height(52f)
                                                    borderRadius(8f)
                                                    backgroundColor(0xFFA0E7E5L)
                                                    justifyContentCenter(); alignItemsCenter()
                                                }
                                                Text { attr { text("🎵"); fontSize(24f) } }
                                            }
                                        }
                                        View {
                                            attr {
                                                flex(1f)
                                                marginLeft(12f)
                                            }
                                            Text {
                                                attr {
                                                    text(item.name)
                                                    fontSize(15f); fontWeightBold()
                                                    color(0xFF333333L)
                                                }
                                            }
                                            Text {
                                                attr {
                                                    text("${item.artist} · ${item.album}")
                                                    fontSize(12f); color(0xFF999999L)
                                                    marginTop(2f)
                                                }
                                            }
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
}
