package com.example.clothshopping.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.clothshopping.data.ClothCategory
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import coil.compose.AsyncImage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.ContentScale

@Composable
fun CategorySelector(
    selectedCategory: ClothCategory?,
    onCategorySelected: (ClothCategory?) -> Unit,
    allClothItems: List<com.example.clothshopping.data.ClothItem>,
    modifier: Modifier = Modifier
) {
    val allCategories = listOf<ClothCategory?>(null) + ClothCategory.values().toList()
    val displayNames = mapOf<ClothCategory?, String>(null to "All") + ClothCategory.values().associateWith { it.displayName }
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Categories",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start).padding(8.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(allCategories) { category ->
                val images = if (category == null) {
                    allClothItems.map { it.imageUrl }.distinct().filter { it.isNotBlank() }
                } else {
                    allClothItems.filter { it.category == category }.map { it.imageUrl }.distinct().filter { it.isNotBlank() }
                }
                CategoryCardWithSlideshow(
                    displayName = displayNames[category] ?: "",
                    selected = selectedCategory == category,
                    onClick = { onCategorySelected(category) },
                    images = images
                )
            }
        }
    }
}

@Composable
fun CategoryCardWithSlideshow(
    displayName: String,
    selected: Boolean,
    onClick: () -> Unit,
    images: List<String>
) {
    val cardColor = if (selected) MaterialTheme.colorScheme.primary else Color.LightGray
    val textColor = if (selected) Color.White else Color.Black
    var currentIndex by remember { mutableStateOf(0) }
    // Auto-advance the slideshow
    LaunchedEffect(images) {
        if (images.size > 1) {
            while (true) {
                delay(1800)
                currentIndex = (currentIndex + 1) % images.size
            }
        }
    }
    Card(
        modifier = Modifier
            .padding(4.dp)
            .aspectRatio(1f)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            if (images.isNotEmpty()) {
                AsyncImage(
                    model = images[currentIndex],
                    contentDescription = displayName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(cardColor.copy(alpha = 0.7f))
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(displayName, fontWeight = FontWeight.Bold, color = textColor)
                }
            } else {
                Text(displayName, fontWeight = FontWeight.Bold, color = textColor)
            }
        }
    }
} 