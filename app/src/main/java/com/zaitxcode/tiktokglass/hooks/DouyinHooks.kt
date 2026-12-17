package com.zaitxcode.tiktokglass.hooks

import android.graphics.Rect
import android.util.Log
import android.view.View
import android.view.ViewGroup
import com.zaitxcode.tiktokglass.glass.GlassRenderEngine
import com.zaitxcode.tiktokglass.utils.PackageUtils
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModuleInterface
import java.lang.reflect.Method

object DouyinHooks {

    private const val TAG = "TikTokGlass:DouyinHooks"

    // Douyin package: com.ss.android.ugc.aweme
    // Main UI classes for Douyin
    private const val MAIN_ACTIVITY = "com.ss.android.ugc.aweme.main.MainActivity"
    private const val HOME_FRAGMENT = "com.ss.android.ugc.aweme.homepage.ui.HomeFragment"
    private const val FEED_VIEW_PAGER = "com.ss.android.ugc.aweme.feed.ui.FeedViewPager"
    private const val VIDEO_VIEW_HOLDER = "com.ss.android.ugc.aweme.feed.ui.VideoViewHolder"
    
    // Douyin-specific classes
    private const val DOUYIN_MAIN_TAB_VIEW = "com.ss.android.ugc.aweme.main.tab.MainTabView"
    private const val DOUYIN_BOTTOM_TAB_BAR = "com.ss.android.ugc.aweme.main.bottomtab.BottomTabBar"
    private const val DOUYIN_FEED_CONTAINER = "com.ss.android.ugc.aweme.feed.FeedContainer"
    
    // Video player and UI components for glass effects
    private const val VIDEO_PLAYER_VIEW = "com.ss.android.ugc.aweme.feed.ui.VideoPlayerView"
    private const val VIDEO_CONTAINER = "com.ss.android.ugc.aweme.feed.ui.VideoContainer"
    private const val TOOLBAR = "com.ss.android.ugc.aweme.feed.ui.ToolBar"
    private const val INTERACTION_BAR = "com.ss.android.ugc.aweme.feed.ui.InteractionBar"

    fun hook(param: XposedModuleInterface.PackageLoadedParam, xposed: XposedInterface) {
        val classLoader = param.getDefaultClassLoader()

        try {
            // 1. Hook MainActivity for window flags (edge-to-edge)
            hookMainActivity(classLoader, xposed)
            
            // 2. REPLACE native bottom bar with Floating Glass Bottom Bar
            BottomBarReplacementHooks.hookDouyin(param, xposed)
            
            // 3. Hook feed/video UI for glass effects on video containers
            hookFeedVideoUI(classLoader, xposed)
            
            // 4. Hook toolbar/interaction bars for glass effect
            hookToolbarUI(classLoader, xposed)
            
            // 5. Hook Douyin-specific UI components
            hookDouyinSpecificUI(classLoader, xposed)
            
            Log.i(TAG, "Douyin hooks applied successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error applying hooks: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun hookMainActivity(classLoader: ClassLoader, xposed: XposedInterface) {
        try {
            val mainActivityClass = classLoader.loadClass(MAIN_ACTIVITY)
            
            val onCreateMethod = mainActivityClass.getDeclaredMethod("onCreate", android.os.Bundle::class.java)
            
            xposed.hook(onCreateMethod).intercept { chain ->
                val activity = chain.thisObject as android.app.Activity
                
                // Apply window flags for glass effect - edge to edge
                activity.window.apply {
                    addFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION)
                    addFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
                    decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or 
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                }
                
                chain.proceed()
            }
            
            Log.i(TAG, "MainActivity hooked for edge-to-edge")
        } catch (e: Exception) {
            Log.e(TAG, "MainActivity hook failed: ${e.message}")
        }
    }

    private fun hookFeedVideoUI(classLoader: ClassLoader, xposed: XposedInterface) {
        // Hook FeedViewPager for scroll detection
        try {
            val feedPagerClass = classLoader.loadClass(FEED_VIEW_PAGER)
            val onPageScrolledMethod = feedPagerClass.getDeclaredMethod("onPageScrolled", Int::class.java, Float::class.java, Int::class.java)
            
            xposed.hook(onPageScrolledMethod).intercept { chain ->
                val position = chain.args[0] as Int
                val offset = chain.args[1] as Float
                val offsetPixels = chain.args[2] as Int
                
                GlassScrollController.onFeedScroll(position, offset, offsetPixels)
                
                chain.proceed()
            }
            
            Log.i(TAG, "FeedViewPager hooked for scroll")
        } catch (e: Exception) {
            Log.e(TAG, "FeedViewPager hook failed: ${e.message}")
        }

        // Hook VideoViewHolder for per-video glass containers
        try {
            val videoHolderClass = classLoader.loadClass(VIDEO_VIEW_HOLDER)
            val bindDataMethod = videoHolderClass.getDeclaredMethod("bindData", Any::class.java)
            
            xposed.hook(bindDataMethod).intercept { chain ->
                val holder = chain.thisObject as View
                applyGlassEffectToVideoContainer(holder)
                chain.proceed()
            }
            
            Log.i(TAG, "VideoViewHolder hooked")
        } catch (e: Exception) {
            Log.e(TAG, "VideoViewHolder hook failed: ${e.message}")
        }
    }

    private fun hookToolbarUI(classLoader: ClassLoader, xposed: XposedInterface) {
        // Hook top toolbar for glass effect
        try {
            val toolbarClass = classLoader.loadClass(TOOLBAR)
            val onLayoutMethod = toolbarClass.getDeclaredMethod("onLayout", Boolean::class.java, Int::class.java, Int::class.java, Int::class.java, Int::class.java)
            
            xposed.hook(onLayoutMethod).intercept { chain ->
                val toolbar = chain.thisObject as ViewGroup
                applyGlassEffectToContainer(toolbar)
                chain.proceed()
            }
            
            Log.i(TAG, "Toolbar hooked")
        } catch (e: Exception) {
            Log.e(TAG, "Toolbar not found: ${e.message}")
        }

        // Hook interaction bar (like, comment, share buttons)
        try {
            val interactionBarClass = classLoader.loadClass(INTERACTION_BAR)
            val onLayoutMethod = interactionBarClass.getDeclaredMethod("onLayout", Boolean::class.java, Int::class.java, Int::class.java, Int::class.java, Int::class.java)
            
            xposed.hook(onLayoutMethod).intercept { chain ->
                val bar = chain.thisObject as ViewGroup
                applyGlassEffectToContainer(bar)
                chain.proceed()
            }
            
            Log.i(TAG, "InteractionBar hooked")
        } catch (e: Exception) {
            Log.e(TAG, "InteractionBar not found: ${e.message}")
        }
    }

    private fun hookDouyinSpecificUI(classLoader: ClassLoader, xposed: XposedInterface) {
        // Hook FeedContainer if exists (Douyin-specific)
        try {
            val feedContainerClass = classLoader.loadClass(DOUYIN_FEED_CONTAINER)
            val onLayoutMethod = feedContainerClass.getDeclaredMethod("onLayout", Boolean::class.java, Int::class.java, Int::class.java, Int::class.java, Int::class.java)
            
            xposed.hook(onLayoutMethod).intercept { chain ->
                val container = chain.thisObject as ViewGroup
                applyGlassEffectToContainer(container)
                chain.proceed()
            }
            
            Log.i(TAG, "Douyin FeedContainer hooked")
        } catch (e: Exception) {
            Log.e(TAG, "FeedContainer not found: ${e.message}")
        }

        // Try to hook any ViewPager2 or RecyclerView in feed
        try {
            val viewPager2Class = classLoader.loadClass("androidx.viewpager2.widget.ViewPager2")
            val onPageScrolledMethod = viewPager2Class.getDeclaredMethod("onPageScrolled", Int::class.java, Float::class.java, Int::class.java)
            
            xposed.hook(onPageScrolledMethod).intercept { chain ->
                val position = chain.args[0] as Int
                val offset = chain.args[1] as Float
                val offsetPixels = chain.args[2] as Int
                GlassScrollController.onFeedScroll(position, offset, offsetPixels)
                chain.proceed()
            }
            
            Log.i(TAG, "ViewPager2 hooked")
        } catch (e: Exception) {
            // ViewPager2 might not be used
        }
    }

    private fun applyGlassEffectToVideoContainer(view: View) {
        view.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            view.outlineProvider = object : android.view.ViewOutlineProvider() {
                override fun getOutline(view: View, outline: android.graphics.Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, 16f)
                }
            }
            view.clipToOutline = true
        }
    }

    private fun applyGlassEffectToContainer(container: ViewGroup) {
        container.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        container.clipToOutline = false
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            container.outlineProvider = object : android.view.ViewOutlineProvider() {
                override fun getOutline(view: View, outline: android.graphics.Outline) {
                    val radius = 20f
                    outline.setRoundRect(0, 0, view.width, view.height, radius)
                }
            }
            container.setClipToOutline(false)
        }
    }
}