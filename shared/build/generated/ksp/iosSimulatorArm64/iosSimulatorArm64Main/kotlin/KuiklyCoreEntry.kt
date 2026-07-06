//
// this file is generating by ksp
// please do not modified it!!!
import com.tencent.kuikly.core.manager.BridgeManager
import com.tencent.kuikly.core.nvi.NativeBridge
import kotlin.Any
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Unit

public class KuiklyCoreEntry {
  public var hrCoreDelegate: Delegate? = null

  private var hadRegisterNativeBridge: Boolean = false

  public fun callKotlinMethod(
    methodId: Int,
    arg0: Any?,
    arg1: Any?,
    arg2: Any?,
    arg3: Any?,
    arg4: Any?,
    arg5: Any?
  ): Unit {
    try {
    if (!BridgeManager.isDidInit()) {
        BridgeManager.init()

    triggerRegisterPages()
    }

            if (!hadRegisterNativeBridge) {
                    hadRegisterNativeBridge = true
                    val nativeBridge = NativeBridge()
                    nativeBridge.iosNativeBridgeDelegate = object :
            NativeBridge.IOSNativeBridgeDelegate {
                        override fun callNative(
                            methodId: Int,
                            arg0: Any?,
                            arg1: Any?,
                            arg2: Any?,
                            arg3: Any?,
                            arg4: Any?,
                            arg5: Any?
                        ): Any? {
                            return hrCoreDelegate?.callNative(methodId, arg0, arg1, arg2, arg3,
            arg4, arg5)
                        }
                    }
                    BridgeManager.registerNativeBridge(arg0 as String, nativeBridge)
                }
    BridgeManager.callKotlinMethod(methodId, arg0, arg1, arg2, arg3, arg4, arg5)
    }
    catch(t: Throwable) {
    BridgeManager.callExceptionMethod(t.stackTraceToString())
    }
  }

  public interface Delegate {
    public fun callNative(
      methodId: Int,
      arg0: Any?,
      arg1: Any?,
      arg2: Any?,
      arg3: Any?,
      arg4: Any?,
      arg5: Any?
    ): Any?
  }

  public companion object {
    private var hadRegisterPages: Boolean = false

    public fun isPageExist(pageName: String): Boolean {
      triggerRegisterPages()
      return BridgeManager.isPageExist(pageName)
    }

    private fun triggerRegisterPages(): Unit {
      if(!hadRegisterPages) {
      BridgeManager.registerPageRouter("router") {
          vip.jnmusic.ui.RouterPage()
          }
      BridgeManager.registerPageRouter("home") {
          vip.jnmusic.ui.home.HomePage()
          }
      BridgeManager.registerPageRouter("player") {
          vip.jnmusic.ui.player.PlayerPage()
          }
      BridgeManager.registerPageRouter("search") {
          vip.jnmusic.ui.search.SearchPage()
          }
      hadRegisterPages=true
      }
    }
  }
}
