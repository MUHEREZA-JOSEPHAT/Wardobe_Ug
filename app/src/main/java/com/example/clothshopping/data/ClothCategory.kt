package com.example.clothshopping.data

enum class ClothCategory(val displayName: String) {
    MEN("Men"),
    WOMEN("Women"),
    TEEN_BOYS("Teen Boys"),
    TEEN_GIRLS("Teen Girls"),
    BABIES("Babies"),
    ACCESSORIES("Accessories");

    companion object {
        fun fromString(value: String): ClothCategory? {
            return values().find { it.name == value }
        }
    }
} 