package com.zaitxcode.tiktokglass.ui.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaitxcode.tiktokglass.ui.miuix.*
import com.zaitxcode.tiktokglass.ui.theme.TikTokGlassTheme
import com.zaitxcode.tiktokglass.utils.AppRestartHelper
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {
    
    private val viewModel: SettingsViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TikTokGlassTheme(themeMode = viewModel.themeMode) {
                androidx.compose.material3.Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SettingsScreen(viewModel = viewModel, onBack = { finish() })
                }
            }
        }
    }
    
    private fun enableEdgeToEdge() {
        window.setStatusBarColor(android.graphics.Color.TRANSPARENT)
        window.setNavigationBarColor(android.graphics.Color.TRANSPARENT)
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }
}

class SettingsViewModel : ViewModel() {
    var blurRadius by mutableStateOf(20f)
    var tintColor by mutableStateOf(0xFFFFFFFF.toInt())
    var tintIntensity by mutableStateOf(0.12f)
    var darkTheme by mutableStateOf(false)
    var glassAlpha by mutableStateOf(0.85f)
    var pillStyle by mutableStateOf(0)
    var shrinkOnScroll by mutableStateOf(true)
    var dragToSwitch by mutableStateOf(true)
    var hapticFeedback by mutableStateOf(true)
    var cornerRadius by mutableStateOf(28f)
    var specularIntensity by mutableStateOf(0.3f)
    var shadowElevation by mutableStateOf(8f)
    var animationSpeed by mutableStateOf(1.0f)
    var themeMode by mutableStateOf(0)
    var accentColor by mutableStateOf(0xFF007AFF.toInt())
    var customTintEnabled by mutableStateOf(false)
    var wallpaperColors by mutableStateOf(false)
    
    var tiktokTabStyle by mutableStateOf(0)
    var douyinTabStyle by mutableStateOf(0)
    var hideNativeBar by mutableStateOf(true)
    var videoContainerGlass by mutableStateOf(true)
    var toolbarGlass by mutableStateOf(true)
    var interactionBarGlass by mutableStateOf(true)
    
    init {
        loadSettings()
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            val repo = SettingsRepository
            blurRadius = repo.getBlurRadius()
            tintColor = repo.getTintColor()
            tintIntensity = repo.getTintIntensity()
            darkTheme = repo.isDarkTheme()
            glassAlpha = repo.getGlassAlpha()
            pillStyle = repo.getPillStyle()
            shrinkOnScroll = repo.isShrinkOnScroll()
            dragToSwitch = repo.isDragToSwitch()
            hapticFeedback = repo.isHapticFeedback()
            cornerRadius = repo.getCornerRadius()
            specularIntensity = repo.getSpecularIntensity()
            shadowElevation = repo.getShadowElevation()
            animationSpeed = repo.getAnimationSpeed()
            themeMode = repo.getThemeMode()
            accentColor = repo.getAccentColor()
            customTintEnabled = repo.isCustomTintEnabled()
            wallpaperColors = repo.isWallpaperColors()
            tiktokTabStyle = repo.getTikTokTabStyle()
            douyinTabStyle = repo.getDouyinTabStyle()
            hideNativeBar = repo.isHideNativeBar()
            videoContainerGlass = repo.isVideoContainerGlass()
            toolbarGlass = repo.isToolbarGlass()
            interactionBarGlass = repo.isInteractionBarGlass()
        }
    }
    
    fun saveBlurRadius(value: Float) {
        blurRadius = value
        viewModelScope.launch { SettingsRepository.setBlurRadius(value) }
    }
    
    fun saveTintColor(value: Int) {
        tintColor = value
        viewModelScope.launch { SettingsRepository.setTintColor(value) }
    }
    
    fun saveTintIntensity(value: Float) {
        tintIntensity = value
        viewModelScope.launch { SettingsRepository.setTintIntensity(value) }
    }
    
    fun saveDarkTheme(value: Boolean) {
        darkTheme = value
        viewModelScope.launch { SettingsRepository.setDarkTheme(value) }
    }
    
    fun saveGlassAlpha(value: Float) {
        glassAlpha = value
        viewModelScope.launch { SettingsRepository.setGlassAlpha(value) }
    }
    
    fun savePillStyle(value: Int) {
        pillStyle = value
        viewModelScope.launch { SettingsRepository.setPillStyle(value) }
    }
    
    fun saveShrinkOnScroll(value: Boolean) {
        shrinkOnScroll = value
        viewModelScope.launch { SettingsRepository.setShrinkOnScroll(value) }
    }
    
    fun saveDragToSwitch(value: Boolean) {
        dragToSwitch = value
        viewModelScope.launch { SettingsRepository.setDragToSwitch(value) }
    }
    
    fun saveHapticFeedback(value: Boolean) {
        hapticFeedback = value
        viewModelScope.launch { SettingsRepository.setHapticFeedback(value) }
    }
    
    fun saveCornerRadius(value: Float) {
        cornerRadius = value
        viewModelScope.launch { SettingsRepository.setCornerRadius(value) }
    }
    
    fun saveSpecularIntensity(value: Float) {
        specularIntensity = value
        viewModelScope.launch { SettingsRepository.setSpecularIntensity(value) }
    }
    
    fun saveShadowElevation(value: Float) {
        shadowElevation = value
        viewModelScope.launch { SettingsRepository.setShadowElevation(value) }
    }
    
    fun saveAnimationSpeed(value: Float) {
        animationSpeed = value
        viewModelScope.launch { SettingsRepository.setAnimationSpeed(value) }
    }
    
    fun saveThemeMode(value: Int) {
        themeMode = value
        viewModelScope.launch { SettingsRepository.setThemeMode(value) }
    }
    
    fun saveAccentColor(value: Int) {
        accentColor = value
        viewModelScope.launch { SettingsRepository.setAccentColor(value) }
    }
    
    fun saveCustomTintEnabled(value: Boolean) {
        customTintEnabled = value
        viewModelScope.launch { SettingsRepository.setCustomTintEnabled(value) }
    }
    
    fun saveWallpaperColors(value: Boolean) {
        wallpaperColors = value
        viewModelScope.launch { SettingsRepository.setWallpaperColors(value) }
    }
    
    fun saveTikTokTabStyle(value: Int) {
        tiktokTabStyle = value
        viewModelScope.launch { SettingsRepository.setTikTokTabStyle(value) }
    }
    
    fun saveDouyinTabStyle(value: Int) {
        douyinTabStyle = value
        viewModelScope.launch { SettingsRepository.setDouyinTabStyle(value) }
    }
    
    fun saveHideNativeBar(value: Boolean) {
        hideNativeBar = value
        viewModelScope.launch { SettingsRepository.setHideNativeBar(value) }
    }
    
    fun saveVideoContainerGlass(value: Boolean) {
        videoContainerGlass = value
        viewModelScope.launch { SettingsRepository.setVideoContainerGlass(value) }
    }
    
    fun saveToolbarGlass(value: Boolean) {
        toolbarGlass = value
        viewModelScope.launch { SettingsRepository.setToolbarGlass(value) }
    }
    
    fun saveInteractionBarGlass(value: Boolean) {
        interactionBarGlass = value
        viewModelScope.launch { SettingsRepository.setInteractionBarGlass(value) }
    }
    
    fun restartApps(context: android.content.Context) {
        viewModelScope.launch { 
            AppRestartHelper.restartTikTokApps(context)
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch { SettingsRepository.resetToDefaults() }
        loadSettings()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "TikTokGlass",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        val context = LocalContext.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Glass Appearance Card (Miuix)
            MiuixCard(title = "Glass Appearance") {
                MiuixSlider(
                    label = "Blur Radius",
                    value = viewModel.blurRadius,
                    valueRange = 0f..50f,
                    onValueChange = viewModel::saveBlurRadius,
                    unit = "px"
                )
                
                MiuixSlider(
                    label = "Tint Intensity",
                    value = viewModel.tintIntensity,
                    valueRange = 0f..1f,
                    onValueChange = viewModel::saveTintIntensity
                )
                
                MiuixSlider(
                    label = "Glass Opacity",
                    value = viewModel.glassAlpha,
                    valueRange = 0f..1f,
                    onValueChange = viewModel::saveGlassAlpha
                )
                
                MiuixSlider(
                    label = "Corner Radius",
                    value = viewModel.cornerRadius,
                    valueRange = 0f..100f,
                    onValueChange = viewModel::saveCornerRadius,
                    unit = "dp"
                )
                
                MiuixSlider(
                    label = "Specular Intensity",
                    value = viewModel.specularIntensity,
                    valueRange = 0f..1f,
                    onValueChange = viewModel::saveSpecularIntensity
                )
                
                MiuixSlider(
                    label = "Shadow Elevation",
                    value = viewModel.shadowElevation,
                    valueRange = 0f..30f,
                    onValueChange = viewModel::saveShadowElevation,
                    unit = "dp"
                )
                
                MiuixItem(label = "Dark Theme") {
                    MiuixSwitch(
                        checked = viewModel.darkTheme,
                        onCheckedChange = viewModel::saveDarkTheme
                    )
                }
                
                MiuixItem(label = "Custom Tint Color") {
                    MiuixSwitch(
                        checked = viewModel.customTintEnabled,
                        onCheckedChange = viewModel::saveCustomTintEnabled
                    )
                }
                
                MiuixItem(label = "Wallpaper Colors") {
                    MiuixSwitch(
                        checked = viewModel.wallpaperColors,
                        onCheckedChange = viewModel::saveWallpaperColors
                    )
                }
            }
            
            // Floating Bottom Bar Settings (Miuix)
            MiuixCard(title = "Floating Glass Bottom Bar") {
                MiuixDropdown(
                    label = "Pill Style",
                    options = listOf("Auto (Tablet=Bar, Phone=Pill)", "Always Pill", "Always Bar"),
                    selectedIndex = viewModel.pillStyle,
                    onSelectedChange = viewModel::savePillStyle
                )
                
                MiuixItem(label = "Shrink on Scroll Down") {
                    MiuixSwitch(
                        checked = viewModel.shrinkOnScroll,
                        onCheckedChange = viewModel::saveShrinkOnScroll
                    )
                }
                
                MiuixItem(label = "Drag to Switch Tabs") {
                    MiuixSwitch(
                        checked = viewModel.dragToSwitch,
                        onCheckedChange = viewModel::saveDragToSwitch
                    )
                }
                
                MiuixItem(label = "Haptic Feedback") {
                    MiuixSwitch(
                        checked = viewModel.hapticFeedback,
                        onCheckedChange = viewModel::saveHapticFeedback
                    )
                }
                
                MiuixSlider(
                    label = "Animation Speed",
                    value = viewModel.animationSpeed,
                    valueRange = 0.1f..3f,
                    onValueChange = viewModel::saveAnimationSpeed,
                    unit = "x"
                )
            }
            
            // Theme Mode
            MiuixCard(title = "Theme & Style") {
                MiuixDropdown(
                    label = "UI Theme",
                    options = listOf("System", "Light", "Dark", "AMOLED"),
                    selectedIndex = viewModel.themeMode,
                    onSelectedChange = viewModel::saveThemeMode
                )
            }
            
            // App Specific Hooks
            MiuixCard(title = "TikTok & Douyin Hooks") {
                MiuixDropdown(
                    label = "TikTok Global Tab Style",
                    options = listOf("Default (5 tabs with Create)", "Compact (4 tabs)", "Minimal (3 tabs)"),
                    selectedIndex = viewModel.tiktokTabStyle,
                    onSelectedChange = viewModel::saveTikTokTabStyle
                )
                
                MiuixDropdown(
                    label = "Douyin Tab Style",
                    options = listOf("Default (5 tabs)", "Compact (4 tabs)", "Minimal (3 tabs)"),
                    selectedIndex = viewModel.douyinTabStyle,
                    onSelectedChange = viewModel::saveDouyinTabStyle
                )
                
                MiuixItem(label = "Hide Native Bottom Bar") {
                    MiuixSwitch(
                        checked = viewModel.hideNativeBar,
                        onCheckedChange = viewModel::saveHideNativeBar
                    )
                }
                
                MiuixItem(label = "Video Container Glass Effect") {
                    MiuixSwitch(
                        checked = viewModel.videoContainerGlass,
                        onCheckedChange = viewModel::saveVideoContainerGlass
                    )
                }
                
                MiuixItem(label = "Toolbar Glass Effect") {
                    MiuixSwitch(
                        checked = viewModel.toolbarGlass,
                        onCheckedChange = viewModel::saveToolbarGlass
                    )
                }
                
                MiuixItem(label = "Interaction Bar Glass Effect") {
                    MiuixSwitch(
                        checked = viewModel.interactionBarGlass,
                        onCheckedChange = viewModel::saveInteractionBarGlass
                    )
                }
            }
            
            // Actions
            MiuixCard(title = "Actions") {
                val context = LocalContext.current
                MiuixButton(
                    text = "Restart TikTok / Douyin",
                    onClick = { viewModel.restartApps(context) },
                    icon = Icons.Default.Refresh,
                    isPrimary = true
                )
                
                MiuixButton(
                    text = "Reset Settings to Default",
                    onClick = { viewModel.resetToDefaults() },
                    icon = Icons.Default.Refresh,
                    isPrimary = false,
                    isDestructive = true
                )
            }
            
            // Footer Info
            MiuixCard(title = "About TikTokGlass") {
                MiuixItem(label = "Version", trailing = { Text("1.0.0", color = MiuixColors.TextSecondary, fontSize = 14.sp) })
                MiuixItem(label = "Design", trailing = { Text("HyperOS (Miuix)", color = MiuixColors.HyperBlue, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) })
                MiuixItem(label = "Compatibility", trailing = { Text("Android 13+, LSPosed", color = MiuixColors.TextSecondary, fontSize = 14.sp) })
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
