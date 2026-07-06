package vip.jnmusic.app

object PageInitializer {
    private var isInitialized = false
    fun initializePages() {
        if (isInitialized) return
        isInitialized = true
    }
}
