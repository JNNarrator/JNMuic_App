package vip.jnmusic.platform

expect object DeviceInfo {
    val deviceId: String
    val platform: String
    val version: String
}
