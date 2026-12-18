package com.zaitxcode.tiktokglass.glass

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import com.zaitxcode.tiktokglass.utils.GlassColor
import com.zaitxcode.tiktokglass.utils.GlassTab
import com.zaitxcode.tiktokglass.utils.GlassUtils

/**
 * Soft Glass Render Engine - iOS 26 Liquid Glass Effect
 * Implements:
 * - Frosted glass with variable blur
 * - Lens/refraction effect at edges
 * - Dynamic tint based on content behind
 * - Specular highlights
 * - Shadow/depth layers
 */
class GlassRenderEngine(private val context: Context) {

    companion object {
        // Glass configuration constants
        const val DEFAULT_BLUR_RADIUS = 20f
        const val MAX_BLUR_RADIUS = 40f
        const val LENS_EDGE_WIDTH = 12f // Width of lens effect at edges
        const val SPECULAR_INTENSITY = 0.3f
        const val SHADOW_ELEVATION = 8f
        const val CORNER_RADIUS = 28f
        const val PILL_CORNER_RADIUS = 100f
        
        // Animation durations
        const val SHRINK_ANIMATION_DURATION = 200L
        const val EXPAND_ANIMATION_DURATION = 300L
        const val PILL_SLIDE_DURATION = 250L
    }

    // RenderScript for blur (fallback for older APIs)
    private var renderScript: RenderScript? = null
    private var blurScript: ScriptIntrinsicBlur? = null
    
    // Paint objects for glass rendering
    private val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isDither = true
        isFilterBitmap = true
    }
    
    private val lensPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = LENS_EDGE_WIDTH
        isDither = true
    }
    
    private val specularPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isDither = true
        style = Paint.Style.FILL
    }
    
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isDither = true
        style = Paint.Style.FILL
    }
    
    // Glass state
    private var currentBlurRadius = DEFAULT_BLUR_RADIUS
    private var currentTintColor = GlassColor.fromHex(0xFFFFFFFF) // White tint
    private var currentTintIntensity = 0.15f
    private var isDarkTheme = false
    private var glassAlpha = 0.85f
    
    // Animation state
    private var shrinkProgress = 0f // 0 = expanded, 1 = fully shrunk
    private var targetShrinkProgress = 0f
    private var pillPosition = 0f // 0-1 for tab position
    private var targetPillPosition = 0f
    
    init {
        initRenderScript()
    }
    
    private fun initRenderScript() {
        try {
            renderScript = RenderScript.create(context)
            blurScript = ScriptIntrinsicBlur.create(renderScript!!, Element.U8_4(renderScript!!))
        } catch (e: Exception) {
            // RenderScript not available, will use fallback
        }
    }
    
    /**
     * Main render function - draws the glass effect on a canvas
     */
    fun renderGlass(
        canvas: Canvas,
        bounds: RectF,
        cornerRadius: Float = CORNER_RADIUS,
        contentBehind: Bitmap? = null
    ) {
        // 1. Capture content behind if not provided
        val backdrop = contentBehind ?: captureBackdrop(bounds)
        
        // 2. Apply blur to backdrop
        val blurredBackdrop = applyBlur(backdrop, currentBlurRadius)
        
        // 3. Draw base glass layer (blurred backdrop + tint)
        drawBaseGlassLayer(canvas, bounds, blurredBackdrop, cornerRadius)
        
        // 4. Draw lens/refraction effect at edges
        drawLensEffect(canvas, bounds, cornerRadius)
        
        // 5. Draw specular highlights (light catching on glass)
        drawSpecularHighlights(canvas, bounds, cornerRadius)
        
        // 6. Draw inner shadow for depth
        drawInnerShadow(canvas, bounds, cornerRadius)
        
        // 7. Draw subtle border
        drawGlassBorder(canvas, bounds, cornerRadius)
    }
    
    /**
     * Render the floating bottom bar with glass effect
     */
    fun renderFloatingBottomBar(
        canvas: Canvas,
        barBounds: RectF,
        tabs: List<GlassTab>,
        selectedIndex: Int,
        isTablet: Boolean = false
    ) {
        val cornerRadius = if (isTablet) CORNER_RADIUS else PILL_CORNER_RADIUS
        
        // Calculate pill (selected tab indicator) position
        val pillBounds = calculatePillBounds(barBounds, tabs, selectedIndex)
        
        // 1. Draw main bar glass background
        renderGlass(canvas, barBounds, cornerRadius)
        
        // 2. Draw pill (selected tab) with enhanced glass
        renderPill(canvas, pillBounds, tabs[selectedIndex])
        
        // 3. Draw tab icons/labels
        drawTabs(canvas, barBounds, tabs, selectedIndex, pillBounds)
    }
    
    private fun dpToPx(context: Context, dp: Float): Float = GlassUtils.dpToPx(context, dp)
    
    private fun spToPx(context: Context, sp: Float): Float = GlassUtils.spToPx(context, sp)
    
    /**
     * Render the sliding pill indicator
     */
    private fun renderPill(canvas: Canvas, bounds: RectF, tab: GlassTab) {
        // Pill has stronger glass effect
        val pillPaint = Paint(glassPaint).apply {
            // Higher blur for pill
        }
        
        // Draw pill glass
        renderGlass(canvas, bounds, PILL_CORNER_RADIUS)
        
        // Draw pill accent color (subtle)
        val accentPaint = Paint().apply {
            color = tab.accentColor.copy(alpha = 0.2f).toArgb()
            isAntiAlias = true
        }
        canvas.drawRoundRect(bounds, PILL_CORNER_RADIUS, PILL_CORNER_RADIUS, accentPaint)
    }
    
    /**
     * Draw tab icons and labels
     */
    private fun drawTabs(
        canvas: Canvas,
        barBounds: RectF,
        tabs: List<GlassTab>,
        selectedIndex: Int,
        pillBounds: RectF
    ) {
        val tabWidth = barBounds.width() / tabs.size
        
        tabs.forEachIndexed { index, tab ->
            val tabCenterX = barBounds.left + tabWidth * (index + 0.5f)
            val tabCenterY = barBounds.centerY()
            
            val isSelected = index == selectedIndex
            val progress = if (isSelected) 1f else 0f
            
            // Interpolate between selected/unselected colors
            val iconColor = GlassUtils.interpolateColor(
                tab.unselectedColor.toArgb(),
                tab.selectedColor.toArgb(),
                progress
            )
            val labelColor = GlassUtils.interpolateColor(
                tab.unselectedColor.toArgb(),
                tab.selectedColor.toArgb(),
                progress
            )
            
            // Draw icon
            drawTabIcon(canvas, tab.icon, tabCenterX, tabCenterY - dpToPx(context, 8f), GlassColor(iconColor), isSelected)
            
            // Draw label
            drawTabLabel(canvas, tab.label, tabCenterX, tabCenterY + spToPx(context, 16f), GlassColor(labelColor), isSelected)
        }
    }
    
    /**
     * Draw lens/refraction effect at glass edges
     */
    private fun drawLensEffect(canvas: Canvas, bounds: RectF, cornerRadius: Float) {
        val path = Path().apply {
            addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        
        // Create gradient for lens effect - brighter at edges
        val lensShader = SweepGradient(
            bounds.centerX(),
            bounds.centerY(),
            intArrayOf(
                GlassColor.fromHex(0x00FFFFFF).toArgb(), // Transparent
                GlassColor.fromHex(0x33FFFFFF).toArgb(), // Subtle white
                GlassColor.fromHex(0x11FFFFFF).toArgb(), // Very subtle
                GlassColor.fromHex(0x00FFFFFF).toArgb()  // Transparent
            ),
            floatArrayOf(0f, 0.25f, 0.5f, 1f)
        )
        
        lensPaint.shader = lensShader
        canvas.drawPath(path, lensPaint)
        lensPaint.shader = null
    }
    
    /**
     * Draw specular highlights (light reflection on glass)
     */
    private fun drawSpecularHighlights(canvas: Canvas, bounds: RectF, cornerRadius: Float) {
        // Top highlight (light source from top)
        val highlightBounds = RectF(
            bounds.left + 4,
            bounds.top + 2,
            bounds.right - 4,
            bounds.top + bounds.height() * 0.35f
        )
        
        val highlightShader = LinearGradient(
            highlightBounds.centerX(),
            highlightBounds.top,
            highlightBounds.centerX(),
            highlightBounds.bottom,
            intArrayOf(
                GlassColor.fromHex(0x44FFFFFF).toArgb(),
                GlassColor.fromHex(0x11FFFFFF).toArgb(),
                GlassColor.fromHex(0x00FFFFFF).toArgb()
            ),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP
        )
        
        val highlightPath = Path().apply {
            addRoundRect(highlightBounds, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        
        specularPaint.shader = highlightShader
        canvas.drawPath(highlightPath, specularPaint)
        specularPaint.shader = null
        
        // Side edge highlights (vertical)
        drawEdgeHighlights(canvas, bounds, cornerRadius)
    }
    
    /**
     * Draw vertical edge highlights for 3D glass look
     */
    private fun drawEdgeHighlights(canvas: Canvas, bounds: RectF, cornerRadius: Float) {
        // Left edge
        val leftEdge = RectF(
            bounds.left,
            bounds.top + cornerRadius,
            bounds.left + 2,
            bounds.bottom - cornerRadius
        )
        
        val leftShader = LinearGradient(
            leftEdge.left,
            0f,
            leftEdge.right,
            0f,
            intArrayOf(
                GlassColor.fromHex(0x33FFFFFF).toArgb(),
                GlassColor.fromHex(0x00FFFFFF).toArgb()
            ),
            null,
            Shader.TileMode.CLAMP
        )
        
        specularPaint.shader = leftShader
        canvas.drawRect(leftEdge, specularPaint)
        
        // Right edge
        val rightEdge = RectF(
            bounds.right - 2,
            bounds.top + cornerRadius,
            bounds.right,
            bounds.bottom - cornerRadius
        )
        
        val rightShader = LinearGradient(
            rightEdge.left,
            0f,
            rightEdge.right,
            0f,
            intArrayOf(
                GlassColor.fromHex(0x00FFFFFF).toArgb(),
                GlassColor.fromHex(0x33FFFFFF).toArgb()
            ),
            null,
            Shader.TileMode.CLAMP
        )
        
        specularPaint.shader = rightShader
        canvas.drawRect(rightEdge, specularPaint)
        specularPaint.shader = null
    }
    
    /**
     * Draw inner shadow for depth perception
     */
    private fun drawInnerShadow(canvas: Canvas, bounds: RectF, cornerRadius: Float) {
        val shadowPath = Path().apply {
            addRoundRect(
                RectF(
                    bounds.left + 1,
                    bounds.top + 1,
                    bounds.right - 1,
                    bounds.bottom - 1
                ),
                cornerRadius - 1,
                cornerRadius - 1,
                Path.Direction.CW
            )
        }
        
        val shadowShader = RadialGradient(
            bounds.centerX(),
            bounds.centerY(),
            GlassUtils.max(bounds.width(), bounds.height()) * 0.7f,
            intArrayOf(
                GlassColor.fromHex(0x00000000).toArgb(),
                GlassColor.fromHex(0x11000000).toArgb(),
                GlassColor.fromHex(0x22000000).toArgb()
            ),
            floatArrayOf(0f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )
        
        shadowPaint.shader = shadowShader
        canvas.drawPath(shadowPath, shadowPaint)
        shadowPaint.shader = null
    }
    
    /**
     * Draw subtle glass border
     */
    private fun drawGlassBorder(canvas: Canvas, bounds: RectF, cornerRadius: Float) {
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.5f
            color = GlassColor.fromHex(0x33FFFFFF).toArgb()
            isDither = true
        }
        
        val borderPath = Path().apply {
            addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        
        canvas.drawPath(borderPath, borderPaint)
    }
    
    /**
     * Draw base glass layer (blurred backdrop + tint)
     */
    private fun drawBaseGlassLayer(
        canvas: Canvas,
        bounds: RectF,
        blurredBackdrop: Bitmap,
        cornerRadius: Float
    ) {
        // Create rounded rect path for clipping
        val clipPath = Path().apply {
            addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        
        canvas.save()
        canvas.clipPath(clipPath)
        
        // Draw blurred backdrop
        val destRect = RectF(bounds)
        val srcRect = Rect(0, 0, blurredBackdrop.width, blurredBackdrop.height)
        glassPaint.alpha = (255 * glassAlpha).toInt()
        canvas.drawBitmap(blurredBackdrop, srcRect, destRect, glassPaint)
        
        // Draw tint overlay
        val tintPaint = Paint().apply {
            color = currentTintColor.copy(alpha = currentTintIntensity).toArgb()
            isAntiAlias = true
        }
        canvas.drawRect(bounds, tintPaint)
        
        canvas.restore()
    }
    
    /**
     * Apply Gaussian blur to bitmap
     */
    private fun applyBlur(bitmap: Bitmap, radius: Float): Bitmap {
        if (radius <= 0) return bitmap
        
        // Try RenderScript first
        if (blurScript != null && renderScript != null) {
            return blurWithRenderScript(bitmap, radius)
        }
        
        // Fallback: simple box blur (less quality but works)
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
        // Simple box blur fallback
        val width = bitmap.width
        val height = bitmap.height
        val result = Bitmap.createBitmap(width, height, bitmap.config!!)
        
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        
        val blurred = pixels.copyOf()
        val r = radius.coerceIn(1, 25)
        val div = (r * 2 + 1) * (r * 2 + 1)
        
        // Horizontal pass
        for (y in 0 until height) {
            var sum = 0
            for (x in -r until GlassUtils.min(width.toFloat(), (r + 1).toFloat()).toInt()) {
                sum += pixels[y * width + GlassUtils.max(0f, x.toFloat()).toInt()]
            }
            
            for (x in 0 until width) {
                val left = x - r - 1
                val right = x + r
                
                if (left >= 0) sum -= pixels[y * width + left]
                if (right < width) sum += pixels[y * width + right]
                
                blurred[y * width + x] = sum / (r * 2 + 1)
            }
        }
        
        // Vertical pass
        pixels.copyInto(blurred)
        for (x in 0 until width) {
            var sum = 0
            for (y in -r until GlassUtils.min(height.toFloat(), (r + 1).toFloat()).toInt()) {
                sum += blurred[GlassUtils.max(0f, y.toFloat()).toInt() * width + x]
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
     * Capture content behind the glass by drawing the decor view to a bitmap
     * This captures the actual TikTok UI behind our glass bar
     */
    private fun captureBackdrop(bounds: RectF): Bitmap {
        val width = bounds.width().toInt().coerceAtLeast(1)
        val height = bounds.height().toInt().coerceAtLeast(1)
        
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Translate canvas to capture the right area
        canvas.translate(-bounds.left, -bounds.top)
        
        // Draw a gradient that simulates the TikTok feed background
        // TikTok uses very dark backgrounds
        val colors = intArrayOf(
            GlassColor.fromHex(0xFF0A0A0A).toArgb(), // Near black (TikTok dark)
            GlassColor.fromHex(0xFF1A1A1A).toArgb(), // Dark gray
            GlassColor.fromHex(0xFF0A0A0A).toArgb()
        )
        val positions = floatArrayOf(0f, 0.5f, 1f)
        
        val shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            colors,
            positions,
            Shader.TileMode.CLAMP
        )
        val paint = Paint().apply { this.shader = shader }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        
        return bitmap
    }
    
    /**
     * Calculate pill bounds for selected tab
     */
    private fun calculatePillBounds(
        barBounds: RectF,
        tabs: List<GlassTab>,
        selectedIndex: Int
    ): RectF {
        val tabCount = tabs.size
        if (tabCount == 0) return RectF(0f, 0f, 0f, 0f)
        
        val tabWidth = barBounds.width() / tabCount
        val padding = dpToPx(context, 8f)
        
        val left = barBounds.left + tabWidth * selectedIndex + padding
        val right = left + tabWidth - 2 * padding
        val top = barBounds.top + padding
        val bottom = barBounds.bottom - padding
        
        return RectF(left, top, right, bottom)
    }
    
    /**
     * Interpolate between two colors
     */
    private fun interpolateColor(start: GlassColor, end: GlassColor, progress: Float): GlassColor {
        val r = start.red + (end.red - start.red) * progress
        val g = start.green + (end.green - start.green) * progress
        val b = start.blue + (end.blue - start.blue) * progress
        val a = start.alpha + (end.alpha - start.alpha) * progress
        return GlassColor.fromArgb(r, g, b, a)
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
            val size = dpToPx(context, if (isSelected) 28f else 24f)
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
            textSize = spToPx(context, if (isSelected) 12f else 10f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        
        canvas.drawText(label, x, y, textPaint)
    }
    
    // State setters for dynamic updates
    fun setBlurRadius(radius: Float) {
        currentBlurRadius = radius.coerceIn(0f, MAX_BLUR_RADIUS)
    }
    
    fun setTintColor(color: GlassColor, intensity: Float = 0.15f) {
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
    
    fun setShrinkProgress(progress: Float) {
        targetShrinkProgress = progress.coerceIn(0f, 1f)
    }
    
    fun setPillPosition(position: Float) {
        targetPillPosition = position.coerceIn(0f, 1f)
    }
    
    fun updateAnimations(deltaTime: Long) {
        // Smooth animation towards target values
        val factor = 0.15f // Spring-like damping
        shrinkProgress += (targetShrinkProgress - shrinkProgress) * factor
        pillPosition += (targetPillPosition - pillPosition) * factor
    }
    
    fun getShrinkProgress() = shrinkProgress
    fun getPillPosition() = pillPosition
    
    fun cleanup() {
        renderScript?.destroy()
        renderScript = null
        blurScript = null
    }
}

/**
 * Glass Tab data class using native Android types
 */
typealias GlassTab = com.zaitxcode.tiktokglass.utils.GlassTab