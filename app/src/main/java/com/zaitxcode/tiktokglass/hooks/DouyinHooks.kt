package com.zaitxcode.tiktokglass.hooks

import android.graphics.Rect
import android.util.Log
import android.view.View
import android.view.ViewGroup
import com.zaitxcode.tiktokglass.glass.GlassRenderEngine
import com.zaitxcode.tiktokglass.utils.PackageUtils
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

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

    fun hook(lpparam: XC_LoadPackage) {
        val classLoader = lpparam.classLoader

        try {
            // 1. Hook MainActivity for window flags (edge-to-edge)
            hookMainActivity(classLoader)
            
            // 2. REPLACE native bottom bar with Floating Glass Bottom Bar
            BottomBarReplacementHooks.hookDouyin(lpparam)
            
            // 3. Hook feed/video UI for glass effects on video containers
            hookFeedVideoUI(classLoader)
            
            // 4. Hook toolbar/interaction bars for glass effect
            hookToolbarUI(classLoader)
            
            // 5. Hook Douyin-specific UI components
            hookDouyinSpecificUI(classLoader)
            
            Log.i(TAG, "Douyin hooks applied successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error applying hooks: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun hookMainActivity(classLoader: ClassLoader) {
        try {
            val mainActivityClass = classLoader.loadClass(MAIN_ACTIVITY)
            
            XposedHelpers.findAndHookMethod(mainActivityClass, "onCreate", android.os.Bundle::class.java,
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        val activity = param.thisObject as android.app.Activity
                        
                        // Apply window flags for glass effect - edge to edge
                        activity.window.apply {
                            addFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION)
                            addFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
                            decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or 
                                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        }
                    }
                })
            
            Log.i(TAG, "MainActivity hooked for edge-to-edge")
        } catch (e: Exception) {
            Log.e(TAG, "MainActivity hook failed: ${e.message}")
        }
    }

    private fun hookFeedVideoUI(classLoader: ClassLoader) {
        // Hook FeedViewPager for scroll detection
        try {
            val feedPagerClass = classLoader.loadClass(FEED_VIEW_PAGER)
            
            XposedHelpers.findAndHookMethod(feedPagerClass, "onPageScrolled", Int::class.java, Float::class.java, Int::class.java,
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        val position = param.args[0] as Int
                        val offset = param.args[1] as Float
                        val offsetPixels = param.args[2] as Int
                        
                        GlassScrollController.onFeedScroll(position, offset, offsetPixels)
                    }
                })
            
            Log.i(TAG, "FeedViewPager hooked for scroll")
        } catch (e: Exception) {
            Log.e(TAG, "FeedViewPager hook failed: ${e.message}")
        }

        // Hook VideoViewHolder for per-video glass containers
        try {
            val videoHolderClass = classLoader.loadClass(VIDEO_VIEW_HOLDER)
            
            XposedHelpers.findAndHookMethod(videoHolderClass, "bindData", Any::class.java,
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        val holder = param.thisObject as View
                        applyGlassEffectToVideoContainer(holder)
                    }
                })
            
            Log.i(TAG, "VideoViewHolder hooked")
        } catch (e: Exception) {
            Log.e(TAG, "VideoViewHolder hook failed: ${e.message}")
        }
    }

    private fun hookToolbarUI(classLoader: ClassLoader) {
        // Hook top toolbar for glass effect
        try {
            val toolbarClass = classLoader.loadClass(TOOLBAR)
            XposedHelpers.findAndHookMethod(toolbarClass, "onLayout", Boolean::class.java, Int::class.java, Int::class.java, Int::class.java, Int::class.java,
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        val toolbar = param.thisObject as ViewGroup
                        applyGlassEffectToContainer(toolbar)
                    }
                })
            Log.i(TAG, "Toolbar hooked")
        } catch (e: Exception) {
            Log.e(TAG, "Toolbar not found: ${e.message}")
        }

        // Hook interaction bar (like, comment, share buttons)
        try {
            val interactionBarClass = classLoader.loadClass(INTERACTION_BAR)
            XposedHelpers.findAndHookMethod(interactionBarClass, "onLayout", Boolean::class.java, Int::class.java, Int::class.java, Int::class.java, Int::class.java,
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        val bar = param.thisObject as ViewGroup
                        applyGlassEffectToContainer(bar)
                    }
                })
            Log.i(TAG, "InteractionBar hooked")
        } catch (e: Exception) {
            Log.e(TAG, "InteractionBar not found: ${e.message}")
        }
    }

    private fun hookDouyinSpecificUI(classLoader: ClassLoader) {
        // Hook FeedContainer if exists (Douyin-specific)
        try {
            val feedContainerClass = classLoader.loadClass(DOUYIN_FEED_CONTAINER)
            
            XposedHelpers.findAndHookMethod(feedContainerClass, "onLayout", Boolean::class.java, Int::class.java, Int::class.java, Int::class.java, Int::class.java,
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        val container = param.thisObject as ViewGroup
                        applyGlassEffectToContainer(container)
                    }
                })
            
            Log.i(TAG, "Douyin FeedContainer hooked")
        } catch (e: Exception) {
            Log.e(TAG, "FeedContainer not found: ${e.message}")
        }

        // Try to hook any ViewPager2 or RecyclerView in feed
        try {
            val viewPager2Class = classLoader.loadClass("androidx.viewpager2.widget.ViewPager2")
            XposedHelpers.findAndHookMethod(viewPager2Class, "onPageScrolled", Int::class.java, Float::class.java, Int::class.java,
                object : XposedHelpers.XC_MethodHook() {
                    override fun beforeHookedMethod(param: XposedHelpers.MethodHookParam) {
                        val position = param.args[0] as Int
                        val offset = param.args[1] as Float
                        val offsetPixels = param.args[2] as Int
                        GlassScrollController.onFeedScroll(position, offset, offsetPixels)
                    }
                })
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