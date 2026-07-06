package vip.jnmusic.ui.favorites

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
import vip.jnmusic.data.FavoriteRepository
import vip.jnmusic.data.TrackRepository
import vip.jnmusic.data.TrackDTO

@Page("favorites")
class FavoritesPage : Pager() {
    private var isLoading: Boolean by observable(true)
    private var errorText: String by observable("")
    private val tracks by observableList<TrackDTO>()
    private val favoriteIds by observableList<String>()

    override fun pageDidAppear() {
        super.pageDidAppear()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            isLoading = true
            errorText = ""
            try {
                val favRes = FavoriteRepository().list(1, 50)
                if (favRes.success && favRes.data != null) {
                    tracks.clear()
                    tracks.addAll(favRes.data!!.items)
                    favoriteIds.clear()
                    favoriteIds.addAll(tracks.map { it.trackId })
                } else {
                    errorText = favRes.error?.message ?: "加载收藏失败"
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

    private fun toggleFavorite(trackId: String) {
        lifecycleScope.launch {
            try {
                FavoriteRepository().remove(trackId)
                favoriteIds.remove(trackId)
                tracks.removeAll { it.trackId == trackId }
            } catch (_: Exception) { }
        }
    }

    override fun body(): ViewBuilder = {
        val self = this@FavoritesPage
        View {
            attr { flex(1f); backgroundColor(0xFFFFF6E9L) }
            View {
                attr { paddingTop(50f); paddingLeft(20f); paddingRight(20f); paddingBottom(12f) }
                Text {
                    attr {
                        text("我的收藏")
                        fontSize(24f); fontWeightBold(); color(0xFF333333L)
                    }
                }
                View {
                    attr {
                        flexDirectionRow(); alignItemsCenter(); marginTop(8f)
                    }
                    Text { attr { text("轻点歌曲可查看详情，再次点击取消收藏"); fontSize(13f); color(0xFF999999L) } }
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
                            event { click { self.loadData() } }
                            Text { attr { text("重试"); fontSize(14f); fontWeightBold(); color(0xFFFFFFFFL) } }
                        }
                    }
                }
                velse {
                    vif({ self.tracks.isEmpty() }) {
                        View {
                            attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                            Text { attr { text("还没有收藏歌曲"); fontSize(14f); color(0xFF999999L) } }
                        }
                    }
                    velse {
                        List {
                            attr { flex(1f) }
                            vforLazy({ self.tracks }) { item, _, _ ->
                                View {
                                    attr { flexDirectionRow(); paddingLeft(20f); paddingRight(20f); paddingTop(10f); paddingBottom(10f); alignItemsCenter() }
                                    event { click { self.openDetail(item.trackId) } }
                                    View {
                                        attr { width(28f); justifyContentCenter(); alignItemsCenter() }
                                        Text { attr { text("♥"); fontSize(18f); color(0xFFFF6B6BL) } }
                                    }
                                    vif({ !item.coverUrl.isNullOrEmpty() }) {
                                        Image {
                                            attr {
                                                width(52f); height(52f); borderRadius(8f); marginLeft(10f)
                                                src(item.coverUrl ?: "")
                                            }
                                        }
                                    }
                                    velse {
                                        View {
                                            attr {
                                                width(52f); height(52f); borderRadius(8f); marginLeft(10f)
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
                                            width(34f); height(34f); borderRadius(17f)
                                            backgroundColor(0xFFFFF6E9L)
                                            justifyContentCenter(); alignItemsCenter()
                                        }
                                        event { click { self.toggleFavorite(item.trackId) } }
                                        Text { attr { text("✕"); fontSize(13f); color(0xFF999999L) } }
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
