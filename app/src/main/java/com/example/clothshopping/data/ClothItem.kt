package com.example.clothshopping.data

data class ClothItem(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val category: ClothCategory = ClothCategory.MEN,
    val size: String = "",
    val available: Boolean = true
) 