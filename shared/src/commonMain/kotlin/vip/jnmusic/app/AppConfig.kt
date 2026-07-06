package vip.jnmusic.app

object AppConfig {
    // 后端基础地址 - 开发环境
    var baseUrl: String = "http://30.98.104.113:19001/music/api/v1"
    // 用户可切换的生产地址
    const val PROD_BASE_URL = "https://api.jnmusic.example.com/music/api/v1"
    // 客户端信息
    const val CLIENT_PLATFORM = "ios"
    const val CLIENT_VERSION = "1.0.0"
}
