package vip.jnmusic.ui

import com.tencent.kuikly.core.annotations.Page
import com.tencent.kuikly.core.base.ViewBuilder
import com.tencent.kuikly.core.module.RouterModule
import com.tencent.kuikly.core.pager.Pager
import com.tencent.kuikly.core.reactive.handler.observable
import com.tencent.kuikly.core.views.Text
import com.tencent.kuikly.core.views.View
import vip.jnmusic.ui.icons.Icon
import vip.jnmusic.ui.icons.IconName

@Page("router")
class RouterPage : Pager() {
    private var navigated = false

    override fun pageDidAppear() {
        super.pageDidAppear()
        if (!navigated) {
            navigated = true
            // Navigate to home page
            acquireModule<RouterModule>(RouterModule.MODULE_NAME).openPage("home")
        }
    }

    override fun body(): ViewBuilder = {
        View {
            attr { flex(1f); justifyContentCenter(); alignItemsCenter(); backgroundColor(0xFFFFF6E9L) }
            View {
                attr { width(120f); height(120f); borderRadius(60f); backgroundColor(0xFFFFB3C6L); justifyContentCenter(); alignItemsCenter(); marginBottom(24f) }
                Icon(IconName.MUSIC, size = 60f, color = 0xFFFFFFFFL, strokeWidth = 2.2f)
            }
            Text { attr { text("JNMusic"); fontSize(28f); fontWeightBold(); color(0xFF333333L); marginBottom(8f) } }
            Text { attr { text("启动中..."); fontSize(16f); color(0xFF666666L); textAlignCenter() } }
        }
    }
}
