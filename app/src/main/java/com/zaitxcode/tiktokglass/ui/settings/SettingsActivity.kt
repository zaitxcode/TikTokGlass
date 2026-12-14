package com.zaitxcode.tiktokglass.ui.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class SettingsActivity : ComponentActivity() {
    
    private val viewModel: SettingsViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TikTokGlassTheme {
                androidx.compose.material3.Surface(
                    modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.surface
                ) {
                    SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }
    
    private fun enableEdgeToEdge() {
        window.setStatusBarColor(androidx.compose.ui.graphics.Color.Transparent.toArgb())
        window.setNavigationBarColor(androidx.compose.ui.graphics.Color.Transparent.toArgb())
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }
}

class SettingsViewModel : ViewModel() {
    // Settings state backed by DataStore
    var blurRadius by mutableStateOf(20f)
    var tintColor by mutableStateOf(0xFFFFFFFF)
    var tintIntensity by mutableStateOf(0.12f)
    var darkTheme by mutableStateOf(false)
    var glassAlpha by mutableStateOf(0.85f)
    var pillStyle by mutableStateOf(0) // 0=auto, 1=always pill, 2=always bar
    var shrinkOnScroll by mutableStateOf(true)
    var dragToSwitch by mutableStateOf(true)
    var hapticFeedback by mutableStateOf(true)
    var cornerRadius by mutableStateOf(28f)
    var specularIntensity by mutableStateOf(0.3f)
    var shadowElevation by mutableStateOf(8f)
    var animationSpeed by mutableStateOf(1.0f)
    var themeMode by mutableStateOf(0) // 0=system, 1=light, 2=dark, 3=amoled
    var accentColor by mutableStateOf(0xFF007AFF)
    var customTintEnabled by mutableStateOf(false)
    var wallpaperColors by mutableStateOf(false)
    
    // TikTok/Douyin specific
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
            val repo = com.zaitxcode.tiktokglass.ui.settings.SettingsRepository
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
    
    fun resetToDefaults() {
        viewModelScope.launch { SettingsRepository.resetToDefaults() }
        loadSettings()
    }
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    androidx.compose.foundation.layout.Column(
        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(0.dp)
    ) {
        // Top App Bar
        androidx.compose.material3.TopAppBar(
            title = { androidx.compose.material3.Text("TikTokGlass Settings") },
            navigationIcon = {
                androidx.compose.material3.IconButton(onClick = { /* finish activity */ }) {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer
            )
        )
        
        // Settings List
        androidx.compose.foundation.layout.Column(
            modifier = androidx.compose.ui.Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(24.dp)
        ) {
            // Glass Appearance Section
            SettingsSection(title = "Glass Appearance") {
                SettingSlider(
                    label = "Blur Radius",
                    value = viewModel.blurRadius,
                    valueRange = 0f..50f,
                    onValueChange = viewModel::saveBlurRadius,
                    unit = "px"
                )
                
                SettingSlider(
                    label = "Tint Intensity",
                    value = viewModel.tintIntensity,
                    valueRange = 0f..1f,
                    onValueChange = viewModel::saveTintIntensity
                )
                
                SettingSlider(
                    label = "Glass Opacity",
                    value = viewModel.glassAlpha,
                    valueRange = 0f..1f,
                    onValueChange = viewModel::saveGlassAlpha
                )
                
                SettingSlider(
                    label = "Corner Radius",
                    value = viewModel.cornerRadius,
                    valueRange = 0f..100f,
                    onValueChange = viewModel::saveCornerRadius,
                    unit = "dp"
                )
                
                SettingSlider(
                    label = "Specular Intensity",
                    value = viewModel.specularIntensity,
                    valueRange = 0f..1f,
                    onValueChange = viewModel::saveSpecularIntensity
                )
                
                SettingSlider(
                    label = "Shadow Elevation",
                    value = viewModel.shadowElevation,
                    valueRange = 0f..30f,
                    onValueChange = viewModel::saveShadowElevation,
                    unit = "dp"
                )
                
                SettingToggle(
                    label = "Dark Theme",
                    checked = viewModel.darkTheme,
                    onCheckedChange = viewModel::saveDarkTheme
                )
                
                SettingToggle(
                    label = "Custom Tint Color",
                    checked = viewModel.customTintEnabled,
                    onCheckedChange = viewModel::saveCustomTintEnabled
                )
                
                SettingToggle(
                    label = "Wallpaper-based Colors",
                    checked = viewModel.wallpaperColors,
                    onCheckedChange = viewModel::saveWallpaperColors
                )
            }
            
            // Bottom Bar Section
            SettingsSection(title = "Floating Bottom Bar") {
                SettingDropdown(
                    label = "Pill Style",
                    options = listOf("Auto (Tablet=Bar, Phone=Pill)", "Always Pill", "Always Bar"),
                    selectedIndex = viewModel.pillStyle,
                    onSelectedChange = viewModel::savePillStyle
                )
                
                SettingToggle(
                    label = "Shrink on Scroll Down",
                    checked = viewModel.shrinkOnScroll,
                    onCheckedChange = viewModel::saveShrinkOnScroll
                )
                
                SettingToggle(
                    label = "Drag to Switch Tabs",
                    checked = viewModel.dragToSwitch,
                    onCheckedChange = viewModel::saveDragToSwitch
                )
                
                SettingToggle(
                    label = "Haptic Feedback",
                    checked = viewModel.hapticFeedback,
                    onCheckedChange = viewModel::saveHapticFeedback
                )
                
                SettingSlider(
                    label = "Animation Speed",
                    value = viewModel.animationSpeed,
                    valueRange = 0.1f..3f,
                    onValueChange = viewModel::saveAnimationSpeed,
                    unit = "x"
                )
            }
            
            // Theme Section
            SettingsSection(title = "Theme") {
                SettingDropdown(
                    label = "Theme Mode",
                    options = listOf("System", "Light", "Dark", "AMOLED"),
                    selectedIndex = viewModel.themeMode,
                    onSelectedChange = viewModel::saveThemeMode
                )
                
                // Accent color picker would go here
                SettingItem(
                    label = "Accent Color",
                    content = {
                        androidx.compose.material3.Text(
                            text = String.format("#%06X", viewModel.accentColor and 0xFFFFFF),
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
            
            // TikTok/Douyin Specific Section
            SettingsSection(title = "App-Specific Settings") {
                SettingDropdown(
                    label = "TikTok Global Tab Style",
                    options = listOf("Default (5 tabs with Create)", "Compact (4 tabs)", "Minimal (3 tabs)"),
                    selectedIndex = viewModel.tiktokTabStyle,
                    onSelectedChange = viewModel::saveTikTokTabStyle
                )
                
                SettingDropdown(
                    label = "Douyin Tab Style",
                    options = listOf("Default (5 tabs)", "Compact (4 tabs)", "Minimal (3 tabs)"),
                    selectedIndex = viewModel.douyinTabStyle,
                    onSelectedChange = viewModel::saveDouyinTabStyle
                )
                
                SettingToggle(
                    label = "Hide Native Bottom Bar",
                    checked = viewModel.hideNativeBar,
                    onCheckedChange = viewModel::saveHideNativeBar
                )
                
                SettingToggle(
                    label = "Video Container Glass Effect",
                    checked = viewModel.videoContainerGlass,
                    onCheckedChange = viewModel::saveVideoContainerGlass
                )
                
                SettingToggle(
                    label = "Toolbar Glass Effect",
                    checked = viewModel.toolbarGlass,
                    onCheckedChange = viewModel::saveToolbarGlass
                )
                
                SettingToggle(
                    label = "Interaction Bar Glass Effect",
                    checked = viewModel.interactionBarGlass,
                    onCheckedChange = viewModel::saveInteractionBarGlass
                )
            }
            
            // Actions
            SettingsSection(title = "Actions") {
                SettingButton(
                    label = "Restart TikTok/Douyin",
                    onClick = { /* Send broadcast to restart app */ },
                    icon = androidx.compose.material.icons.Icons.Default.RestartAlt
                )
                
                SettingButton(
                    label = "Reset to Defaults",
                    onClick = { viewModel.resetToDefaults() },
                    icon = androidx.compose.material.icons.Icons.Default.Restore,
                    isDestructive = true
                )
            }
            
            // About
            SettingsSection(title = "About") {
                SettingItem(
                    label = "Version",
                    content = {
                        androidx.compose.material3.Text(
                            text = "1.0.0",
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
                
                SettingItem(
                    label = "Requires",
                    content = {
                        androidx.compose.material3.Text(
                            text = "Android 13+, Root, LSPosed/Vector (API 102)",
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
                
                SettingItem(
                    label = "Disclaimer",
                    content = {
                        androidx.compose.material3.Text(
                            text = "Not affiliated with TikTok, ByteDance, or Meta",
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    androidx.compose.material3.Card(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = androidx.compose.ui.Modifier.padding(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
        ) {
            androidx.compose.material3.Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
fun SettingItem(
    label: String,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.Row(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        androidx.compose.material3.Text(text = label, fontSize = 16.sp)
        content()
    }
}

@Composable
fun SettingToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    SettingItem(label = label) {
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SettingSlider(
    label: String,
    value: Float,
    valueRange: androidx.compose.ui.unit.ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    unit: String = ""
) {
    androidx.compose.foundation.layout.Column(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
    ) {
        androidx.compose.foundation.layout.Row(
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
            androidx.compose.material3.Text(text = label, fontSize = 16.sp)
            androidx.compose.material3.Text(
                text = if (unit.isNotBlank()) "${value.roundToInt()}$unit" else "%.1f".format(value),
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        androidx.compose.material3.Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SettingDropdown(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit
) {
    SettingItem(label = label) {
        androidx.compose.material3.MenuAnchor { anchor ->
            androidx.compose.material3.Text(
                text = options[selectedIndex],
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            androidx.compose.material3.DropdownMenu(
                expanded = true, // Would be controlled by state in real implementation
                onDismissRequest = {},
                anchor = anchor
            ) {
                options.forEachIndexed { index, option ->
                    androidx.compose.material3.DropdownMenuItem(
                        onClick = { onSelectedChange(index) },
                        text = { androidx.compose.material3.Text(text = option) }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingButton(
    label: String,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isDestructive: Boolean = false
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (isDestructive) 
                androidx.compose.material3.MaterialTheme.colorScheme.errorContainer 
            else 
                androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = androidx.compose.ui.Modifier.size(20.dp)
            )
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.width(12.dp))
            androidx.compose.material3.Text(text = label, fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
        }
    }
}