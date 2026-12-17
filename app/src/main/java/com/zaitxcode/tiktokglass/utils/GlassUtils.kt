package com.zaitxcode.tiktokglass.utils

import android.content.Context
import android.graphics.Color
import android.util.TypedValue

/**
 * Utility functions for glass rendering - replaces Compose Color extensions
 * with Android native equivalents
 */
class GlassUtils {
    
    companion object {
        
        /**
         * Convert ARGB components to packed int color
         */
        @Suppress("UNUSED_PARAMETER")
        fun toArgb(red: Float, green: Float, blue: Float, alpha: Float): Int {
            return Color.argb(
                (alpha * 255).toInt().coerceIn(0, 255),
                (red * 255).toInt().coerceIn(0, 255),
                (green * 255).toInt().coerceIn(0, 255),
                (blue * 255).toInt().coerceIn(0, 255)
            )
        }
        
        /**
         * Convert packed int color to component floats (0-1 range)
         */
        fun fromArgb(color: Int): FloatArray {
            return floatArrayOf(
                Color.red(color) / 255f,
                Color.green(color) / 255f,
                Color.blue(color) / 255f,
                Color.alpha(color) / 255f
            )
        }
        
        /**
         * Create color from ARGB floats
         */
        fun color(red: Float, green: Float, blue: Float, alpha: Float = 1f): Int {
            return toArgb(red, green, blue, alpha)
        }
        
        /**
         * Create color from hex string (0xAARRGGBB or 0xRRGGBB)
         */
        fun colorFromHex(hex: Long): Int {
            return hex.toInt()
        }
        
        /**
         * Interpolate between two ARGB colors
         */
        fun interpolateColor(start: Int, end: Int, progress: Float): Int {
            val startA = Color.alpha(start) / 255f
            val startR = Color.red(start) / 255f
            val startG = Color.green(start) / 255f
            val startB = Color.blue(start) / 255f
            
            val endA = Color.alpha(end) / 255f
            val endR = Color.red(end) / 255f
            val endG = Color.green(end) / 255f
            val endB = Color.blue(end) / 255f
            
            val a = startA + (endA - startA) * progress
            val r = startR + (endR - startR) * progress
            val g = startG + (endG - startG) * progress
            val b = startB + (endB - startB) * progress
            
            return toArgb(r, g, b, a)
        }
        
        /**
         * Copy color with new alpha
         */
        fun copyWithAlpha(color: Int, alpha: Float): Int {
            return Color.argb(
                (alpha * 255).toInt().coerceIn(0, 255),
                Color.red(color),
                Color.green(color),
                Color.blue(color)
            )
        }
        
        /**
         * DP to PX conversion
         */
        fun dpToPx(context: Context, dp: Float): Float {
            return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.resources.displayMetrics
            )
        }
        
        /**
         * SP to PX conversion
         */
        fun spToPx(context: Context, sp: Float): Float {
            return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                sp,
                context.resources.displayMetrics
            )
        }
        
        /**
         * Lerp (linear interpolation) for floats
         */
        fun lerp(start: Float, end: Float, progress: Float): Float {
            return start + (end - start) * progress
        }
        
        /**
         * Clamp value between min and max
         */
        fun clamp(value: Float, min: Float, max: Float): Float {
            return value.coerceIn(min, max)
        }
        
        /**
         * Clamp value between 0 and 1
         */
        fun clamp01(value: Float): Float {
            return value.coerceIn(0f, 1f)
        }
        
        /**
         * Max of two floats (inline for performance)
         */
        @Suppress("UNUSED_PARAMETER")
        fun max(a: Float, b: Float): Float = if (a > b) a else b
        
        /**
         * Min of two floats (inline for performance)
         */
        @Suppress("UNUSED_PARAMETER")
        fun min(a: Float, b: Float): Float = if (a < b) a else b
        
        /**
         * Absolute value (inline for performance)
         */
        @Suppress("UNUSED_PARAMETER")
        fun abs(value: Float): Float = kotlin.math.abs(value)
    }
}

/**
 * Glass Color data class to replace Compose Color
 * Stores color as packed ARGB int with convenience methods
 */
data class GlassColor(val argb: Int) {
    
    val red: Float get() = Color.red(argb) / 255f
    val green: Float get() = Color.green(argb) / 255f
    val blue: Float get() = Color.blue(argb) / 255f
    val alpha: Float get() = Color.alpha(argb) / 255f
    
    fun copy(alpha: Float = this.alpha): GlassColor {
        return GlassColor(GlassUtils.copyWithAlpha(argb, alpha))
    }
    
    fun toArgb(): Int = argb
    
    companion object {
        fun fromArgb(red: Float, green: Float, blue: Float, alpha: Float = 1f): GlassColor {
            return GlassColor(GlassUtils.color(red, green, blue, alpha))
        }
        
        fun fromHex(hex: Long): GlassColor {
            return GlassColor(GlassUtils.colorFromHex(hex))
        }
    }
}

/**
 * Glass Tab data class using native Android types
 */
data class GlassTab(
    val id: String,
    val label: String,
    val icon: android.graphics.drawable.Drawable?,
    val selectedColor: GlassColor,
    val unselectedColor: GlassColor,
    val accentColor: GlassColor
)