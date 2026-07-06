package vip.jnmusic.app

import com.tencent.kuikly.core.manager.BridgeManager
import vip.jnmusic.ui.RouterPage
import vip.jnmusic.ui.detail.DetailPage
import vip.jnmusic.ui.favorites.FavoritesPage
import vip.jnmusic.ui.home.HomePage
import vip.jnmusic.ui.history.HistoryPage
import vip.jnmusic.ui.player.PlayerPage
import vip.jnmusic.ui.queue.QueuePage
import vip.jnmusic.ui.search.SearchPage

object PageInitializer {
    private var isInitialized = false
    fun initializePages() {
        if (isInitialized) return
        isInitialized = true
        if (BridgeManager.isDidInit()) {
            registerPages()
        }
    }

    fun registerPages() {
        BridgeManager.registerPageRouter("router") { RouterPage() }
        BridgeManager.registerPageRouter("home") { HomePage() }
        BridgeManager.registerPageRouter("search") { SearchPage() }
        BridgeManager.registerPageRouter("detail") { DetailPage() }
        BridgeManager.registerPageRouter("player") { PlayerPage() }
        BridgeManager.registerPageRouter("favorites") { FavoritesPage() }
        BridgeManager.registerPageRouter("queue") { QueuePage() }
        BridgeManager.registerPageRouter("history") { HistoryPage() }
    }
}
