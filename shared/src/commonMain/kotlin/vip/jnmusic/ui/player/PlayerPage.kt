package vip.jnmusic.ui.player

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
import vip.jnmusic.data.HistoryRepository
import vip.jnmusic.data.MediaUrlDTO
import vip.jnmusic.data.TrackRepository
import vip.jnmusic.data.TrackDTO
import vip.jnmusic.platform.MusicPlayer

@Page("player")
class PlayerPage : Pager() {
    private var track by observable<TrackDTO?>(null)
    private var mediaUrl: String by observable("")
    private var isPlaying: Boolean by observable(false)
    private var progress: Float by observable(0f)
    private var durationMs: Long by observable(0L)
    private var errorText: String by observable("")
    private var progressTimerId: Int by observable(-1)

    override fun pageDidAppear() {
        super.pageDidAppear()
        val trackId = pageData.params.optString("trackId")
        if (trackId.isNotEmpty()) {
            loadTrack(trackId)
        } else {
            errorText = "缺少歌曲 ID"
        }
    }

    override fun pageDidDisappear() {
        super.pageDidDisappear()
        if (progressTimerId >= 0) {
            clearTimeout(progressTimerId)
            progressTimerId = -1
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
                if (!mediaRes.success || mediaRes.data == null) {
                    errorText = mediaRes.error?.message ?: "无法获取播放地址"
                    return@launch
                }
                val media: MediaUrlDTO = mediaRes.data
                mediaUrl = media.mediaUrl
                MusicPlayer.release()
                MusicPlayer.setSource(mediaUrl)
                MusicPlayer.play()
                isPlaying = true
                startProgress()
                try { HistoryRepository().record(trackId) } catch (_: Exception) { }
            } catch (e: Exception) {
                errorText = e.message ?: "加载失败"
            }
        }
    }

    private fun togglePlay() {
        if (isPlaying) {
            MusicPlayer.pause()
            isPlaying = false
            if (progressTimerId >= 0) {
                clearTimeout(progressTimerId)
                progressTimerId = -1
            }
        } else {
            MusicPlayer.play()
            isPlaying = true
            startProgress()
        }
    }

    private fun startProgress() {
        if (progressTimerId >= 0) clearTimeout(progressTimerId)
        progressTimerId = setTimeout(200) {
            if (isPlaying && durationMs > 0) {
                val step = 200L
                progress = (progress + step.toFloat() / durationMs.toFloat()).coerceAtMost(1f)
            }
            startProgress()
        }
    }

    override fun body(): ViewBuilder = {
        val self = this@PlayerPage
        View {
            attr {
                flex(1f)
                backgroundColor(0xFFFFF6E9L)
            }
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
                        }
                    }
                }
            }
            velse {
                View {
                    attr {
                        flex(1f)
                        justifyContentCenter(); alignItemsCenter()
                        paddingTop(60f)
                    }
                    vif({ self.track != null }) {
                        val t = self.track!!
                        vif({ !t.coverUrl.isNullOrEmpty() }) {
                            Image {
                                attr {
                                    width(280f); height(280f)
                                    borderRadius(20f)
                                    marginBottom(36f)
                                    src(t.coverUrl ?: "")
                                }
                            }
                        }
                        velse {
                            View {
                                attr {
                                    width(280f); height(280f)
                                    borderRadius(20f)
                                    backgroundColor(0xFFA0E7E5L)
                                    justifyContentCenter(); alignItemsCenter()
                                    marginBottom(36f)
                                }
                                Text { attr { text("🎵"); fontSize(120f) } }
                            }
                        }
                        Text {
                            attr {
                                text(t.name)
                                fontSize(24f); fontWeightBold()
                                color(0xFF333333L)
                            }
                        }
                        Text {
                            attr {
                                text("${t.artist} · ${t.album}")
                                fontSize(14f); color(0xFF777777L)
                                marginTop(8f)
                            }
                        }
                    }
                }
                View {
                    attr {
                        paddingLeft(24f); paddingRight(24f)
                        paddingBottom(40f)
                    }
                    View {
                        attr {
                            height(6f)
                            backgroundColor(0x30FFB3C6L)
                            borderRadius(3f)
                            marginTop(12f); marginBottom(12f)
                        }
                        View {
                            attr {
                                flex(1f)
                                height(6f)
                                borderRadius(3f)
                                backgroundColor(0xFFFFB3C6L)
                            }
                            View {
                                attr {
                                    width(14f); height(14f)
                                    borderRadius(7f)
                                    backgroundColor(0xFFFFB3C6L)
                                    positionAbsolute()
                                    top(-4f)
                                    left((self.progress * 100f).coerceAtMost(100f) - 7f)
                                }
                            }
                        }
                    }
                    View {
                        attr {
                            flexDirectionRow()
                            justifyContentSpaceAround()
                            alignItemsCenter()
                            marginTop(16f)
                        }
                        View {
                            attr {
                                width(48f); height(48f); borderRadius(24f)
                                backgroundColor(0xFFFFFFFFL)
                                justifyContentCenter(); alignItemsCenter()
                            }
                            event { click { /* prev */ } }
                            Text { attr { text("⏮"); fontSize(20f) } }
                        }
                        View {
                            attr {
                                width(64f); height(64f); borderRadius(32f)
                                backgroundColor(0xFFFFB3C6L)
                                justifyContentCenter(); alignItemsCenter()
                            }
                            event { click { self.togglePlay() } }
                            Text {
                                attr {
                                    text(if (self.isPlaying) "⏸" else "▶")
                                    fontSize(24f)
                                    color(0xFFFFFFFFL)
                                }
                            }
                        }
                        View {
                            attr {
                                width(48f); height(48f); borderRadius(24f)
                                backgroundColor(0xFFFFFFFFL)
                                justifyContentCenter(); alignItemsCenter()
                            }
                            event { click { /* next */ } }
                            Text { attr { text("⏭"); fontSize(20f) } }
                        }
                    }
                }
            }
        }
    }
}
