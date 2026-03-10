package com.example.clothshopping.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose

class ConfigRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val configRef = firestore.collection("app_config").document("contact_info")
    
    /**
     * Loads configuration from Firebase Firestore
     * Falls back to default config if Firebase is unavailable
     */
    suspend fun getAppConfig(): AppConfig {
        return try {
            val document = configRef.get().await()
            if (document.exists()) {
                document.toObject(AppConfig::class.java) ?: AppConfig.DEFAULT
            } else {
                // Create default config in Firebase if it doesn't exist
                configRef.set(AppConfig.DEFAULT).await()
                AppConfig.DEFAULT
            }
        } catch (e: Exception) {
            // Fallback to default config if Firebase fails
            AppConfig.DEFAULT
        }
    }
    
    /**
     * Updates configuration in Firebase
     */
    suspend fun updateAppConfig(config: AppConfig) {
        try {
            configRef.set(config).await()
        } catch (e: Exception) {
            throw Exception("Failed to update configuration: ${e.message}")
        }
    }
    
    /**
     * Gets real-time updates of configuration from Firebase
     */
    fun getAppConfigFlow(): Flow<AppConfig> = callbackFlow {
        val listener = configRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(AppConfig.DEFAULT)
                return@addSnapshotListener
            }
            
            val config = snapshot?.toObject(AppConfig::class.java) ?: AppConfig.DEFAULT
            trySend(config)
        }
        
        awaitClose { listener.remove() }
    }
}
