package com.zaitxcode.tiktokglass

import android.app.Application
import androidx.datastore.preferences.core.preferencesDataStore
import com.zaitxcode.tiktokglass.module.TikTokGlassModule
import com.zaitxcode.tiktokglass.ui.settings.SettingsRepository
import org.lsposed.lspapi.LSPosed
import org.lsposed.lspapi.LSPosedModule

class TikTokGlassApplication : Application(), LSPosedModule {

    companion object {
        private const val DATASTORE_NAME = "tiktokglass_prefs"
        val dataStore by lazy { 
            preferencesDataStore(name = DATASTORE_NAME) 
        }
    }

    override fun onCreate() {
        super.onCreate()
        
        // Initialize LSPosed module
        LSPosed.init(this)
        
        // Initialize settings repository
        SettingsRepository.initialize(dataStore, this)
        
        // Register the Xposed module hook
        TikTokGlassModule.register()
    }
}