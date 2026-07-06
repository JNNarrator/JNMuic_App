package vip.jnmusic.ui.detail

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.coroutines.launch
import com.tencent.kuikly.core.directives.velse
import com.tencent.kuikly.core.directives.vif
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.nvi.serialization.json.JSONObject
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.views.Image
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import vip.jnmusic.data.TrackRepository
import vip.jnmusic.data.TrackDTO
import vip.jnmusic.platform.MusicPlayer

@Page("detail")
class DetailPage : Pager() {
    private var track: TrackDTO? by observable(null)
    private var errorText: String by observable("")
    private var isPlaying: Boolean by observable(false)
    private var progress: Float by observable(0f)
    private var durationMs: Long by observable(0L)

    override fun pageDidAppear() {
        super.pageDidAppear()
        val trackId = pageData.params.optString("trackId")
        if (trackId.isNotEmpty()) {
            loadTrack(trackId)
        } else {
            errorText = "缺少歌曲 ID"
        }
    }

    private fun loadTrack(trackId: String) {
        lifecycleScope.launch {
            errorText = ""
            try {
                val repo = TrackRepository()
                val detailRes = repo.detail(trackId)
                if (!detailRes.success || detailRes.data == null) {
                    errorText = detailRes.error?.message ?: "歌曲不存在"
                    return@launch
                }
                track = detailRes.data
                val mediaRes = repo.mediaUrl(trackId)
                if (mediaRes.success && mediaRes.data != null) {
                    val media = mediaRes.data!!
                    durationMs = (track?.duration ?: 0) * 1000L
                    MusicPlayer.release()
                    MusicPlayer.setSource(media.mediaUrl)
                    MusicPlayer.play()
                    isPlaying = true
                } else {
                    errorText = mediaRes.error?.message ?: "无法获取播放地址"
                }
            } catch (e: Exception) {
                errorText = e.message ?: "加载失败"
            }
        }
    }

    private fun playPause() {
        if (isPlaying) {
            MusicPlayer.pause()
            isPlaying = false
        } else {
            MusicPlayer.play()
            isPlaying = true
        }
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
                View {
                    attr { flex(1f); justifyContentCenter(); alignItemsCenter() }
                    Text {
                        attr {
                            text("⚠️ ${self.errorText}")
                            fontSize(14f); color(0xFFFF6B6BL); marginBottom(12f)
                        }
                    }
                    View {
                        attr {
                            width(120f); height(36f); borderRadius(18f)
                            backgroundColor(0xFFA0E7E5L)
                            justifyContentCenter(); alignItemsCenter()
                        }
                        event { click { self.loadTrack(pageData.params.optString("trackId")) } }
                        Text { attr { text("重试"); fontSize(14f); fontWeightBold(); color(0xFFFFFFFFL) } }
                    }
                }
            }
            velse {
                vif({ self.track != null }) {
                    val t = self.track!!
                    View {
                        attr { flex(1f); justifyContentCenter(); alignItemsCenter(); paddingTop(60f) }
                        vif({ !t.coverUrl.isNullOrEmpty() }) {
                            Image {
                                attr {
                                    width(260f); height(260f); borderRadius(20f); marginBottom(28f)
                                    src(t.coverUrl ?: "")
                                }
                            }
                        }
                        velse {
                            View {
                                attr {
                                    width(260f); height(260f); borderRadius(20f)
                                    backgroundColor(0xFFA0E7E5L)
                                    justifyContentCenter(); alignItemsCenter(); marginBottom(28f)
                                }
                                Text { attr { text("🎵"); fontSize(110f) } }
                            }
                        }
                        Text {
                            attr {
                                text(t.name)
                                fontSize(24f); fontWeightBold(); color(0xFF333333L)
                                marginBottom(6f)
                            }
                        }
                        Text {
                            attr {
                                text("${t.artist} · ${t.album}")
                                fontSize(14f); color(0xFF777777L); marginBottom(8f)
                            }
                        }
                        Text { attr { text("${t.duration} 秒 · ${t.format}"); fontSize(13f); color(0xFF999999L) } }
                    }
                    View {
                        attr {
                            paddingLeft(24f); paddingRight(24f); paddingBottom(48f)
                            flexDirectionRow(); justifyContentSpaceAround(); alignItemsCenter()
                        }
                        View {
                            attr {
                                width(120f); height(44f); borderRadius(22f)
                                backgroundColor(0xFFFFFFFFL)
                                justifyContentCenter(); alignItemsCenter()
                            }
                            event { click { self.playPause() } }
                            Text {
                                attr {
                                    text(if (self.isPlaying) "暂停" else "播放")
                                    fontSize(16f); fontWeightBold(); color(0xFFFFB3C6L)
                                }
                            }
                        }
                        View {
                            attr {
                                width(120f); height(44f); borderRadius(22f)
                                backgroundColor(0xFFFFB3C6L)
                                justifyContentCenter(); alignItemsCenter()
                            }
                            event { click { self.openPlayer() } }
                            Text { attr { text("全屏播放"); fontSize(16f); fontWeightBold(); color(0xFFFFFFFFL) } }
                        }
                    }
                }
            }
        }
    }
}
