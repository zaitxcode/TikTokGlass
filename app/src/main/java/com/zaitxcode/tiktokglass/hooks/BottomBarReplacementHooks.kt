package com.zaitxcode.tiktokglass.hooks

import android.app.Activity
import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.zaitxcode.tiktokglass.glass.FloatingGlassBottomBar
import com.zaitxcode.tiktokglass.utils.PackageUtils
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

/**
 * Hooks to replace TikTok/Douyin's native bottom navigation bar
 * with our Floating Glass Bottom Bar (iOS 26 Liquid Glass style)
 */
object BottomBarReplacementHooks {

    private const val TAG = "TikTokGlass:BottomBarReplacement"

    // TikTok Global bottom navigation classes
    private const val TIKTOK_BOTTOM_NAV_BAR = "com.ss.android.ugc.aweme.main.bottomnav.BottomNavigationBar"
    private const val TIKTOK_TAB_BAR_LAYOUT = "com.ss.android.ugc.aweme.main.bottomnav.TabBarLayout"
    private const val TIKTOK_MAIN_ACTIVITY = "com.ss.android.ugc.aweme.main.MainActivity"
    private const val TIKTOK_MAIN_TAB_VIEW = "com.ss.android.ugc.aweme.main.tab.MainTabView"
    
    // Douyin bottom navigation classes (may be same or different)
    private const val DOUYIN_BOTTOM_NAV_BAR = "com.ss.android.ugc.aweme.main.bottomnav.BottomNavigationBar"
    private const val DOUYIN_TAB_BAR_LAYOUT = "com.ss.android.ugc.aweme.main.bottomnav.TabBarLayout"
    private const val DOUYIN_MAIN_TAB_VIEW = "com.ss.android.ugc.aweme.main.tab.MainTabView"
    private const val DOUYIN_BOTTOM_TAB_BAR = "com.ss.android.ugc.aweme.main.bottomtab.BottomTabBar"

    // Feed/ViewPager for scroll detection
    private const val FEED_VIEW_PAGER = "com.ss.android.ugc.aweme.feed.ui.FeedViewPager"
    private const val FEED_CONTAINER = "com.ss.android.ugc.aweme.feed.FeedContainer"

    var glassBottomBar: FloatingGlassBottomBar? = null
    private var currentActivity: Activity? = null
    private var isHooked = false

    fun hookTikTokGlobal(lpparam: XC_LoadPackage) {
        val classLoader = lpparam.classLoader
        hookBottomBar(classLoader, isDouyin = false)
    }

    fun hookDouyin(lpparam: XC_LoadPackage) {
        val classLoader = lpparam.classLoader
        hookBottomBar(classLoader, isDouyin = true)
    }

    private fun hookBottomBar(classLoader: ClassLoader, isDouyin: Boolean) {
        if (isHooked) return

        try {
            // Hook MainActivity to get reference and inject our bar
            hookMainActivity(classLoader)
            
            // Hook the native bottom bar to hide/replace it
            hookNativeBottomBar(classLoader, isDouyin)
            
            // Hook feed scroll to trigger shrink/expand
            hookFeedScroll(classLoader)
            
            // Hook tab selection to sync with our glass bar
            hookTabSelection(classLoader, isDouyin)
            
            isHooked = true
            Log.i(TAG, "Bottom bar replacement hooks applied (douyin=$isDouyin)")
        } catch (e: Exception) {
            Log.e(TAG, "Error hooking bottom bar: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun hookMainActivity(classLoader: ClassLoader) {
        try {
            val mainActivityClass = classLoader.loadClass(TIKTOK_MAIN_ACTIVITY)
            
            // Hook onCreate to inject our glass bottom bar
            XposedHelpers.findAndHookMethod(mainActivityClass, "onCreate", android.os.Bundle::class.java,
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        val activity = param.thisObject as Activity
                        currentActivity = activity
                        
                        // Wait for layout to be ready, then inject
                        activity.window.decorView.post {
                            injectGlassBottomBar(activity)
                        }
                        
                        // Apply window flags for edge-to-edge glass
                        activity.window.apply {
                            addFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION)
                            addFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
                            decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or 
                                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or 
                                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        }
                    }
                })
            
            // Hook onDestroy to cleanup
            XposedHelpers.findAndHookMethod(mainActivityClass, "onDestroy",
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        cleanupGlassBottomBar()
                        currentActivity = null
                    }
                })
            
            Log.i(TAG, "MainActivity hooked")
        } catch (e: Exception) {
            Log.e(TAG, "MainActivity hook failed: ${e.message}")
        }
    }

    private fun hookNativeBottomBar(classLoader: ClassLoader, isDouyin: Boolean) {
        val bottomBarClasses = if (isDouyin) {
            listOf(DOUYIN_BOTTOM_NAV_BAR, DOUYIN_TAB_BAR_LAYOUT, DOUYIN_BOTTOM_TAB_BAR, DOUYIN_MAIN_TAB_VIEW)
        } else {
            listOf(TIKTOK_BOTTOM_NAV_BAR, TIKTOK_TAB_BAR_LAYOUT, TIKTOK_MAIN_TAB_VIEW)
        }

        for (className in bottomBarClasses) {
            try {
                val clazz = classLoader.loadClass(className)
                
                // Hide the native bottom bar by making it invisible/gone
                XposedHelpers.findAndHookMethod(clazz, "onLayout", Boolean::class.java, Int::class.java, Int::class.java, Int::class.java, Int::class.java,
                    object : XposedHelpers.XC_MethodHook() {
                        override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                            val nativeBar = param.thisObject as View
                            // Hide native bar but keep it in hierarchy for touch handling
                            nativeBar.visibility = View.INVISIBLE
                            nativeBar.alpha = 0f
                        }
                    })
                
                // Also hook setVisibility to keep it hidden
                XposedHelpers.findAndHookMethod(clazz, "setVisibility", Int::class.java,
                    object : XposedHelpers.XC_MethodHook() {
                        override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                            if (param.args[0] as Int == View.VISIBLE) {
                                // Prevent showing by setting visibility to INVISIBLE
                                val nativeBar = param.thisObject as View
                                nativeBar.visibility = View.INVISIBLE
                                nativeBar.alpha = 0f
                            }
                        }
                    })
                
                Log.i(TAG, "Hidden native bottom bar: $className")
                break
            } catch (e: Exception) {
                Log.e(TAG, "Native bar class $className not found: ${e.message}")
            }
        }
    }

    private fun hookFeedScroll(classLoader: ClassLoader) {
        try {
            val feedPagerClass = classLoader.loadClass(FEED_VIEW_PAGER)
            
            XposedHelpers.findAndHookMethod(feedPagerClass, "onPageScrolled", Int::class.java, Float::class.java, Int::class.java,
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        val position = param.args[0] as Int
                        val offset = param.args[1] as Float
                        val offsetPixels = param.args[2] as Int
                        
                        // Detect scroll direction and notify glass bar
                        GlassScrollController.onFeedScroll(position, offset, offsetPixels)
                    }
                })
            
            Log.i(TAG, "FeedViewPager scroll hooked")
        } catch (e: Exception) {
            Log.e(TAG, "FeedViewPager hook failed: ${e.message}")
        }

        // Also try FeedContainer for Douyin
        try {
            val feedContainerClass = classLoader.loadClass(FEED_CONTAINER)
            XposedHelpers.findAndHookMethod(feedContainerClass, "onScrollChanged", Int::class.java, Int::class.java, Int::class.java, Int::class.java,
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        val scrollX = param.args[0] as Int
                        val scrollY = param.args[1] as Int
                        val oldScrollX = param.args[2] as Int
                        val oldScrollY = param.args[3] as Int
                        
                        val isScrollingDown = scrollY > oldScrollY
                        GlassScrollController.onContainerScroll(scrollY, isScrollingDown)
                    }
                })
            Log.i(TAG, "FeedContainer scroll hooked")
        } catch (e: Exception) {
            // FeedContainer might not exist
        }
    }

    private fun hookTabSelection(classLoader: ClassLoader, isDouyin: Boolean) {
        // Try to hook the tab selection method in MainTabView or BottomNavigationBar
        val tabViewClasses = if (isDouyin) {
            listOf(DOUYIN_MAIN_TAB_VIEW, DOUYIN_BOTTOM_TAB_BAR)
        } else {
            listOf(TIKTOK_MAIN_TAB_VIEW, TIKTOK_BOTTOM_NAV_BAR)
        }

        for (className in tabViewClasses) {
            try {
                val clazz = classLoader.loadClass(className)
                
                // Look for common tab selection method names
                val methodNames = listOf(
                    "setCurrentTab",
                    "selectTab",
                    "onTabSelected",
                    "setSelectedTab",
                    "switchTab"
                )
                
                for (methodName in methodNames) {
                    try {
                        XposedHelpers.findAndHookMethod(clazz, methodName, Int::class.java,
                            object : XposedHelpers.XC_MethodHook() {
                                override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                                    val tabIndex = param.args[0] as Int
                                    glassBottomBar?.selectTab(tabIndex, animate = true)
                                }
                            })
                        Log.i(TAG, "Hooked tab selection: $className.$methodName")
                        break
                    } catch (e: Exception) {
                        // Method not found, try next
                    }
                }
            } catch (e: Exception) {
                // Class not found
            }
        }
    }

    private fun injectGlassBottomBar(activity: Activity) {
        try {
            val decorView = activity.window.decorView as ViewGroup
            val contentRoot = decorView.findViewById<ViewGroup>(android.R.id.content)
            
            if (contentRoot == null) {
                Log.e(TAG, "Content root not found")
                return
            }
            
            // Create our floating glass bottom bar
            glassBottomBar = FloatingGlassBottomBar(activity).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = android.view.Gravity.BOTTOM
                }
                
                // Set tab selection listener to sync with native tabs
                setOnTabSelectedListener { index ->
                    syncNativeTabSelection(activity, index)
                }
            }
            
            // Add to content root (on top of everything)
            contentRoot.addView(glassBottomBar!!)
            
            // Bring to front to ensure it's above native bar
            glassBottomBar!!.bringToFront()
            
            Log.i(TAG, "Glass bottom bar injected successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to inject glass bottom bar: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun cleanupGlassBottomBar() {
        glassBottomBar?.let { bar ->
            (bar.parent as? ViewGroup)?.removeView(bar)
            glassBottomBar = null
        }
    }

    private fun syncNativeTabSelection(activity: Activity, index: Int) {
        // Find and call native tab selection method
        try {
            val mainActivityClass = activity.javaClass
            val methods = mainActivityClass.methods
            
            for (method in methods) {
                if (method.name.contains("tab", true) && 
                    (method.name.contains("select", true) || method.name.contains("switch", true) || method.name.contains("set", true)) &&
                    method.parameterTypes.size == 1 && method.parameterTypes[0] == Int::class.java) {
                    
                    method.isAccessible = true
                    method.invoke(activity, index)
                    break
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync native tab: ${e.message}")
        }
    }
}

/**
 * Controller for handling scroll events from feed to glass bar
 */
object GlassScrollController {
    private var lastScrollY = 0
    private var lastFeedScrollY = 0
    private var isScrollingDown = false
    
    fun onFeedScroll(position: Int, offset: Float, offsetPixels: Int) {
        // FeedViewPager page scroll - can detect direction from offset
        // This is more for page-to-page transitions
    }
    
    fun onContainerScroll(scrollY: Int, scrollingDown: Boolean) {
        isScrollingDown = scrollingDown
        
        // Notify glass bottom bar
        BottomBarReplacementHooks.glassBottomBar?.onScroll(scrollY, scrollingDown)
        
        lastScrollY = scrollY
    }
}