package com.zaitxcode.tiktokglass.module

import android.util.Log
import com.zaitxcode.tiktokglass.hooks.TikTokHooks
import com.zaitxcode.tiktokglass.hooks.DouyinHooks
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface

class TikTokGlassModule : XposedModule() {

    companion object {
        private const val TAG = "TikTokGlass"

        // TikTok Global package names
        val TIKTOK_PACKAGES = setOf(
            "com.zhiliaoapp.musically",           // TikTok Global
            "com.ss.android.ugc.trill",           // TikTok US/Global (old)
            "com.ss.android.ugc.aweme",           // Douyin (China mainland)
            "com.ss.android.ugc.aweme.lite",      // Douyin Lite
            "com.ss.android.ugc.aweme.speed"      // Douyin Speed
        )
    }

    override fun onPackageLoaded(param: XposedModuleInterface.PackageLoadedParam) {
        val packageName = param.packageName
        
        // Only hook TikTok/Douyin packages
        if (!TIKTOK_PACKAGES.contains(packageName)) {
            return
        }

        try {
            Log.i(TAG, "TikTokGlass: Hooking $packageName")
            
            // Pass libxposed PackageLoadedParam directly to hooks, along with XposedInterface (this)
            when (packageName) {
                "com.zhiliaoapp.musically", 
                "com.ss.android.ugc.trill" -> {
                    // TikTok Global
                    TikTokHooks.hook(param, this)
                }
                "com.ss.android.ugc.aweme",
                "com.ss.android.ugc.aweme.lite",
                "com.ss.android.ugc.aweme.speed" -> {
                    // Douyin (China)
                    DouyinHooks.hook(param, this)
                }
            }
            
            Log.i(TAG, "TikTokGlass: Successfully hooked $packageName")
        } catch (e: Exception) {
            Log.e(TAG, "TikTokGlass: Error hooking $packageName: ${e.message}")
            e.printStackTrace()
        }
    }

    override fun onModuleLoaded(param: XposedModuleInterface.ModuleLoadedParam) {
        Log.i(TAG, "Module loaded: isSystemServer=${param.isSystemServer()}, process=${param.getProcessName()}")
    }

    override fun onPackageReady(param: XposedModuleInterface.PackageReadyParam) {
        // Not needed for our use case
    }

    override fun onSystemServerStarting(param: XposedModuleInterface.SystemServerStartingParam) {
        // Not needed for our use case
    }
}