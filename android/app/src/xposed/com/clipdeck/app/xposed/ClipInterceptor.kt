package com.clipdeck.app.xposed

import android.content.ClipData
import android.os.Binder
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface

// Vector (libxposed API 101/102) entry. Never called in app process. Every path runCatching.
class ClipInterceptor : XposedModule() {

    override fun onSystemServerStarting(param: XposedModuleInterface.SystemServerStartingParam) {
        runCatching {
            val classLoader = param.classLoader
            val candidates = listOf(
                "com.android.server.clipboard.ClipboardService",
                "com.android.server.clipboard.ClipboardService\$ClipboardImpl",
                "com.android.server.clipboard.ClipboardService\$ClipboardStub",
                "com.android.server.clipboard.ClipboardServiceStub",
            )
            candidates.forEach { name ->
                runCatching { Class.forName(name, false, classLoader) }.getOrNull()?.let(::hookClipboard)
            }
        }
    }

    private fun hookClipboard(cls: Class<*>) {
        runCatching {
            cls.declaredMethods
                .filter { it.name == SET_PRIMARY_CLIP || it.name == SET_PRIMARY_CLIP_AS_PACKAGE }
                .forEach { method ->
                    runCatching {
                        hook(method)
                            .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                            .intercept { chain ->
                                runCatching {
                                    val clip = chain.getArg(0) as? ClipData
                                    if (clip != null) {
                                        val pkg = packageHint(chain, method.name)
                                        Capture.enqueue(clip, Binder.getCallingUid(), pkg)
                                    }
                                }
                                // Never read the clipboard from the hook; only observe the argument. Never proceed twice.
                                chain.proceed()
                            }
                    }
                }
        }
    }

    private fun packageHint(chain: XposedInterface.Chain, methodName: String): String? {
        // setPrimaryClipAsPackage(..., pkg, ...) passes source package explicitly.
        val args = chain.getArgs()
        val explicit = args.lastOrNull { it is String && (it as String).contains('.') } as? String
        if (methodName == SET_PRIMARY_CLIP_AS_PACKAGE && explicit != null) return explicit
        // Fall back to resolving uid app-side in Capture; explicit hint wins when present.
        return explicit
    }

    companion object {
        private const val CLIPBOARD_SERVICE = "com.android.server.clipboard.ClipboardService"
        private const val CLIPBOARD_IMPL = "com.android.server.clipboard.ClipboardService\$ClipboardImpl"
        private const val SET_PRIMARY_CLIP = "setPrimaryClip"
        private const val SET_PRIMARY_CLIP_AS_PACKAGE = "setPrimaryClipAsPackage"
    }
}
