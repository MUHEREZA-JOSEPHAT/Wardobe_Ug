package com.example.clothshopping.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clothshopping.data.AppConfig
import com.example.clothshopping.data.ConfigRepository
import com.example.clothshopping.utils.CommunicationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConfigViewModel : ViewModel() {
    private val repository = ConfigRepository()
    
    private val _config = MutableStateFlow(AppConfig.DEFAULT)
    val config: StateFlow<AppConfig> = _config.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    init {
        loadConfig()
    }
    
    private fun loadConfig() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val appConfig = repository.getAppConfig()
                _config.value = appConfig
                
                // Update the CommunicationUtils with the loaded config
                CommunicationUtils.updateConfig(appConfig)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load configuration"
                // Keep using default config
                CommunicationUtils.updateConfig(AppConfig.DEFAULT)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun updateConfig(newConfig: AppConfig) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                repository.updateAppConfig(newConfig)
                _config.value = newConfig
                CommunicationUtils.updateConfig(newConfig)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update configuration"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun refreshConfig() {
        loadConfig()
    }
}





















