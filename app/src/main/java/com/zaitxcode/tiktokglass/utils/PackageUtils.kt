package com.zaitxcode.tiktokglass.utils

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager

object PackageUtils {

    enum class TikTokVariant {
        GLOBAL,     // com.zhiliaoapp.musically
        GLOBAL_OLD, // com.ss.android.ugc.trill
        DOUYIN,     // com.ss.android.ugc.aweme
        DOUYIN_LITE,// com.ss.android.ugc.aweme.lite
        DOUYIN_SPEED,// com.ss.android.ugc.aweme.speed
        UNKNOWN
    }

    fun getTikTokVariant(packageName: String): TikTokVariant {
        return when (packageName) {
            "com.zhiliaoapp.musically" -> TikTokVariant.GLOBAL
            "com.ss.android.ugc.trill" -> TikTokVariant.GLOBAL_OLD
            "com.ss.android.ugc.aweme" -> TikTokVariant.DOUYIN
            "com.ss.android.ugc.aweme.lite" -> TikTokVariant.DOUYIN_LITE
            "com.ss.android.ugc.aweme.speed" -> TikTokVariant.DOUYIN_SPEED
            else -> TikTokVariant.UNKNOWN
        }
    }

    fun isTikTokPackage(packageName: String): Boolean {
        return getTikTokVariant(packageName) != TikTokVariant.UNKNOWN
    }

    fun isGlobalVariant(variant: TikTokVariant): Boolean {
        return variant == TikTokVariant.GLOBAL || variant == TikTokVariant.GLOBAL_OLD
    }

    fun isDouyinVariant(variant: TikTokVariant): Boolean {
        return variant == TikTokVariant.DOUYIN || 
               variant == TikTokVariant.DOUYIN_LITE || 
               variant == TikTokVariant.DOUYIN_SPEED
    }

    fun getAppVersion(context: Context, packageName: String): String? {
        return try {
            val pm: PackageManager = context.packageManager
            val info: PackageInfo = pm.getPackageInfo(packageName, 0)
            info.versionName
        } catch (e: Exception) {
            null
        }
    }

    fun getAppVersionCode(context: Context, packageName: String): Long {
        return try {
            val pm: PackageManager = context.packageManager
            val info: PackageInfo = pm.getPackageInfo(packageName, 0)
            info.longVersionCode
        } catch (e: Exception) {
            -1
        }
    }
}