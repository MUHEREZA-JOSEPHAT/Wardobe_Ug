package com.example.clothshopping.data

data class AppConfig(
    val supportPhone: String = "+256706075226",
    val supportWhatsApp: String = "+256706075226", 
    val supportEmail: String = "wardrobeug@gmail.com",
    val businessName: String = "ClothShopping",
    val website: String = "https://wardrobeug@gmail.com"
) {
    companion object {
        // Default configuration - you can load this from Firebase or local config
        val DEFAULT = AppConfig(
            supportPhone = "+256706075226", // Replace with your actual support number
            supportWhatsApp = "+256706075226", // Replace with your actual WhatsApp number
            supportEmail = "wardrobeug.com", // Replace with your actual email
            businessName = "WARDROBE UG",
            website = "https://wardrobeug@gmail.com"
        )
    }
}







