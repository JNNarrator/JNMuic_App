package vip.jnmusic.platform

import platform.UIKit.UIDevice
import platform.Foundation.NSUUID

actual object DeviceInfo {
    actual val deviceId: String by lazy {
        UIDevice.currentDevice.identifierForVendor?.UUIDString ?: "unknown"
    }
    actual val platform: String = "ios"
    actual val version: String = UIDevice.currentDevice.systemVersion
}
