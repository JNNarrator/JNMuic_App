package vip.jnmusic.ui.components

import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import vip.jnmusic.ui.icons.Icon
import vip.jnmusic.ui.icons.IconName

/**
 * Bottom navigation bar with tabs for main pages.
 * Includes duplicate click prevention.
 */
object NavigationBar {

    data class TabItem(
        val icon: String,
        val label: String,
        val pageName: String
    )

    private val tabs = listOf(
        TabItem(IconName.MUSIC, "发现", "home"),
        TabItem(IconName.CLOCK, "历史", "history")
    )

    private var isNavigating = false

    fun render(pager: Pager, currentPage: String): ViewBuilder = {
        View {
            attr {
                flexDirectionRow()
                height(56f)
                backgroundColor(0xFFFFFFFFL)
                alignItemsCenter()
                justifyContentSpaceAround()
            }
            for (tab in tabs) {
                val isActive = tab.pageName == currentPage
                val iconColor = if (isActive) 0xFFFFB3C6L else 0xFF999999L
                val textColor = if (isActive) 0xFFFFB3C6L else 0xFF999999L
                View {
                    attr {
                        flexDirectionColumn()
                        alignItemsCenter()
                        justifyContentCenter()
                        flex(1f)
                        height(56f)
                    }
                    event {
                        click {
                            if (!isActive && !isNavigating) {
                                isNavigating = true
                                pager.acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage(tab.pageName)
                            }
                        }
                    }
                    Icon(tab.icon, size = 22f, color = iconColor, strokeWidth = if (isActive) 2.4f else 2.0f)
                    Text {
                        attr {
                            text(tab.label)
                            fontSize(11f)
                            color(textColor)
                            marginTop(2f)
                        }
                    }
                }
            }
        }
    }
}
