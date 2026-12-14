package com.zaitxcode.tiktokglass.module

import android.util.Log
import com.zaitxcode.tiktokglass.hooks.TikTokHooks
import com.zaitxcode.tiktokglass.hooks.DouyinHooks
import com.zaitxcode.tiktokglass.utils.PackageUtils
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage
import org.lsposed.lspapi.LSPosed

object TikTokGlassModule : IXposedHookLoadPackage {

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
        LSPosed.registerModule(this)
        Log.i(TAG, "TikTokGlass module registered")
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage?) {
        lpparam?.let { param ->
            val packageName = param.packageName
            
            // Only hook TikTok/Douyin packages
            if (!TIKTOK_PACKAGES.contains(packageName)) {
                return
            }

            try {
                XposedBridge.log("TikTokGlass: Hooking $packageName")
                
                when (packageName) {
                    "com.zhiliaoapp.musically", 
                    "com.ss.android.ugc.trill" -> {
                        // TikTok Global
                        TikTokHooks.hook(param)
                    }
                    "com.ss.android.ugc.aweme",
                    "com.ss.android.ugc.aweme.lite",
                    "com.ss.android.ugc.aweme.speed" -> {
                        // Douyin (China)
                        DouyinHooks.hook(param)
                    }
                }
                
                XposedBridge.log("TikTokGlass: Successfully hooked $packageName")
            } catch (e: Exception) {
                XposedBridge.log("TikTokGlass: Error hooking $packageName: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}