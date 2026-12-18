package com.zaitxcode.tiktokglass.glass

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import androidx.annotation.ColorInt
import androidx.core.view.ViewCompat
import com.zaitxcode.tiktokglass.utils.GlassColor
import com.zaitxcode.tiktokglass.utils.GlassTab
import com.zaitxcode.tiktokglass.utils.GlassUtils
import com.zaitxcode.tiktokglass.utils.PackageUtils
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Floating Glass Bottom Bar - iOS 26 Liquid Glass Style
 * Features:
 * - Floating capsule/pill with soft glass effect
 * - Smooth spring animations for tab switching
 * - Shrinks on scroll, expands on scroll up
 * - Drag-to-switch tabs
 * - Adaptive width per tab label
 * - Runs on RenderThread for 60fps
 */
class FloatingGlassBottomBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    private val glassEngine = GlassRenderEngine(context)
    
    // Tab configuration
    private var tabs = mutableListOf<GlassTab>()
    private var selectedIndex = 0
    private var targetSelectedIndex = 0
    
    // Animation state
    private var pillAnimProgress = 0f // 0-1 for pill slide animation
    private var shrinkAnimProgress = 0f // 0 = expanded, 1 = fully shrunk
    private var isScrolling = false
    private var lastScrollY = 0
    
    // Touch handling for drag-to-switch
    private var isDragging = false
    private var dragStartX = 0f
    private var dragCurrentX = 0f
    private var dragStartIndex = 0
    private var targetPillPosition = 0f
    
    // Layout dimensions
    private var barHeight = 0
    private var barWidth = 0
    private var screenWidth = 0
    private var horizontalPadding = 0
    private var verticalPadding = 0
    private var pillHorizontalPadding = 0
    private var pillVerticalPadding = 0
    private var cornerRadius = 0f
    private var pillCornerRadius = 0f
    
    // Colors (iOS 26 style)
    private var selectedColor = GlassColor.fromHex(0xFF000000) // Black for light, White for dark
    private var unselectedColor = GlassColor.fromHex(0x80000000) // 50% opacity
    private var accentColor = GlassColor.fromHex(0xFF007AFF) // iOS Blue
    private var glassTintColor = GlassColor.fromHex(0xFFFFFFFF)
    private var glassTintIntensity = 0.12f
    private var blurRadius = 20f
    
    // Animation controllers
    private val pillAnimator = ValueAnimator()
    private val shrinkAnimator = ValueAnimator()
    private val expandAnimator = ValueAnimator()
    
    // Callback for tab selection
    private var onTabSelectedListener: ((Int) -> Unit)? = null
    
    // Render thread optimization
    private val isAttachedToWindow = AtomicBoolean(false)
    
    init {
        initDimensions()
        initAnimators()
        setupTabsForCurrentApp()
        setWillNotDraw(false)
        ViewCompat.setLayerType(this, ViewCompat.LAYER_TYPE_HARDWARE, null)
        
        // Ensure we're drawn on top
        setZ(1000f)
    }
    
    private fun initDimensions() {
        val resources = context.resources
        val displayMetrics = resources.displayMetrics
        screenWidth = displayMetrics.widthPixels
        
        // iOS 26 style dimensions
        barHeight = (56 * displayMetrics.density).toInt()
        horizontalPadding = (16 * displayMetrics.density).toInt()
        verticalPadding = (8 * displayMetrics.density).toInt()
        pillHorizontalPadding = (12 * displayMetrics.density).toInt()
        pillVerticalPadding = (6 * displayMetrics.density).toInt()
        cornerRadius = (28 * displayMetrics.density)
        pillCornerRadius = (100 * displayMetrics.density) // Fully rounded pill
        
        // Configure glass engine - iOS 26 liquid glass style
        glassEngine.setBlurRadius(30f) // Stronger blur
        glassEngine.setTintColor(GlassColor.fromHex(0xFFFFFFFF), 0.08f) // Very subtle white tint
        glassEngine.setGlassAlpha(0.9f) // High transparency
        glassEngine.setDarkTheme(true) // Dark theme for TikTok
    }
    
    private fun initAnimators() {
        // Pill slide animation (spring physics)
        pillAnimator.apply {
            duration = 250L
            interpolator = OvershootInterpolator(1.2f)
            addUpdateListener { animation ->
                pillAnimProgress = animation.animatedValue as Float
                invalidate()
            }
        }
        
        // Shrink animation (scroll down)
        shrinkAnimator.apply {
            duration = 200L
            interpolator = android.view.animation.DecelerateInterpolator()
            addUpdateListener { animation ->
                shrinkAnimProgress = animation.animatedValue as Float
                requestLayout()
                invalidate()
            }
        }
        
        // Expand animation (scroll up)
        expandAnimator.apply {
            duration = 300L
            interpolator = OvershootInterpolator(1.1f)
            addUpdateListener { animation ->
                shrinkAnimProgress = 1f - (animation.animatedValue as Float)
                requestLayout()
                invalidate()
            }
        }
    }
    
    private fun setupTabsForCurrentApp() {
        // Detect which app we're in and configure tabs accordingly
        val packageName = context.packageName
        val variant = PackageUtils.getTikTokVariant(packageName)
        
        when (variant) {
            PackageUtils.TikTokVariant.GLOBAL,
            PackageUtils.TikTokVariant.GLOBAL_OLD -> setupTikTokGlobalTabs()
            PackageUtils.TikTokVariant.DOUYIN,
            PackageUtils.TikTokVariant.DOUYIN_LITE,
            PackageUtils.TikTokVariant.DOUYIN_SPEED -> setupDouyinTabs()
            else -> setupTikTokGlobalTabs()
        }
    }
    
    private fun setupTikTokGlobalTabs() {
        // TikTok Global: Home, Friends, Create (+), Inbox, Profile
        tabs = mutableListOf(
            GlassTab(
                id = "home",
                label = "Home",
                icon = null, // Will be set via reflection from app resources
                selectedColor = selectedColor,
                unselectedColor = unselectedColor,
                accentColor = accentColor
            ),
            GlassTab(
                id = "friends",
                label = "Friends",
                icon = null,
                selectedColor = selectedColor,
                unselectedColor = unselectedColor,
                accentColor = accentColor
            ),
            GlassTab(
                id = "create",
                label = "",
                icon = null, // Plus icon
                selectedColor = GlassColor.fromHex(0xFFFFFFFF), // White on colored pill
                unselectedColor = GlassColor.fromHex(0xFFFFFFFF),
                accentColor = GlassColor.fromHex(0xFF000000) // Black pill for create
            ),
            GlassTab(
                id = "inbox",
                label = "Inbox",
                icon = null,
                selectedColor = selectedColor,
                unselectedColor = unselectedColor,
                accentColor = accentColor
            ),
            GlassTab(
                id = "profile",
                label = "Profile",
                icon = null,
                selectedColor = selectedColor,
                unselectedColor = unselectedColor,
                accentColor = accentColor
            )
        )
    }
    
    private fun setupDouyinTabs() {
        // Douyin: Home, Following, Live, Mall, Profile (5 tabs, no center create)
        tabs = mutableListOf(
            GlassTab(
                id = "home",
                label = "首页",
                icon = null,
                selectedColor = selectedColor,
                unselectedColor = unselectedColor,
                accentColor = accentColor
            ),
            GlassTab(
                id = "following",
                label = "关注",
                icon = null,
                selectedColor = selectedColor,
                unselectedColor = unselectedColor,
                accentColor = accentColor
            ),
            GlassTab(
                id = "live",
                label = "直播",
                icon = null,
                selectedColor = selectedColor,
                unselectedColor = unselectedColor,
                accentColor = accentColor
            ),
            GlassTab(
                id = "mall",
                label = "商城",
                icon = null,
                selectedColor = selectedColor,
                unselectedColor = unselectedColor,
                accentColor = accentColor
            ),
            GlassTab(
                id = "profile",
                label = "我",
                icon = null,
                selectedColor = selectedColor,
                unselectedColor = unselectedColor,
                accentColor = accentColor
            )
        )
    }
    
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isAttachedToWindow.set(true)
    }
    
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isAttachedToWindow.set(false)
        glassEngine.cleanup()
        pillAnimator.cancel()
        shrinkAnimator.cancel()
        expandAnimator.cancel()
    }
    
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        
        // Full width minus horizontal margins
        val desiredWidth = if (widthMode == MeasureSpec.EXACTLY) widthSize else screenWidth
        barWidth = desiredWidth - 2 * horizontalPadding
        
        // Calculate height with shrink animation
        val currentHeight = (barHeight * (1f - shrinkAnimProgress * 0.6f)).toInt()
        
        setMeasuredDimension(desiredWidth, currentHeight + verticalPadding * 2)
        
        // Measure children (tab indicators)
        measureChildren(
            MeasureSpec.makeMeasureSpec(barWidth, MeasureSpec.AT_MOST),
            MeasureSpec.makeMeasureSpec(currentHeight, MeasureSpec.EXACTLY)
        )
    }
    
    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        // Position the floating bar at bottom with horizontal padding
        val barLeft = horizontalPadding
        val barTop = verticalPadding + (measuredHeight - verticalPadding * 2 - (barHeight * (1f - shrinkAnimProgress * 0.6f)).toInt()) / 2
        val barRight = barLeft + barWidth
        val barBottom = barTop + (barHeight * (1f - shrinkAnimProgress * 0.6f)).toInt()
        
        // Layout children if any
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.visibility != GONE) {
                child.layout(barLeft, barTop, barRight, barBottom)
            }
        }
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (!isAttachedToWindow.get()) return
        
        val barBounds = RectF(
            horizontalPadding.toFloat(),
            verticalPadding.toFloat(),
            (width - horizontalPadding).toFloat(),
            (verticalPadding + (barHeight * (1f - shrinkAnimProgress * 0.6f))).toFloat()
        )
        
        // Calculate pill position with animation
        val currentPillIndex = GlassUtils.lerp(selectedIndex.toFloat(), targetSelectedIndex.toFloat(), pillAnimProgress)
        val pillBounds = calculatePillBounds(barBounds, currentPillIndex)
        
        // 1. Draw main glass bar background
        val currentCornerRadius = GlassUtils.lerp(cornerRadius, pillCornerRadius, shrinkAnimProgress)
        glassEngine.renderGlass(canvas, barBounds, currentCornerRadius)
        
        // 2. Draw pill (selected tab indicator)
        if (tabs.isNotEmpty()) {
            val selectedTab = tabs[selectedIndex]
            glassEngine.renderGlass(canvas, pillBounds, pillCornerRadius)
            
            // Draw pill accent
            drawPillAccent(canvas, pillBounds, selectedTab)
        }
        
        // 3. Draw tab icons and labels
        drawTabContent(canvas, barBounds, pillBounds)
        
        // 4. Update glass engine animations
        glassEngine.updateAnimations(16) // ~60fps
    }
    
    private fun calculatePillBounds(barBounds: RectF, pillIndexFloat: Float): RectF {
        val tabCount = tabs.size
        if (tabCount == 0) return RectF(0f, 0f, 0f, 0f)
        
        val tabWidth = barBounds.width() / tabCount
        val index = pillIndexFloat.coerceIn(0f, (tabCount - 1).toFloat())
        
        val left = barBounds.left + tabWidth * index + pillHorizontalPadding
        val right = left + tabWidth - 2 * pillHorizontalPadding
        val top = barBounds.top + pillVerticalPadding
        val bottom = barBounds.bottom - pillVerticalPadding
        
        return RectF(left, top, right, bottom)
    }
    
    private fun drawPillAccent(canvas: Canvas, bounds: RectF, tab: GlassTab) {
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tab.accentColor.copy(alpha = 0.18f).toArgb()
            isAntiAlias = true
            style = Paint.Style.FILL
        }
        
        val accentPath = Path().apply {
            addRoundRect(bounds, pillCornerRadius, pillCornerRadius, Path.Direction.CW)
        }
        
        canvas.drawPath(accentPath, accentPaint)
    }
    
    private fun drawTabContent(canvas: Canvas, barBounds: RectF, pillBounds: RectF) {
        val tabCount = tabs.size
        if (tabCount == 0) return
        
        val tabWidth = barBounds.width() / tabCount
        
        tabs.forEachIndexed { index, tab ->
            val tabCenterX = barBounds.left + tabWidth * (index + 0.5f)
            val tabCenterY = barBounds.centerY()
            
            // Calculate selection progress (for smooth transitions)
            val distanceFromPill = GlassUtils.abs(index.toFloat() - GlassUtils.lerp(selectedIndex.toFloat(), targetSelectedIndex.toFloat(), pillAnimProgress))
            val selectionProgress = GlassUtils.max(0f, 1f - distanceFromPill)
            
            // Interpolate colors
            val iconColor = GlassUtils.interpolateColor(
                tab.unselectedColor.toArgb(),
                tab.selectedColor.toArgb(),
                selectionProgress
            )
            val labelColor = GlassUtils.interpolateColor(
                tab.unselectedColor.toArgb(),
                tab.selectedColor.toArgb(),
                selectionProgress
            )
            
            // Draw icon (skip for create tab which has no label)
            if (tab.icon != null || tab.id != "create") {
                drawTabIcon(canvas, tab.icon, tabCenterX, tabCenterY - GlassUtils.dpToPx(context, 8f), GlassColor(iconColor), selectionProgress > 0.5f)
            }
            
            // Draw label (skip for create tab)
            if (tab.label.isNotEmpty()) {
                drawTabLabel(canvas, tab.label, tabCenterX, tabCenterY + GlassUtils.spToPx(context, 16f), GlassColor(labelColor), selectionProgress > 0.5f)
            }
            
            // Special handling for create tab (center + button)
            if (tab.id == "create") {
                drawCreateButton(canvas, tabCenterX, tabCenterY, selectionProgress)
            }
        }
    }
    
    private fun drawCreateButton(canvas: Canvas, centerX: Float, centerY: Float, progress: Float) {
        // Draw circular create button with glass effect
        val buttonRadius = GlassUtils.dpToPx(context, GlassUtils.lerp(24f, 32f, progress))
        val buttonBounds = RectF(
            centerX - buttonRadius,
            centerY - buttonRadius,
            centerX + buttonRadius,
            centerY + buttonRadius
        )
        
        // Glass background for create button
        glassEngine.renderGlass(canvas, buttonBounds, buttonRadius)
        
        // Plus icon
        val plusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GlassColor.fromHex(0xFF000000).toArgb()
            strokeWidth = GlassUtils.dpToPx(context, 3f)
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
            style = Paint.Style.STROKE
        }
        
        val plusSize = GlassUtils.dpToPx(context, 16f)
        canvas.drawLine(
            centerX - plusSize / 2, centerY,
            centerX + plusSize / 2, centerY,
            plusPaint
        )
        canvas.drawLine(
            centerX, centerY - plusSize / 2,
            centerX, centerY + plusSize / 2,
            plusPaint
        )
    }
    
    private fun drawTabIcon(
        canvas: Canvas,
        icon: Drawable?,
        x: Float,
        y: Float,
        color: GlassColor,
        isSelected: Boolean
    ) {
        icon?.apply {
            setTint(color.toArgb())
            val size = GlassUtils.dpToPx(context, if (isSelected) 28f else 24f)
            setBounds(
                (x - size / 2f).toInt(),
                (y - size / 2f).toInt(),
                (x + size / 2f).toInt(),
                (y + size / 2f).toInt()
            )
            draw(canvas)
        }
    }
    
    private fun drawTabLabel(
        canvas: Canvas,
        label: String,
        x: Float,
        y: Float,
        color: GlassColor,
        isSelected: Boolean
    ) {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color.toArgb()
            textSize = GlassUtils.spToPx(context, if (isSelected) 12f else 10f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        
        canvas.drawText(label, x, y, textPaint)
    }
    
    // Touch handling for drag-to-switch
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                dragStartX = event.x
                dragCurrentX = event.x
                dragStartIndex = selectedIndex
                isDragging = true
                targetPillPosition = selectedIndex.toFloat()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (isDragging) {
                    dragCurrentX = event.x
                    val deltaX = dragCurrentX - dragStartX
                    val tabWidth = width.toFloat() / tabs.size
                    val tabDelta = deltaX / tabWidth
                    
                    // Update pill position during drag
                    targetPillPosition = (dragStartIndex - tabDelta).coerceIn(0f, (tabs.size - 1).toFloat())
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (isDragging) {
                    isDragging = false
                    // Snap to nearest tab
                    val newIndex = Math.round(targetPillPosition).toInt().coerceIn(0, tabs.size - 1)
                    selectTab(newIndex, animate = true)
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }
    
    /**
     * Public API: Select a tab
     */
    fun selectTab(index: Int, animate: Boolean = true) {
        if (index < 0 || index >= tabs.size) return
        if (index == selectedIndex && !animate) return
        
        selectedIndex = index
        targetSelectedIndex = index
        
        if (animate) {
            pillAnimator.cancel()
            pillAnimator.start()
        } else {
            pillAnimProgress = 1f
            invalidate()
        }
        
        onTabSelectedListener?.invoke(index)
    }
    
    /**
     * Public API: Handle scroll events (shrink/expand)
     */
    fun onScroll(scrollY: Int, isScrollingDown: Boolean) {
        if (isScrollingDown && !isScrolling) {
            // Start shrinking
            isScrolling = true
            expandAnimator.cancel()
            shrinkAnimator.start()
        } else if (!isScrollingDown && isScrolling) {
            // Start expanding
            isScrolling = false
            shrinkAnimator.cancel()
            expandAnimator.start()
        }
        lastScrollY = scrollY
    }
    
    /**
     * Public API: Set tab selection listener
     */
    fun setOnTabSelectedListener(listener: (Int) -> Unit) {
        onTabSelectedListener = listener
    }
    
    /**
     * Public API: Update glass appearance
     */
    fun setGlassAppearance(
        blurRadius: Float = this.blurRadius,
        tintColor: GlassColor = this.glassTintColor,
        tintIntensity: Float = this.glassTintIntensity,
        isDarkTheme: Boolean = false
    ) {
        this.blurRadius = blurRadius
        this.glassTintColor = tintColor
        this.glassTintIntensity = tintIntensity
        
        glassEngine.setBlurRadius(blurRadius)
        glassEngine.setTintColor(tintColor, tintIntensity)
        glassEngine.setDarkTheme(isDarkTheme)
        
        invalidate()
    }
    
    // Helper functions using GlassUtils
    private fun lerp(start: Float, end: Float, progress: Float): Float = GlassUtils.lerp(start, end, progress)
}