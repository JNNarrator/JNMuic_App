package vip.jnmusic.app

object AppConfig {
    // 后端基础地址 - 开发环境
    var baseUrl: String = "http://jiangnan.88933.vip/music/api/v1"
    // 用户可切换的生产地址
    const val PROD_BASE_URL = "https://api.jnmusic.example.com/music/api/v1"
    // 客户端信息
    const val CLIENT_PLATFORM = "ios"
    const val CLIENT_VERSION = "1.0.0"

    // 开发调试：当媒体流走不通的外部域名时，可通过 hostRewrite 把 URL 重写到本地开发服务。
    // key 为原始 host（不含协议、端口），value 为完整新 base（含协议和端口，末尾无 / ）。
    // 例如 "jn_file.88933.vip" -> "http://127.0.0.1:18888"。
    // 生产环境（以及未启动本地 18888 文件服务时）请保持为空，避免请求被改写到未监听的端口。
    val hostRewrite: MutableMap<String, String> = mutableMapOf()

    /**
     * 若 url 的 host 在 hostRewrite 中，则用新的 base 替换协议+host(+端口)，保留 path 及以后。
     */
    fun rewriteMediaUrl(url: String): String {
        if (url.isEmpty()) return url
        val schemeIdx = url.indexOf("://")
        if (schemeIdx <= 0) return url
        val rest = url.substring(schemeIdx + 3)
        val slash = rest.indexOf('/')
        val hostPort = if (slash >= 0) rest.substring(0, slash) else rest
        val path = if (slash >= 0) rest.substring(slash) else ""
        val host = hostPort.substringBefore(':')
        val newBase = hostRewrite[host] ?: return url
        return "$newBase$path"
    }
}
