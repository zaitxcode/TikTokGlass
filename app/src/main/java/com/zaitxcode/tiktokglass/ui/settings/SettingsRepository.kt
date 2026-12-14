package com.zaitxcode.tiktokglass.ui.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesDataStore
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

object SettingsRepository {

    // Keys for DataStore
    private val KEY_BLUR_RADIUS = floatPreferencesKey("blur_radius")
    private val KEY_TINT_COLOR = intPreferencesKey("tint_color")
    private val KEY_TINT_INTENSITY = floatPreferencesKey("tint_intensity")
    private val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
    private val KEY_GLASS_ALPHA = floatPreferencesKey("glass_alpha")
    private val KEY_PILL_STYLE = intPreferencesKey("pill_style") // 0=auto, 1=always pill, 2=always bar
    private val KEY_SHRINK_ON_SCROLL = booleanPreferencesKey("shrink_on_scroll")
    private val KEY_DRAG_TO_SWITCH = booleanPreferencesKey("drag_to_switch")
    private val KEY_HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
    private val KEY_CORNER_RADIUS = floatPreferencesKey("corner_radius")
    private val KEY_SPECULAR_INTENSITY = floatPreferencesKey("specular_intensity")
    private val KEY_SHADOW_ELEVATION = floatPreferencesKey("shadow_elevation")
    private val KEY_ANIMATION_SPEED = floatPreferencesKey("animation_speed")
    private val KEY_THEME_MODE = intPreferencesKey("theme_mode") // 0=system, 1=light, 2=dark, 3=amoled
    private val KEY_ACCENT_COLOR = intPreferencesKey("accent_color")
    private val KEY_CUSTOM_TINT_ENABLED = booleanPreferencesKey("custom_tint_enabled")
    private val KEY_WALLPAPER_COLORS = booleanPreferencesKey("wallpaper_colors")
    
    // TikTok/Douyin specific
    private val KEY_TIKTOK_TAB_STYLE = intPreferencesKey("tiktok_tab_style")
    private val KEY_DOUYIN_TAB_STYLE = intPreferencesKey("douyin_tab_style")
    private val KEY_HIDE_NATIVE_BAR = booleanPreferencesKey("hide_native_bar")
    private val KEY_VIDEO_CONTAINER_GLASS = booleanPreferencesKey("video_container_glass")
    private val KEY_TOOLBAR_GLASS = booleanPreferencesKey("toolbar_glass")
    private val KEY_INTERACTION_BAR_GLASS = booleanPreferencesKey("interaction_bar_glass")

    // Default values
    private const val DEFAULT_BLUR_RADIUS = 20f
    private const val DEFAULT_TINT_COLOR = 0xFFFFFFFF
    private const val DEFAULT_TINT_INTENSITY = 0.12f
    private const val DEFAULT_GLASS_ALPHA = 0.85f
    private const val DEFAULT_CORNER_RADIUS = 28f
    private const val DEFAULT_SPECULAR_INTENSITY = 0.3f
    private const val DEFAULT_SHADOW_ELEVATION = 8f
    private const val DEFAULT_ANIMATION_SPEED = 1.0f
    private const val DEFAULT_ACCENT_COLOR = 0xFF007AFF

    private var dataStore: androidx.datastore.preferences.core.DataStore<Preferences>? = null
    private var context: Context? = null

    fun initialize(dataStore: androidx.datastore.preferences.core.DataStore<Preferences>, context: Context) {
        this.dataStore = dataStore
        this.context = context
    }

    // Getters as Flows for reactive UI
    val blurRadius: Flow<Float> = dataStore?.data?.map { it[KEY_BLUR_RADIUS] ?: DEFAULT_BLUR_RADIUS } ?: emptyFlow()
    val tintColor: Flow<Int> = dataStore?.data?.map { it[KEY_TINT_COLOR] ?: DEFAULT_TINT_COLOR } ?: emptyFlow()
    val tintIntensity: Flow<Float> = dataStore?.data?.map { it[KEY_TINT_INTENSITY] ?: DEFAULT_TINT_INTENSITY } ?: emptyFlow()
    val darkTheme: Flow<Boolean> = dataStore?.data?.map { it[KEY_DARK_THEME] ?: false } ?: emptyFlow()
    val glassAlpha: Flow<Float> = dataStore?.data?.map { it[KEY_GLASS_ALPHA] ?: DEFAULT_GLASS_ALPHA } ?: emptyFlow()
    val pillStyle: Flow<Int> = dataStore?.data?.map { it[KEY_PILL_STYLE] ?: 0 } ?: emptyFlow()
    val shrinkOnScroll: Flow<Boolean> = dataStore?.data?.map { it[KEY_SHRINK_ON_SCROLL] ?: true } ?: emptyFlow()
    val dragToSwitch: Flow<Boolean> = dataStore?.data?.map { it[KEY_DRAG_TO_SWITCH] ?: true } ?: emptyFlow()
    val hapticFeedback: Flow<Boolean> = dataStore?.data?.map { it[KEY_HAPTIC_FEEDBACK] ?: true } ?: emptyFlow()
    val cornerRadius: Flow<Float> = dataStore?.data?.map { it[KEY_CORNER_RADIUS] ?: DEFAULT_CORNER_RADIUS } ?: emptyFlow()
    val specularIntensity: Flow<Float> = dataStore?.data?.map { it[KEY_SPECULAR_INTENSITY] ?: DEFAULT_SPECULAR_INTENSITY } ?: emptyFlow()
    val shadowElevation: Flow<Float> = dataStore?.data?.map { it[KEY_SHADOW_ELEVATION] ?: DEFAULT_SHADOW_ELEVATION } ?: emptyFlow()
    val animationSpeed: Flow<Float> = dataStore?.data?.map { it[KEY_ANIMATION_SPEED] ?: DEFAULT_ANIMATION_SPEED } ?: emptyFlow()
    val themeMode: Flow<Int> = dataStore?.data?.map { it[KEY_THEME_MODE] ?: 0 } ?: emptyFlow()
    val accentColor: Flow<Int> = dataStore?.data?.map { it[KEY_ACCENT_COLOR] ?: DEFAULT_ACCENT_COLOR } ?: emptyFlow()
    val customTintEnabled: Flow<Boolean> = dataStore?.data?.map { it[KEY_CUSTOM_TINT_ENABLED] ?: false } ?: emptyFlow()
    val wallpaperColors: Flow<Boolean> = dataStore?.data?.map { it[KEY_WALLPAPER_COLORS] ?: false } ?: emptyFlow()
    
    // TikTok/Douyin specific
    val tiktokTabStyle: Flow<Int> = dataStore?.data?.map { it[KEY_TIKTOK_TAB_STYLE] ?: 0 } ?: emptyFlow()
    val douyinTabStyle: Flow<Int> = dataStore?.data?.map { it[KEY_DOUYIN_TAB_STYLE] ?: 0 } ?: emptyFlow()
    val hideNativeBar: Flow<Boolean> = dataStore?.data?.map { it[KEY_HIDE_NATIVE_BAR] ?: true } ?: emptyFlow()
    val videoContainerGlass: Flow<Boolean> = dataStore?.data?.map { it[KEY_VIDEO_CONTAINER_GLASS] ?: true } ?: emptyFlow()
    val toolbarGlass: Flow<Boolean> = dataStore?.data?.map { it[KEY_TOOLBAR_GLASS] ?: true } ?: emptyFlow()
    val interactionBarGlass: Flow<Boolean> = dataStore?.data?.map { it[KEY_INTERACTION_BAR_GLASS] ?: true } ?: emptyFlow()

    // Suspend functions for one-shot reads
    suspend fun getBlurRadius(): Float = dataStore?.data?.first()?.get(KEY_BLUR_RADIUS) ?: DEFAULT_BLUR_RADIUS
    suspend fun getTintColor(): Int = dataStore?.data?.first()?.get(KEY_TINT_COLOR) ?: DEFAULT_TINT_COLOR
    suspend fun getTintIntensity(): Float = dataStore?.data?.first()?.get(KEY_TINT_INTENSITY) ?: DEFAULT_TINT_INTENSITY
    suspend fun isDarkTheme(): Boolean = dataStore?.data?.first()?.get(KEY_DARK_THEME) ?: false
    suspend fun getGlassAlpha(): Float = dataStore?.data?.first()?.get(KEY_GLASS_ALPHA) ?: DEFAULT_GLASS_ALPHA
    suspend fun getPillStyle(): Int = dataStore?.data?.first()?.get(KEY_PILL_STYLE) ?: 0
    suspend fun isShrinkOnScroll(): Boolean = dataStore?.data?.first()?.get(KEY_SHRINK_ON_SCROLL) ?: true
    suspend fun isDragToSwitch(): Boolean = dataStore?.data?.first()?.get(KEY_DRAG_TO_SWITCH) ?: true
    suspend fun isHapticFeedback(): Boolean = dataStore?.data?.first()?.get(KEY_HAPTIC_FEEDBACK) ?: true
    suspend fun getCornerRadius(): Float = dataStore?.data?.first()?.get(KEY_CORNER_RADIUS) ?: DEFAULT_CORNER_RADIUS
    suspend fun getSpecularIntensity(): Float = dataStore?.data?.first()?.get(KEY_SPECULAR_INTENSITY) ?: DEFAULT_SPECULAR_INTENSITY
    suspend fun getShadowElevation(): Float = dataStore?.data?.first()?.get(KEY_SHADOW_ELEVATION) ?: DEFAULT_SHADOW_ELEVATION
    suspend fun getAnimationSpeed(): Float = dataStore?.data?.first()?.get(KEY_ANIMATION_SPEED) ?: DEFAULT_ANIMATION_SPEED
    suspend fun getThemeMode(): Int = dataStore?.data?.first()?.get(KEY_THEME_MODE) ?: 0
    suspend fun getAccentColor(): Int = dataStore?.data?.first()?.get(KEY_ACCENT_COLOR) ?: DEFAULT_ACCENT_COLOR
    suspend fun isCustomTintEnabled(): Boolean = dataStore?.data?.first()?.get(KEY_CUSTOM_TINT_ENABLED) ?: false
    suspend fun isWallpaperColors(): Boolean = dataStore?.data?.first()?.get(KEY_WALLPAPER_COLORS) ?: false
    
    suspend fun getTikTokTabStyle(): Int = dataStore?.data?.first()?.get(KEY_TIKTOK_TAB_STYLE) ?: 0
    suspend fun getDouyinTabStyle(): Int = dataStore?.data?.first()?.get(KEY_DOUYIN_TAB_STYLE) ?: 0
    suspend fun isHideNativeBar(): Boolean = dataStore?.data?.first()?.get(KEY_HIDE_NATIVE_BAR) ?: true
    suspend fun isVideoContainerGlass(): Boolean = dataStore?.data?.first()?.get(KEY_VIDEO_CONTAINER_GLASS) ?: true
    suspend fun isToolbarGlass(): Boolean = dataStore?.data?.first()?.get(KEY_TOOLBAR_GLASS) ?: true
    suspend fun isInteractionBarGlass(): Boolean = dataStore?.data?.first()?.get(KEY_INTERACTION_BAR_GLASS) ?: true

    // Setters
    suspend fun setBlurRadius(value: Float) {
        dataStore?.edit { it[KEY_BLUR_RADIUS] = value.coerceIn(0f, 50f) }
    }
    
    suspend fun setTintColor(value: Int) {
        dataStore?.edit { it[KEY_TINT_COLOR] = value }
    }
    
    suspend fun setTintIntensity(value: Float) {
        dataStore?.edit { it[KEY_TINT_INTENSITY] = value.coerceIn(0f, 1f) }
    }
    
    suspend fun setDarkTheme(value: Boolean) {
        dataStore?.edit { it[KEY_DARK_THEME] = value }
    }
    
    suspend fun setGlassAlpha(value: Float) {
        dataStore?.edit { it[KEY_GLASS_ALPHA] = value.coerceIn(0f, 1f) }
    }
    
    suspend fun setPillStyle(value: Int) {
        dataStore?.edit { it[KEY_PILL_STYLE] = value.coerceIn(0, 2) }
    }
    
    suspend fun setShrinkOnScroll(value: Boolean) {
        dataStore?.edit { it[KEY_SHRINK_ON_SCROLL] = value }
    }
    
    suspend fun setDragToSwitch(value: Boolean) {
        dataStore?.edit { it[KEY_DRAG_TO_SWITCH] = value }
    }
    
    suspend fun setHapticFeedback(value: Boolean) {
        dataStore?.edit { it[KEY_HAPTIC_FEEDBACK] = value }
    }
    
    suspend fun setCornerRadius(value: Float) {
        dataStore?.edit { it[KEY_CORNER_RADIUS] = value.coerceIn(0f, 100f) }
    }
    
    suspend fun setSpecularIntensity(value: Float) {
        dataStore?.edit { it[KEY_SPECULAR_INTENSITY] = value.coerceIn(0f, 1f) }
    }
    
    suspend fun setShadowElevation(value: Float) {
        dataStore?.edit { it[KEY_SHADOW_ELEVATION] = value.coerceIn(0f, 30f) }
    }
    
    suspend fun setAnimationSpeed(value: Float) {
        dataStore?.edit { it[KEY_ANIMATION_SPEED] = value.coerceIn(0.1f, 3f) }
    }
    
    suspend fun setThemeMode(value: Int) {
        dataStore?.edit { it[KEY_THEME_MODE] = value.coerceIn(0, 3) }
    }
    
    suspend fun setAccentColor(value: Int) {
        dataStore?.edit { it[KEY_ACCENT_COLOR] = value }
    }
    
    suspend fun setCustomTintEnabled(value: Boolean) {
        dataStore?.edit { it[KEY_CUSTOM_TINT_ENABLED] = value }
    }
    
    suspend fun setWallpaperColors(value: Boolean) {
        dataStore?.edit { it[KEY_WALLPAPER_COLORS] = value }
    }
    
    // TikTok/Douyin specific
    suspend fun setTikTokTabStyle(value: Int) {
        dataStore?.edit { it[KEY_TIKTOK_TAB_STYLE] = value.coerceIn(0, 2) }
    }
    
    suspend fun setDouyinTabStyle(value: Int) {
        dataStore?.edit { it[KEY_DOUYIN_TAB_STYLE] = value.coerceIn(0, 2) }
    }
    
    suspend fun setHideNativeBar(value: Boolean) {
        dataStore?.edit { it[KEY_HIDE_NATIVE_BAR] = value }
    }
    
    suspend fun setVideoContainerGlass(value: Boolean) {
        dataStore?.edit { it[KEY_VIDEO_CONTAINER_GLASS] = value }
    }
    
    suspend fun setToolbarGlass(value: Boolean) {
        dataStore?.edit { it[KEY_TOOLBAR_GLASS] = value }
    }
    
    suspend fun setInteractionBarGlass(value: Boolean) {
        dataStore?.edit { it[KEY_INTERACTION_BAR_GLASS] = value }
    }
    
    // Reset to defaults
    suspend fun resetToDefaults() {
        dataStore?.edit { preferences ->
            preferences[KEY_BLUR_RADIUS] = DEFAULT_BLUR_RADIUS
            preferences[KEY_TINT_COLOR] = DEFAULT_TINT_COLOR
            preferences[KEY_TINT_INTENSITY] = DEFAULT_TINT_INTENSITY
            preferences[KEY_DARK_THEME] = false
            preferences[KEY_GLASS_ALPHA] = DEFAULT_GLASS_ALPHA
            preferences[KEY_PILL_STYLE] = 0
            preferences[KEY_SHRINK_ON_SCROLL] = true
            preferences[KEY_DRAG_TO_SWITCH] = true
            preferences[KEY_HAPTIC_FEEDBACK] = true
            preferences[KEY_CORNER_RADIUS] = DEFAULT_CORNER_RADIUS
            preferences[KEY_SPECULAR_INTENSITY] = DEFAULT_SPECULAR_INTENSITY
            preferences[KEY_SHADOW_ELEVATION] = DEFAULT_SHADOW_ELEVATION
            preferences[KEY_ANIMATION_SPEED] = DEFAULT_ANIMATION_SPEED
            preferences[KEY_THEME_MODE] = 0
            preferences[KEY_ACCENT_COLOR] = DEFAULT_ACCENT_COLOR
            preferences[KEY_CUSTOM_TINT_ENABLED] = false
            preferences[KEY_WALLPAPER_COLORS] = false
            preferences[KEY_TIKTOK_TAB_STYLE] = 0
            preferences[KEY_DOUYIN_TAB_STYLE] = 0
            preferences[KEY_HIDE_NATIVE_BAR] = true
            preferences[KEY_VIDEO_CONTAINER_GLASS] = true
            preferences[KEY_TOOLBAR_GLASS] = true
            preferences[KEY_INTERACTION_BAR_GLASS] = true
        }
    }
}