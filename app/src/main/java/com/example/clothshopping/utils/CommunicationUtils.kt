package com.example.clothshopping.utils

import com.example.clothshopping.data.AppConfig

object CommunicationUtils {
    private var currentConfig: AppConfig = AppConfig.DEFAULT
    
    fun updateConfig(config: AppConfig) {
        currentConfig = config
    }
    
    fun getConfig(): AppConfig = currentConfig
}
