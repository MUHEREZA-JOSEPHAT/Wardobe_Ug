package com.example.clothshopping.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.clothshopping.data.ClothItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.draw.scale
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import android.view.MotionEvent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ClothItemCard(
    clothItem: ClothItem,
    onItemClick: (ClothItem) -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onFavoriteClick: (() -> Unit)? = null,
    onAddToCart: (() -> Unit)? = null
) {
    var localFavorite by remember { mutableStateOf(isFavorite) }
    LaunchedEffect(isFavorite) {
        // Sync local optimistic state with source of truth when it changes upstream
        localFavorite = isFavorite
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f)
            .padding(8.dp),
        onClick = { onItemClick(clothItem) }
    ) {
        Box {
            Column(
                modifier = Modifier.fillMaxSize().padding(0.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                AsyncImage(
                    model = clothItem.imageUrl,
                    contentDescription = clothItem.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp), // Reduced height for image
                    contentScale = ContentScale.Crop
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        text = clothItem.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$${clothItem.price}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Size: ${clothItem.size}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = clothItem.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 3
                    )
                    if (!clothItem.available) {
                        Text(
                            text = "Out of Stock",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                if (onAddToCart != null) {
                    Button(
                        onClick = onAddToCart,
                        modifier = Modifier.fillMaxWidth().padding(4.dp)
                    ) {
                        Text("Add to Cart")
                    }
                }
            }
            if (onFavoriteClick != null) {
                val pressed = remember { mutableStateOf(false) }
                val scale = animateFloatAsState(
                    targetValue = if (pressed.value) 1.3f else 1f,
                    animationSpec = tween(durationMillis = 150), label = "FavoriteIconScale"
                )
                IconButton(
                    onClick = {
                        pressed.value = true
                        // Optimistic UI: flip immediately
                        localFavorite = !localFavorite
                        onFavoriteClick()
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .scale(scale.value)
                        .pointerInteropFilter { event: MotionEvent ->
                            when (event.action) {
                                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> pressed.value = false
                            }
                            false
                        }
                ) {
                    Icon(
                        imageVector = if (localFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (localFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (localFavorite) Color.Red else Color.LightGray
                    )
                }
            }
        }
    }
} 