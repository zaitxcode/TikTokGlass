package com.zaitxcode.tiktokglass.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log

/**
 * Helper class to restart TikTok/Douyin apps after settings changes
 * Uses broadcast intents and package manager to force restart
 */
object AppRestartHelper {

    private const val TAG = "TikTokGlass:RestartHelper"
    
    // TikTok/Douyin package names
    private val TIKTOK_PACKAGES = setOf(
        "com.zhiliaoapp.musically",           // TikTok Global
        "com.ss.android.ugc.trill",           // TikTok US/Global (old)
        "com.ss.android.ugc.aweme",           // Douyin (China mainland)
        "com.ss.android.ugc.aweme.lite",      // Douyin Lite
        "com.ss.android.ugc.aweme.speed"      // Douyin Speed
    )

    /**
     * Restart all installed TikTok/Douyin apps
     */
    fun restartTikTokApps(context: Context): Boolean {
        var anyRestarted = false
        
        for (packageName in TIKTOK_PACKAGES) {
            if (isPackageInstalled(context, packageName)) {
                if (restartApp(context, packageName)) {
                    anyRestarted = true
                }
            }
        }
        
        return anyRestarted
    }

    /**
     * Restart a specific app package
     */
    fun restartApp(context: Context, packageName: String): Boolean {
        return try {
            val pm = context.packageManager
            
            // Force stop the app first (requires root or special permission)
            forceStopApp(context, packageName)
            
            // Then launch the main activity
            val launchIntent = pm.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or 
                    Intent.FLAG_ACTIVITY_CLEAR_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                )
                context.startActivity(launchIntent)
                Log.i(TAG, "Restarted app: $packageName")
                true
            } else {
                Log.w(TAG, "No launch intent for: $packageName")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restart $packageName: ${e.message}")
            false
        }
    }

    /**
     * Force stop an app package (requires appropriate permissions)
     */
    private fun forceStopApp(context: Context, packageName: String) {
        try {
            // Method 1: Try using ActivityManager (requires KILL_BACKGROUND_PROCESSES permission)
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // Android 9+: killBackgroundProcesses requires permission
                am.killBackgroundProcesses(packageName)
            } else {
                // Older versions
                am.killBackgroundProcesses(packageName)
            }
            
            Log.d(TAG, "Force stopped background processes for: $packageName")
        } catch (e: SecurityException) {
            Log.w(TAG, "No permission to force stop $packageName (requires root or special perm)")
        } catch (e: Exception) {
            Log.e(TAG, "Error force stopping $packageName: ${e.message}")
        }
    }

    /**
     * Check if a package is installed
     */
    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Get list of installed TikTok/Douyin packages
     */
    fun getInstalledTikTokPackages(context: Context): List<String> {
        return TIKTOK_PACKAGES.filter { isPackageInstalled(context, it) }
    }

    /**
     * Send broadcast to notify LSPosed module of settings change
     * This allows the module to reload settings without full app restart
     */
    fun notifySettingsChanged(context: Context) {
        try {
            val intent = Intent("com.zaitxcode.tiktokglass.SETTINGS_CHANGED")
            intent.setPackage("com.zaitxcode.tiktokglass")
            context.sendBroadcast(intent)
            Log.d(TAG, "Settings changed broadcast sent")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send settings changed broadcast: ${e.message}")
        }
    }
}
