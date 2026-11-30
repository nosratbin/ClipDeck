package com.clipdeck.app.xposed

import android.content.ClipData
import android.os.Binder
import de.robv.android.xposed.IXposedHookZygoteInit
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers

// Classic Xposed entry, registered in assets/xposed_init. Vector supports legacy + libxposed.
class ClipInterceptorLegacy : IXposedHookZygoteInit {
    override fun initZygote(startupParam: IXposedHookZygoteInit.StartupParam) {
        runCatching {
            val loader = ClassLoader.getSystemClassLoader()
            val cls = runCatching { XposedHelpers.findClass(CLIPBOARD_SERVICE, loader) }.getOrElse {
                XposedBridge.log(it)
                XposedHelpers.findClass(CLIPBOARD_SERVICE, null)
            }
            listOf("setPrimaryClip", "setPrimaryClipAsPackage").forEach { name ->
                runCatching {
                    XposedBridge.hookAllMethods(cls, name, object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            runCatching {
                                val clip = param.args.firstOrNull { it is ClipData } as? ClipData
                                if (clip != null) Capture.enqueue(clip, Binder.getCallingUid(), null)
                            }
                        }
                    })
                }
            }
        }
    }

    companion object {
        private const val CLIPBOARD_SERVICE = "com.android.server.clipboard.ClipboardService"
    }
}
