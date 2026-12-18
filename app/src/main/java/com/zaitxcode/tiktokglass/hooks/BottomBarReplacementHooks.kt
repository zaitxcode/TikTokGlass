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
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModuleInterface
import java.lang.reflect.Method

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

    fun hookTikTokGlobal(param: XposedModuleInterface.PackageLoadedParam, xposed: XposedInterface) {
        val classLoader = param.getDefaultClassLoader()
        hookBottomBar(classLoader, xposed, isDouyin = false)
    }

    fun hookDouyin(param: XposedModuleInterface.PackageLoadedParam, xposed: XposedInterface) {
        val classLoader = param.getDefaultClassLoader()
        hookBottomBar(classLoader, xposed, isDouyin = true)
    }

    private fun hookBottomBar(classLoader: ClassLoader, xposed: XposedInterface, isDouyin: Boolean) {
        if (isHooked) return

        try {
            // Hook MainActivity to get reference and inject our bar
            hookMainActivity(classLoader, xposed)
            
            // Hook the native bottom bar to hide/replace it
            hookNativeBottomBar(classLoader, xposed, isDouyin)
            
            // Hook feed scroll to trigger shrink/expand
            hookFeedScroll(classLoader, xposed)
            
            // Hook tab selection to sync with our glass bar
            hookTabSelection(classLoader, xposed, isDouyin)
            
            isHooked = true
            Log.i(TAG, "Bottom bar replacement hooks applied (douyin=$isDouyin)")
        } catch (e: Exception) {
            Log.e(TAG, "Error hooking bottom bar: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun hookMainActivity(classLoader: ClassLoader, xposed: XposedInterface) {
        try {
            val mainActivityClass = classLoader.loadClass(TIKTOK_MAIN_ACTIVITY)
            
            // Hook onCreate to inject our glass bottom bar
            val onCreateMethod = mainActivityClass.getDeclaredMethod("onCreate", android.os.Bundle::class.java)
            
            xposed.hook(onCreateMethod).intercept { chain ->
                val activity = chain.thisObject as Activity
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
                
                chain.proceed()
            }
            
            // Hook onDestroy to cleanup
            val onDestroyMethod = mainActivityClass.getDeclaredMethod("onDestroy")
            
            xposed.hook(onDestroyMethod).intercept { chain ->
                cleanupGlassBottomBar()
                currentActivity = null
                chain.proceed()
            }
            
            Log.i(TAG, "MainActivity hooked")
        } catch (e: Exception) {
            Log.e(TAG, "MainActivity hook failed: ${e.message}")
        }
    }

    private fun hookNativeBottomBar(classLoader: ClassLoader, xposed: XposedInterface, isDouyin: Boolean) {
        val bottomBarClasses = if (isDouyin) {
            listOf(DOUYIN_BOTTOM_NAV_BAR, DOUYIN_TAB_BAR_LAYOUT, DOUYIN_BOTTOM_TAB_BAR, DOUYIN_MAIN_TAB_VIEW)
        } else {
            listOf(TIKTOK_BOTTOM_NAV_BAR, TIKTOK_TAB_BAR_LAYOUT, TIKTOK_MAIN_TAB_VIEW)
        }

        var hooked = false
        for (className in bottomBarClasses) {
            try {
                val clazz = classLoader.loadClass(className)
                
                // Hide the native bottom bar by making it invisible/gone
                val onLayoutMethod = clazz.getDeclaredMethod("onLayout", Boolean::class.java, Int::class.java, Int::class.java, Int::class.java, Int::class.java)
                
                xposed.hook(onLayoutMethod).intercept { chain ->
                    val nativeBar = chain.thisObject as View
                    // Hide native bar but keep it in hierarchy for touch handling
                    nativeBar.visibility = View.INVISIBLE
                    nativeBar.alpha = 0f
                    nativeBar.setLayerType(View.LAYER_TYPE_NONE, null)
                    chain.proceed()
                }
                
                // Also hook setVisibility to keep it hidden
                val setVisibilityMethod = clazz.getDeclaredMethod("setVisibility", Int::class.java)
                
                xposed.hook(setVisibilityMethod).intercept { chain ->
                    if (chain.args[0] as Int == View.VISIBLE) {
                        // Prevent showing by setting visibility to INVISIBLE
                        val nativeBar = chain.thisObject as View
                        nativeBar.visibility = View.INVISIBLE
                        nativeBar.alpha = 0f
                    }
                    chain.proceed()
                }
                
                // Also hook onAttachedToWindow to hide immediately
                val onAttachedMethod = clazz.getDeclaredMethod("onAttachedToWindow")
                xposed.hook(onAttachedMethod).intercept { chain ->
                    val nativeBar = chain.thisObject as View
                    nativeBar.visibility = View.INVISIBLE
                    nativeBar.alpha = 0f
                    chain.proceed()
                }
                
                Log.i(TAG, "Hidden native bottom bar: $className")
                hooked = true
                break
            } catch (e: Exception) {
                Log.e(TAG, "Native bar class $className not found: ${e.message}")
            }
        }
        
        // If no known class worked, try to find ANY bottom navigation view in the hierarchy
        if (!hooked) {
            Log.w(TAG, "No known bottom bar class found, trying fallback...")
            // The glass bar will still be injected and brought to front
        }
    }

    private fun hookFeedScroll(classLoader: ClassLoader, xposed: XposedInterface) {
        try {
            val feedPagerClass = classLoader.loadClass(FEED_VIEW_PAGER)
            val onPageScrolledMethod = feedPagerClass.getDeclaredMethod("onPageScrolled", Int::class.java, Float::class.java, Int::class.java)
            
            xposed.hook(onPageScrolledMethod).intercept { chain ->
                val position = chain.args[0] as Int
                val offset = chain.args[1] as Float
                val offsetPixels = chain.args[2] as Int
                
                // Detect scroll direction and notify glass bar
                GlassScrollController.onFeedScroll(position, offset, offsetPixels)
                
                chain.proceed()
            }
            
            Log.i(TAG, "FeedViewPager scroll hooked")
        } catch (e: Exception) {
            Log.e(TAG, "FeedViewPager hook failed: ${e.message}")
        }

        // Also try FeedContainer for Douyin
        try {
            val feedContainerClass = classLoader.loadClass(FEED_CONTAINER)
            val onScrollChangedMethod = feedContainerClass.getDeclaredMethod("onScrollChanged", Int::class.java, Int::class.java, Int::class.java, Int::class.java)
            
            xposed.hook(onScrollChangedMethod).intercept { chain ->
                val scrollX = chain.args[0] as Int
                val scrollY = chain.args[1] as Int
                val oldScrollX = chain.args[2] as Int
                val oldScrollY = chain.args[3] as Int
                
                val isScrollingDown = scrollY > oldScrollY
                GlassScrollController.onContainerScroll(scrollY, isScrollingDown)
                
                chain.proceed()
            }
            
            Log.i(TAG, "FeedContainer scroll hooked")
        } catch (e: Exception) {
            // FeedContainer might not exist
        }
    }

    private fun hookTabSelection(classLoader: ClassLoader, xposed: XposedInterface, isDouyin: Boolean) {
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
                        val method = clazz.getDeclaredMethod(methodName, Int::class.java)
                        
                        xposed.hook(method).intercept { chain ->
                            val tabIndex = chain.args[0] as Int
                            glassBottomBar?.selectTab(tabIndex, animate = true)
                            chain.proceed()
                        }
                        
                        Log.i(TAG, "Hooked tab selection: $className.$methodName")
                        break
                    } catch (e: NoSuchMethodException) {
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