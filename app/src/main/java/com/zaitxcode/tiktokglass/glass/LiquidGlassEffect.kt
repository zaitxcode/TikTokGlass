package com.zaitxcode.tiktokglass.glass

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import com.zaitxcode.tiktokglass.utils.GlassColor
import com.zaitxcode.tiktokglass.utils.GlassUtils
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Advanced Liquid Glass Effect Engine
 * Based on iOS 26 Liquid Glass & LiquidTab principles
 * Features:
 * - Multi-layered glass with depth
 * - Dynamic caustics/refraction
 * - Adaptive blur based on content
 * - Liquid-like spring animations
 * - Top tab bar support
 * - Video seekbar with glass effect
 */
class LiquidGlassEffect(private val context: Context) {

    companion object {
        // Liquid glass constants
        const val DEFAULT_BLUR_RADIUS = 30f
        const val MAX_BLUR_RADIUS = 60f
        const val LIQUID_BLUR_RADIUS = 40f
        const val CAUSTIC_INTENSITY = 0.15f
        const val REFRACTION_INDEX = 1.33f // Water-like refraction
        const val SPECULAR_POWER = 32f
        const val FRESNEL_BIAS = 0.1f
        const val FRESNEL_POWER = 5f

        // Animation
        const val LIQUID_SPRING_STIFFNESS = 300f
        const val LIQUID_SPRING_DAMPING = 22f
        const val LIQUID_SPRING_MASS = 1f

        // Dimensions
        const val BAR_HEIGHT = 56f
        const val BAR_HORIZONTAL_PADDING = 16f
        const val BAR_VERTICAL_PADDING = 8f
        const val PILL_HORIZONTAL_PADDING = 12f
        const val PILL_VERTICAL_PADDING = 6f
        const val CORNER_RADIUS = 28f
        const val PILL_CORNER_RADIUS = 100f

        // Top tab bar
        const val TOP_TAB_HEIGHT = 44f
        const val TOP_TAB_PADDING = 8f

        // Video seekbar
        const val SEEKBAR_HEIGHT = 4f
        const val SEEKBAR_THUMB_SIZE = 16f
    }

    // RenderScript for blur
    private var renderScript: RenderScript? = null
    private var blurScript: ScriptIntrinsicBlur? = null

    // Paints
    private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isDither = true
        isFilterBitmap = true
    }

    private val causticPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        isDither = true
    }

    private val specularPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        isDither = true
    }

    private val refractionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isDither = true
    }

    private val innerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        isDither = true
    }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 0.5f
        isDither = true
    }

    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        isDither = true
    }

    // State
    private var currentBlurRadius = DEFAULT_BLUR_RADIUS
    private var currentTintColor = GlassColor.fromHex(0xFFFFFFFF)
    private var currentTintIntensity = 0.08f
    private var isDarkTheme = true
    private var glassAlpha = 0.9f

    // Animation state
    private var shrinkProgress = 0f
    private var targetShrinkProgress = 0f
    private var pillPosition = 0f
    private var targetPillPosition = 0f

    // Liquid animation (spring physics)
    private var liquidVelocity = 0f
    private var lastFrameTime = 0L

    // Caustics
    private var causticPhase = 0f

    init {
        initRenderScript()
    }

    private fun initRenderScript() {
        try {
            renderScript = RenderScript.create(context)
            blurScript = ScriptIntrinsicBlur.create(renderScript!!, Element.U8_4(renderScript!!))
        } catch (e: Exception) {
            // Fallback will be used
        }
    }

    /**
     * Main render function for liquid glass bar
     */
    fun renderLiquidBar(
        canvas: Canvas,
        bounds: RectF,
        cornerRadius: Float = CORNER_RADIUS,
        contentBehind: Bitmap? = null
    ) {
        val backdrop = contentBehind ?: captureBackdrop(bounds)
        val blurredBackdrop = applyBlur(backdrop, currentBlurRadius)

        canvas.save()
        val clipPath = Path().apply {
            addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.clipPath(clipPath)

        // 1. Base blurred layer
        drawBaseLayer(canvas, bounds, blurredBackdrop)

        // 2. Liquid caustics (animated light patterns)
        drawCaustics(canvas, bounds)

        // 3. Inner glow (depth)
        drawInnerGlow(canvas, bounds, cornerRadius)

        // 4. Fresnel reflection (view-angle dependent)
        drawFresnelReflection(canvas, bounds, cornerRadius)

        // 5. Refraction edge
        drawRefractionEdge(canvas, bounds, cornerRadius)

        // 6. Specular highlights
        drawSpecularHighlights(canvas, bounds, cornerRadius)

        // 7. Subtle border
        drawBorder(canvas, bounds, cornerRadius)

        canvas.restore()
    }

    /**
     * Render floating bottom bar with liquid glass pill
     */
    fun renderFloatingBottomBar(
        canvas: Canvas,
        barBounds: RectF,
        tabs: List<GlassTab>,
        selectedIndex: Int,
        pillProgress: Float,
        shrinkProgress: Float,
        isTablet: Boolean = false
    ) {
        val cornerRadius = if (isTablet) CORNER_RADIUS else PILL_CORNER_RADIUS

        // Draw main bar with liquid glass
        renderLiquidBar(canvas, barBounds, cornerRadius)

        // Calculate pill bounds with spring animation
        val pillBounds = calculatePillBounds(barBounds, tabs, selectedIndex, pillProgress)

        // Draw pill with enhanced liquid effect
        renderLiquidPill(canvas, pillBounds, tabs[selectedIndex])

        // Draw tab content
        drawTabContent(canvas, barBounds, pillBounds, tabs, selectedIndex, pillProgress)
    }

    /**
     * Render top tab bar with liquid glass
     */
    fun renderTopTabBar(
        canvas: Canvas,
        barBounds: RectF,
        tabs: List<GlassTab>,
        selectedIndex: Int,
        pillProgress: Float
    ) {
        val cornerRadius = CORNER_RADIUS

        // Draw top bar with liquid glass (thinner)
        renderLiquidBar(canvas, barBounds, cornerRadius)

        // Calculate pill bounds
        val pillBounds = calculateTopPillBounds(barBounds, tabs, selectedIndex, pillProgress)

        // Draw pill
        renderLiquidPill(canvas, pillBounds, tabs[selectedIndex])

        // Draw tab labels (no icons for top bar usually)
        drawTopTabLabels(canvas, barBounds, pillBounds, tabs, selectedIndex, pillProgress)
    }

    /**
     * Render video seekbar with liquid glass
     */
    fun renderVideoSeekbar(
        canvas: Canvas,
        bounds: RectF,
        progress: Float,
        bufferedProgress: Float,
        isDragging: Boolean,
        thumbPosition: Float
    ) {
        val cornerRadius = SEEKBAR_HEIGHT / 2

        canvas.save()
        val clipPath = Path().apply {
            addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.clipPath(clipPath)

        // Background track with liquid glass
        val trackBounds = RectF(bounds)
        renderLiquidBar(canvas, trackBounds, cornerRadius)

        // Buffered progress
        if (bufferedProgress > 0) {
            val bufferedBounds = RectF(
                bounds.left,
                bounds.top,
                bounds.left + bounds.width() * bufferedProgress,
                bounds.bottom
            )
            val bufferedPaint = Paint().apply {
                color = currentTintColor.copy(alpha = currentTintIntensity * 0.5f).toArgb()
            }
            canvas.drawRect(bufferedBounds, bufferedPaint)
        }

        // Played progress with accent color
        val playedBounds = RectF(
            bounds.left,
            bounds.top,
            bounds.left + bounds.width() * progress,
            bounds.bottom
        )
        val accentPaint = Paint().apply {
            color = GlassColor.fromHex(0xFF007DFF).copy(alpha = 0.8f).toArgb()
            style = Paint.Style.FILL
        }
        canvas.drawRect(playedBounds, accentPaint)

        // Caustics on progress
        drawCaustics(canvas, playedBounds)

        // Thumb
        if (isDragging || progress > 0 && progress < 1) {
            val thumbX = bounds.left + bounds.width() * thumbPosition
            val thumbY = bounds.centerY()
            val thumbRadius = SEEKBAR_THUMB_SIZE / 2 * (if (isDragging) 1.5f else 1f)

            val thumbBounds = RectF(
                thumbX - thumbRadius,
                thumbY - thumbRadius,
                thumbX + thumbRadius,
                thumbY + thumbRadius
            )

            // Thumb with liquid glass
            renderLiquidPill(canvas, thumbBounds, GlassTab(
                id = "thumb",
                label = "",
                icon = null,
                selectedColor = GlassColor.fromHex(0xFFFFFFFF),
                unselectedColor = GlassColor.fromHex(0xFFFFFFFF),
                accentColor = GlassColor.fromHex(0xFF007DFF)
            ))

            // Thumb glow
            val glowPaint = Paint().apply {
                color = GlassColor.fromHex(0xFF007DFF).copy(alpha = 0.4f).toArgb()
                style = Paint.Style.FILL
            }
            val glowRadius = thumbRadius * 2.5f
            canvas.drawCircle(thumbX, thumbY, glowRadius, glowPaint)
        }

        canvas.restore()
    }

    /**
     * Render enhanced liquid pill
     */
    private fun renderLiquidPill(canvas: Canvas, bounds: RectF, tab: GlassTab) {
        val pillCornerRadius = min(bounds.width(), bounds.height()) / 2

        // Multi-layer liquid pill
        canvas.save()
        val clipPath = Path().apply {
            addRoundRect(bounds, pillCornerRadius, pillCornerRadius, Path.Direction.CW)
        }
        canvas.clipPath(clipPath)

        // 1. Base liquid layer
        val liquidPaint = Paint().apply {
            color = tab.accentColor.copy(alpha = 0.15f).toArgb()
        }
        canvas.drawRect(bounds, liquidPaint)

        // 2. Liquid caustics inside pill
        drawCaustics(canvas, bounds)

        // 3. Inner highlight (liquid surface tension)
        val highlightBounds = RectF(
            bounds.left + 2,
            bounds.top + 2,
            bounds.right - 2,
            bounds.top + bounds.height() * 0.4f
        )
        val highlightShader = LinearGradient(
            highlightBounds.centerX(), highlightBounds.top,
            highlightBounds.centerX(), highlightBounds.bottom,
            intArrayOf(
                GlassColor.fromHex(0x66FFFFFF).toArgb(),
                GlassColor.fromHex(0x11FFFFFF).toArgb(),
                GlassColor.fromHex(0x00FFFFFF).toArgb()
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        val highlightPaint = Paint().apply { shader = highlightShader }
        val highlightPath = Path().apply {
            addRoundRect(highlightBounds, pillCornerRadius, pillCornerRadius, Path.Direction.CW)
        }
        canvas.drawPath(highlightPath, highlightPaint)

        // 4. Liquid edge refraction
        val edgePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            color = GlassColor.fromHex(0x44FFFFFF).toArgb()
        }
        canvas.drawRoundRect(bounds, pillCornerRadius, pillCornerRadius, edgePaint)

        canvas.restore()
    }

    /**
     * Draw base blurred layer
     */
    private fun drawBaseLayer(canvas: Canvas, bounds: RectF, blurredBackdrop: Bitmap) {
        val destRect = RectF(bounds)
        val srcRect = Rect(0, 0, blurredBackdrop.width, blurredBackdrop.height)
        basePaint.alpha = (255 * glassAlpha).toInt()
        canvas.drawBitmap(blurredBackdrop, srcRect, destRect, basePaint)

        // Tint overlay
        val tintPaint = Paint().apply {
            color = currentTintColor.copy(alpha = currentTintIntensity).toArgb()
        }
        canvas.drawRect(bounds, tintPaint)
    }

    /**
     * Draw animated caustics (light patterns through liquid)
     */
    private fun drawCaustics(canvas: Canvas, bounds: RectF) {
        causticPhase += 0.02f // Animation speed

        val causticShader = SweepGradient(
            bounds.centerX() + sin(causticPhase) * bounds.width() * 0.1f,
            bounds.centerY() + cos(causticPhase * 0.7f) * bounds.height() * 0.1f,
            intArrayOf(
                GlassColor.fromHex(0x00FFFFFF).toArgb(),
                GlassColor.fromHex(0x22FFFFFF).toArgb(),
                GlassColor.fromHex(0x00FFFFFF).toArgb()
            ),
            floatArrayOf(0f, 0.5f, 1f)
        )

        causticPaint.shader = causticShader
        canvas.drawRect(bounds, causticPaint)
        causticPaint.shader = null
    }

    /**
     * Draw inner glow for depth
     */
    private fun drawInnerGlow(canvas: Canvas, bounds: RectF, cornerRadius: Float) {
        val glowShader = RadialGradient(
            bounds.centerX(),
            bounds.centerY(),
            max(bounds.width(), bounds.height()) * 0.6f,
            intArrayOf(
                GlassColor.fromHex(0x00FFFFFF).toArgb(),
                GlassColor.fromHex(0x08FFFFFF).toArgb(),
                GlassColor.fromHex(0x00FFFFFF).toArgb()
            ),
            floatArrayOf(0f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )

        innerGlowPaint.shader = glowShader
        val glowPath = Path().apply {
            addRoundRect(
                RectF(bounds.left + 1, bounds.top + 1, bounds.right - 1, bounds.bottom - 1),
                cornerRadius - 1, cornerRadius - 1, Path.Direction.CW
            )
        }
        canvas.drawPath(glowPath, innerGlowPaint)
        innerGlowPaint.shader = null
    }

    /**
     * Draw Fresnel reflection (view-angle dependent)
     */
    private fun drawFresnelReflection(canvas: Canvas, bounds: RectF, cornerRadius: Float) {
        // Top Fresnel highlight (simulating view from above)
        val fresnelBounds = RectF(
            bounds.left,
            bounds.top,
            bounds.right,
            bounds.top + bounds.height() * 0.5f
        )

        val fresnelShader = LinearGradient(
            fresnelBounds.centerX(), fresnelBounds.top,
            fresnelBounds.centerX(), fresnelBounds.bottom,
            intArrayOf(
                GlassColor.fromHex(0x33FFFFFF).toArgb(),
                GlassColor.fromHex(0x11FFFFFF).toArgb(),
                GlassColor.fromHex(0x00FFFFFF).toArgb()
            ),
            floatArrayOf(0f, 0.3f, 1f),
            Shader.TileMode.CLAMP
        )

        specularPaint.shader = fresnelShader
        val fresnelPath = Path().apply {
            addRoundRect(fresnelBounds, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.drawPath(fresnelPath, specularPaint)
        specularPaint.shader = null
    }

    /**
     * Draw refraction edge
     */
    private fun drawRefractionEdge(canvas: Canvas, bounds: RectF, cornerRadius: Float) {
        // Vertical edges with chromatic aberration simulation
        val leftEdge = RectF(
            bounds.left,
            bounds.top + cornerRadius,
            bounds.left + 2,
            bounds.bottom - cornerRadius
        )

        val rightEdge = RectF(
            bounds.right - 2,
            bounds.top + cornerRadius,
            bounds.right,
            bounds.bottom - cornerRadius
        )

        // Left edge - cooler tone
        val leftShader = LinearGradient(
            leftEdge.left, 0f, leftEdge.right, 0f,
            intArrayOf(
                GlassColor.fromHex(0x2288CCFF).toArgb(), // Blue tint
                GlassColor.fromHex(0x00FFFFFF).toArgb()
            ),
            null, Shader.TileMode.CLAMP
        )
        refractionPaint.shader = leftShader
        canvas.drawRect(leftEdge, refractionPaint)

        // Right edge - warmer tone
        val rightShader = LinearGradient(
            rightEdge.left, 0f, rightEdge.right, 0f,
            intArrayOf(
                GlassColor.fromHex(0x00FFFFFF).toArgb(),
                GlassColor.fromHex(0x22FFCC88).toArgb() // Warm tint
            ),
            null, Shader.TileMode.CLAMP
        )
        refractionPaint.shader = rightShader
        canvas.drawRect(rightEdge, refractionPaint)

        refractionPaint.shader = null
    }

    /**
     * Draw specular highlights
     */
    private fun drawSpecularHighlights(canvas: Canvas, bounds: RectF, cornerRadius: Float) {
        // Top specular
        val specularBounds = RectF(
            bounds.left + 4,
            bounds.top + 2,
            bounds.right - 4,
            bounds.top + bounds.height() * 0.3f
        )

        val specularShader = LinearGradient(
            specularBounds.centerX(), specularBounds.top,
            specularBounds.centerX(), specularBounds.bottom,
            intArrayOf(
                GlassColor.fromHex(0x55FFFFFF).toArgb(),
                GlassColor.fromHex(0x11FFFFFF).toArgb(),
                GlassColor.fromHex(0x00FFFFFF).toArgb()
            ),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP
        )

        specularPaint.shader = specularShader
        val specularPath = Path().apply {
            addRoundRect(specularBounds, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.drawPath(specularPath, specularPaint)
        specularPaint.shader = null

        // Bottom subtle reflection
        val bottomBounds = RectF(
            bounds.left + 8,
            bounds.bottom - bounds.height() * 0.15f,
            bounds.right - 8,
            bounds.bottom - 2
        )

        val bottomShader = LinearGradient(
            bottomBounds.centerX(), bottomBounds.top,
            bottomBounds.centerX(), bottomBounds.bottom,
            intArrayOf(
                GlassColor.fromHex(0x00FFFFFF).toArgb(),
                GlassColor.fromHex(0x08FFFFFF).toArgb(),
                GlassColor.fromHex(0x00FFFFFF).toArgb()
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )

        specularPaint.shader = bottomShader
        canvas.drawRect(bottomBounds, specularPaint)
        specularPaint.shader = null
    }

    /**
     * Draw subtle border
     */
    private fun drawBorder(canvas: Canvas, bounds: RectF, cornerRadius: Float) {
        borderPaint.color = GlassColor.fromHex(0x33FFFFFF).toArgb()
        val borderPath = Path().apply {
            addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.drawPath(borderPath, borderPaint)
    }

    /**
     * Draw tab content for bottom bar
     */
    private fun drawTabContent(
        canvas: Canvas,
        barBounds: RectF,
        pillBounds: RectF,
        tabs: List<GlassTab>,
        selectedIndex: Int,
        pillProgress: Float
    ) {
        val tabCount = tabs.size
        if (tabCount == 0) return

        val tabWidth = barBounds.width() / tabCount

        tabs.forEachIndexed { index, tab ->
            val tabCenterX = barBounds.left + tabWidth * (index + 0.5f)
            val tabCenterY = barBounds.centerY()

            val distanceFromPill = abs(index.toFloat() - (selectedIndex.toFloat() + (pillProgress - selectedIndex.toFloat())))
            val selectionProgress = max(0f, 1f - distanceFromPill)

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

            if (tab.icon != null || tab.id != "create") {
                drawTabIcon(canvas, tab.icon, tabCenterX, tabCenterY - dpToPx(8f), GlassColor(iconColor), selectionProgress > 0.5f)
            }

            if (tab.label.isNotEmpty()) {
                drawTabLabel(canvas, tab.label, tabCenterX, tabCenterY + spToPx(16f), GlassColor(labelColor), selectionProgress > 0.5f)
            }

            if (tab.id == "create") {
                drawCreateButton(canvas, tabCenterX, tabCenterY, selectionProgress)
            }
        }
    }

    /**
     * Draw top tab labels
     */
    private fun drawTopTabLabels(
        canvas: Canvas,
        barBounds: RectF,
        pillBounds: RectF,
        tabs: List<GlassTab>,
        selectedIndex: Int,
        pillProgress: Float
    ) {
        val tabCount = tabs.size
        if (tabCount == 0) return

        val tabWidth = barBounds.width() / tabCount

        tabs.forEachIndexed { index, tab ->
            val tabCenterX = barBounds.left + tabWidth * (index + 0.5f)
            val tabCenterY = barBounds.centerY()

            val distanceFromPill = abs(index.toFloat() - (selectedIndex.toFloat() + (pillProgress - selectedIndex.toFloat())))
            val selectionProgress = max(0f, 1f - distanceFromPill)

            val labelColor = GlassUtils.interpolateColor(
                tab.unselectedColor.toArgb(),
                tab.selectedColor.toArgb(),
                selectionProgress
            )

            drawTabLabel(canvas, tab.label, tabCenterX, tabCenterY, GlassColor(labelColor), selectionProgress > 0.5f)
        }
    }

    /**
     * Calculate pill bounds for bottom bar
     */
    private fun calculatePillBounds(
        barBounds: RectF,
        tabs: List<GlassTab>,
        selectedIndex: Int,
        pillProgress: Float
    ): RectF {
        val tabCount = tabs.size
        if (tabCount == 0) return RectF(0f, 0f, 0f, 0f)

        val tabWidth = barBounds.width() / tabCount
        val index = pillProgress.coerceIn(0f, (tabCount - 1).toFloat())

        val left = barBounds.left + tabWidth * index + dpToPx(PILL_HORIZONTAL_PADDING)
        val right = left + tabWidth - 2 * dpToPx(PILL_HORIZONTAL_PADDING)
        val top = barBounds.top + dpToPx(PILL_VERTICAL_PADDING)
        val bottom = barBounds.bottom - dpToPx(PILL_VERTICAL_PADDING)

        return RectF(left, top, right, bottom)
    }

    /**
     * Calculate pill bounds for top bar
     */
    private fun calculateTopPillBounds(
        barBounds: RectF,
        tabs: List<GlassTab>,
        selectedIndex: Int,
        pillProgress: Float
    ): RectF {
        val tabCount = tabs.size
        if (tabCount == 0) return RectF(0f, 0f, 0f, 0f)

        val tabWidth = barBounds.width() / tabCount
        val index = pillProgress.coerceIn(0f, (tabCount - 1).toFloat())
        val padding = dpToPx(TOP_TAB_PADDING)

        val left = barBounds.left + tabWidth * index + padding
        val right = left + tabWidth - 2 * padding
        val top = barBounds.top + padding
        val bottom = barBounds.bottom - padding

        return RectF(left, top, right, bottom)
    }

    /**
     * Draw create button (center +)
     */
    private fun drawCreateButton(canvas: Canvas, centerX: Float, centerY: Float, progress: Float) {
        val buttonRadius = dpToPx(lerp(24f, 32f, progress))
        val buttonBounds = RectF(
            centerX - buttonRadius,
            centerY - buttonRadius,
            centerX + buttonRadius,
            centerY + buttonRadius
        )

        renderLiquidPill(canvas, buttonBounds, GlassTab(
            id = "create",
            label = "",
            icon = null,
            selectedColor = GlassColor.fromHex(0xFF000000),
            unselectedColor = GlassColor.fromHex(0xFF000000),
            accentColor = GlassColor.fromHex(0xFFFFFFFF)
        ))

        // Plus icon
        val plusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GlassColor.fromHex(0xFF000000).toArgb()
            strokeWidth = dpToPx(3f)
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
        }

        val plusSize = dpToPx(16f)
        canvas.drawLine(centerX - plusSize / 2, centerY, centerX + plusSize / 2, centerY, plusPaint)
        canvas.drawLine(centerX, centerY - plusSize / 2, centerX, centerY + plusSize / 2, plusPaint)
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
            val size = dpToPx(if (isSelected) 28f else 24f)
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
            textSize = spToPx(if (isSelected) 12f else 10f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(label, x, y, textPaint)
    }

    // Helpers
    private fun dpToPx(dp: Float): Float = GlassUtils.dpToPx(context, dp)
    private fun spToPx(sp: Float): Float = GlassUtils.spToPx(context, sp)
    private fun lerp(start: Float, end: Float, progress: Float): Float = GlassUtils.lerp(start, end, progress)

    /**
     * Apply blur
     */
    private fun applyBlur(bitmap: Bitmap, radius: Float): Bitmap {
        if (radius <= 0) return bitmap
        if (blurScript != null && renderScript != null) {
            return blurWithRenderScript(bitmap, radius)
        }
        return boxBlur(bitmap, radius.toInt())
    }

    private fun blurWithRenderScript(bitmap: Bitmap, radius: Float): Bitmap {
        val input = Allocation.createFromBitmap(renderScript!!, bitmap)
        val output = Allocation.createTyped(renderScript!!, input.type)
        blurScript!!.setRadius(radius)
        blurScript!!.setInput(input)
        blurScript!!.forEach(output)
        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, bitmap.config!!)
        output.copyTo(result)
        input.destroy()
        output.destroy()
        return result
    }

    private fun boxBlur(bitmap: Bitmap, radius: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val result = Bitmap.createBitmap(width, height, bitmap.config!!)
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        val blurred = pixels.copyOf()
        val r = radius.coerceIn(1, 25)
        val div = (r * 2 + 1) * (r * 2 + 1)
        for (y in 0 until height) {
            var sum = 0
            for (x in -r until min(width.toFloat(), (r + 1).toFloat()).toInt()) {
                sum += pixels[y * width + max(0f, x.toFloat()).toInt()]
            }
            for (x in 0 until width) {
                val left = x - r - 1
                val right = x + r
                if (left >= 0) sum -= pixels[y * width + left]
                if (right < width) sum += pixels[y * width + right]
                blurred[y * width + x] = sum / (r * 2 + 1)
            }
        }
        pixels.copyInto(blurred)
        for (x in 0 until width) {
            var sum = 0
            for (y in -r until min(height.toFloat(), (r + 1).toFloat()).toInt()) {
                sum += blurred[max(0f, y.toFloat()).toInt() * width + x]
            }
            for (y in 0 until height) {
                val top = y - r - 1
                val bottom = y + r
                if (top >= 0) sum -= blurred[top * width + x]
                if (bottom < height) sum += blurred[bottom * width + x]
                pixels[y * width + x] = sum / div
            }
        }
        result.setPixels(pixels, 0, width, 0, 0, width, height)
        return result
    }

    /**
     * Capture backdrop
     */
    private fun captureBackdrop(bounds: RectF): Bitmap {
        val width = bounds.width().toInt().coerceAtLeast(1)
        val height = bounds.height().toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.translate(-bounds.left, -bounds.top)

        val colors = intArrayOf(
            GlassColor.fromHex(0xFF0A0A0A).toArgb(),
            GlassColor.fromHex(0xFF1A1A1A).toArgb(),
            GlassColor.fromHex(0xFF0A0A0A).toArgb()
        )
        val shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(), colors,
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
        )
        val paint = Paint().apply { this.shader = shader }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        return bitmap
    }

    /**
     * Update liquid spring animation
     */
    fun updateLiquidAnimation(deltaTime: Long) {
        if (lastFrameTime == 0L) {
            lastFrameTime = deltaTime
            return
        }

        val dt = (deltaTime - lastFrameTime) / 1000f // Convert to seconds
        lastFrameTime = deltaTime

        // Spring physics for pill
        val displacement = targetPillPosition - pillPosition
        val springForce = LIQUID_SPRING_STIFFNESS * displacement
        val dampingForce = -LIQUID_SPRING_DAMPING * liquidVelocity
        val acceleration = (springForce + dampingForce) / LIQUID_SPRING_MASS

        liquidVelocity += acceleration * dt
        pillPosition += liquidVelocity * dt

        // Spring physics for shrink
        val shrinkDisplacement = targetShrinkProgress - shrinkProgress
        val shrinkSpringForce = LIQUID_SPRING_STIFFNESS * shrinkDisplacement
        val shrinkDampingForce = -LIQUID_SPRING_DAMPING * (shrinkProgress - targetShrinkProgress) * 10
        val shrinkAcceleration = (shrinkSpringForce + shrinkDampingForce) / LIQUID_SPRING_MASS

        shrinkProgress += shrinkAcceleration * dt * 0.5f // Slower for shrink
    }

    // Setters
    fun setTargetPillPosition(position: Float) {
        targetPillPosition = position.coerceIn(0f, 1f)
    }

    fun setTargetShrinkProgress(progress: Float) {
        targetShrinkProgress = progress.coerceIn(0f, 1f)
    }

    fun getPillPosition() = pillPosition
    fun getShrinkProgress() = shrinkProgress

    fun setBlurRadius(radius: Float) {
        currentBlurRadius = radius.coerceIn(0f, MAX_BLUR_RADIUS)
    }

    fun setTintColor(color: GlassColor, intensity: Float) {
        currentTintColor = color
        currentTintIntensity = intensity.coerceIn(0f, 1f)
    }

    fun setDarkTheme(isDark: Boolean) {
        isDarkTheme = isDark
        currentTintColor = if (isDark) GlassColor.fromHex(0xFFFFFFFF) else GlassColor.fromHex(0xFF000000)
    }

    fun setGlassAlpha(alpha: Float) {
        glassAlpha = alpha.coerceIn(0f, 1f)
    }

    fun cleanup() {
        renderScript?.destroy()
        renderScript = null
        blurScript = null
    }
}
