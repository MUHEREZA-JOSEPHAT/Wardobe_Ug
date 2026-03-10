package com.example.clothshopping.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Support
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox

// Data class for bottom nav items
private data class BottomNavItem(val label: String, val icon: ImageVector)

@Composable
fun BottomNavBar(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    favoritesCount: Int = 0
) {
    val items = listOf(
        BottomNavItem("Home", Icons.Filled.Home),
        BottomNavItem("Favorite", Icons.Filled.Favorite),
        BottomNavItem("Cart", Icons.Filled.ShoppingCart),
        BottomNavItem("Support", Icons.Filled.Support),
        BottomNavItem("Profile", Icons.Filled.Person)
    )
    NavigationBar {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = { onItemSelected(index) },
                icon = {
                    if (index == 1 && favoritesCount > 0) {
                        BadgedBox(badge = { Badge { Text(favoritesCount.toString()) } }) {
                            Icon(item.icon, contentDescription = item.label)
                        }
                    } else {
                        Icon(item.icon, contentDescription = item.label)
                    }
                },
                label = { Text(item.label) }
            )
        }
    }
} 