package com.zaitxcode.tiktokglass

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.core.DataStore
import com.zaitxcode.tiktokglass.module.TikTokGlassModule
import com.zaitxcode.tiktokglass.ui.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

// Extension property for DataStore
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tiktokglass_prefs")

class TikTokGlassApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize settings repository using the extension property
        SettingsRepository.initialize(this.dataStore, this)
        
        // Register the Xposed module hook
        TikTokGlassModule.register()
    }
}