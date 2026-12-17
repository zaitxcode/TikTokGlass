package com.zaitxcode.tiktokglass.module

import android.util.Log
import com.zaitxcode.tiktokglass.hooks.TikTokHooks
import com.zaitxcode.tiktokglass.hooks.DouyinHooks
import com.zaitxcode.tiktokglass.utils.PackageUtils
import de.robv.android.xposed.callbacks.XC_LoadPackage
import io.github.libxposed.api.XposedModuleInterface

object TikTokGlassModule : XposedModuleInterface {

    private const val TAG = "TikTokGlass"

    // TikTok Global package names
    private val TIKTOK_PACKAGES = setOf(
        "com.zhiliaoapp.musically",           // TikTok Global
        "com.ss.android.ugc.trill",           // TikTok US/Global (old)
        "com.ss.android.ugc.aweme",           // Douyin (China mainland)
        "com.ss.android.ugc.aweme.lite",      // Douyin Lite
        "com.ss.android.ugc.aweme.speed"      // Douyin Speed
    )

    fun register() {
        Log.i(TAG, "TikTokGlass module registered")
    }

    override fun onPackageLoaded(param: XposedModuleInterface.PackageLoadedParam) {
        val packageName = param.packageName
        
        // Only hook TikTok/Douyin packages
        if (!TIKTOK_PACKAGES.contains(packageName)) {
            return
        }

        try {
            Log.i(TAG, "TikTokGlass: Hooking $packageName")
            
            // Convert libxposed param to our XC_LoadPackage
            val lpparam = XC_LoadPackage(
                param.packageName,
                param.getDefaultClassLoader(),
                param.isFirstPackage()
            )
            
            when (packageName) {
                "com.zhiliaoapp.musically", 
                "com.ss.android.ugc.trill" -> {
                    // TikTok Global
                    TikTokHooks.hook(lpparam)
                }
                "com.ss.android.ugc.aweme",
                "com.ss.android.ugc.aweme.lite",
                "com.ss.android.ugc.aweme.speed" -> {
                    // Douyin (China)
                    DouyinHooks.hook(lpparam)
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