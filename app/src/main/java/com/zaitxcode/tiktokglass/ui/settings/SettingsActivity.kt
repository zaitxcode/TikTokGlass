package com.zaitxcode.tiktokglass.ui.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaitxcode.tiktokglass.ui.theme.TikTokGlassTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class SettingsActivity : ComponentActivity() {
    
    private val viewModel: SettingsViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TikTokGlassTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    SettingsScreen(viewModel = viewModel)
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
    
    fun resetToDefaults() {
        viewModelScope.launch { SettingsRepository.resetToDefaults() }
        loadSettings()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        TopAppBar(
            title = { Text("TikTokGlass Settings") },
            navigationIcon = {
                IconButton(onClick = { /* finish activity */ }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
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
            
            SettingsSection(title = "Theme") {
                SettingDropdown(
                    label = "Theme Mode",
                    options = listOf("System", "Light", "Dark", "AMOLED"),
                    selectedIndex = viewModel.themeMode,
                    onSelectedChange = viewModel::saveThemeMode
                )
                
                SettingItem(
                    label = "Accent Color",
                    content = {
                        Text(
                            text = String.format("#%06X", viewModel.accentColor and 0xFFFFFF),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
            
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
            
            SettingsSection(title = "Actions") {
                SettingButton(
                    label = "Restart TikTok/Douyin",
                    onClick = { /* Send broadcast to restart app */ },
                    icon = Icons.Default.Refresh
                )
                
                SettingButton(
                    label = "Reset to Defaults",
                    onClick = { viewModel.resetToDefaults() },
                    icon = Icons.Default.Refresh,
                    isDestructive = true
                )
            }
            
            AboutSection()
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 16.sp)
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
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SettingSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    unit: String = ""
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = label, fontSize = 16.sp)
            Text(
                text = if (unit.isNotBlank()) "${value.roundToInt()}$unit" else "%.1f".format(value),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.fillMaxWidth()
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
    var expanded by remember { mutableStateOf(false) }

    SettingItem(label = label) {
        Box {
            TextButton(onClick = { expanded = true }) {
                Text(
                    text = options.getOrElse(selectedIndex) { "" },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(text = option) },
                        onClick = {
                            onSelectedChange(index)
                            expanded = false
                        }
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
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isDestructive) 
                MaterialTheme.colorScheme.errorContainer 
            else 
                MaterialTheme.colorScheme.primaryContainer,
            contentColor = if (isDestructive)
                MaterialTheme.colorScheme.onErrorContainer
            else
                MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = label, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun AboutSection() {
    SettingsSection(title = "About") {
        SettingItem(
            label = "Version",
            content = {
                Text(
                    text = "1.0.0",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )
        
        SettingItem(
            label = "Requires",
            content = {
                Text(
                    text = "Android 13+, Root, LSPosed/Vector (API 102)",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )
        
        SettingItem(
            label = "Disclaimer",
            content = {
                Text(
                    text = "Not affiliated with TikTok, ByteDance, or Meta",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        )
    }
}
