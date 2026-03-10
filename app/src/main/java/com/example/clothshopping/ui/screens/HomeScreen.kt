package com.example.clothshopping.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.rememberCoroutineScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.example.clothshopping.ui.ClothViewModel
import com.example.clothshopping.ui.components.BottomNavBar
import com.example.clothshopping.ui.components.CategorySelector
import com.example.clothshopping.ui.components.ClothItemCard
import androidx.compose.material.icons.filled.ArrowBack
import com.example.clothshopping.data.ClothCategory
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Delete
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyItems
import com.example.clothshopping.data.ClothItem
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlin.math.max
import com.example.clothshopping.ui.components.QuickContactButtons
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTabContent(viewModel: ClothViewModel, onSignOut: () -> Unit) {
    val user = FirebaseAuth.getInstance().currentUser
    var editableName by remember { mutableStateOf(user?.displayName ?: "") }
    var saving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var saveSuccess by remember { mutableStateOf(false) }
    var uploading by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }
    var profilePhotoUrl by remember { mutableStateOf(user?.photoUrl) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            uploading = true
            uploadError = null
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val storageRef = FirebaseStorage.getInstance().reference.child("profile_pics/${user?.uid}.jpg")
                    storageRef.putFile(uri).await()
                    val downloadUrl = storageRef.downloadUrl.await()
                    user?.updateProfile(com.google.firebase.auth.UserProfileChangeRequest.Builder().setPhotoUri(downloadUrl).build())?.await()
                    profilePhotoUrl = downloadUrl
                } catch (e: Exception) {
                    uploadError = e.message
                } finally {
                    uploading = false
                }
            }
        }
    }

    val orders by viewModel.orderHistory.collectAsState()

	// State for order detail dialog
	var selectedOrder by remember { mutableStateOf<ClothViewModel.Order?>(null) }
	var showOrderDialog by remember { mutableStateOf(false) }
	val dateFormatter = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (user != null) {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Profile", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Logged in as:", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                        .clickable(enabled = !uploading) { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (profilePhotoUrl != null) {
                        Image(
                            painter = rememberAsyncImagePainter(profilePhotoUrl),
                            contentDescription = "Profile Photo",
                            modifier = Modifier.size(100.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = "Profile Photo",
                            modifier = Modifier.size(100.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (uploading) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    }
                }
                if (uploadError != null) {
                    Text("Upload error: $uploadError", color = MaterialTheme.colorScheme.error)
                }
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = editableName,
                    onValueChange = {
                        editableName = it
                        saveSuccess = false
                    },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(0.8f)
                            )
                            Button(
                    onClick = {
                        saving = true
                        saveError = null
                        saveSuccess = false
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                user.updateProfile(com.google.firebase.auth.UserProfileChangeRequest.Builder().setDisplayName(editableName).build()).await()
                                saveSuccess = true
                            } catch (e: Exception) {
                                saveError = e.message
                            } finally {
                                saving = false
                            }
                        }
                    },
                    enabled = !saving && editableName.isNotBlank() && editableName != (user.displayName ?: "")
                ) {
                    if (saving) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp))
                    } else {
                        Text("Save")
                    }
                }
                if (saveError != null) {
                    Text("Error: $saveError", color = MaterialTheme.colorScheme.error)
                }
                if (saveSuccess) {
                    Text("Name updated successfully!", color = Color(0xFF388E3C))
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Text("Email: ${user.email}", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(24.dp))

                // Order history section
                Text("My Orders", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                if (orders.isEmpty()) {
                    Text("No orders yet.")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .weight(1f, fill = false)
						) {
							items(orders) { order ->
								Card(
									modifier = Modifier
										.fillMaxWidth()
										.padding(vertical = 6.dp)
										.clickable {
											selectedOrder = order
											showOrderDialog = true
										},
									shape = RoundedCornerShape(12.dp)
								) {
									Column(modifier = Modifier.padding(12.dp)) {
										Text("Placed: ${dateFormatter.format(order.timestamp)}", style = MaterialTheme.typography.bodySmall)
										Text("Total: $${"%.2f".format(order.total)}", style = MaterialTheme.typography.bodyMedium)
										Spacer(modifier = Modifier.height(8.dp))
										order.items.forEach { (item, qty) ->
											Text("• ${item.name}  x$qty  | Size: ${item.size}  | $${item.price}", style = MaterialTheme.typography.bodySmall)
										}
									}
								}
							}
						}
                }
                
                
                Button(
                    onClick = {
                        FirebaseAuth.getInstance().signOut()
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Sign Out", color = MaterialTheme.colorScheme.onError)
                }

				// Order detail dialog
				if (showOrderDialog && selectedOrder != null) {
					val order = selectedOrder!!
					AlertDialog(
						onDismissRequest = {
							showOrderDialog = false
							selectedOrder = null
						},
						title = {
							Text("Order on ${dateFormatter.format(order.timestamp)}")
						},
						text = {
							val scrollState = rememberScrollState()
							Column(modifier = Modifier.fillMaxWidth().verticalScroll(scrollState)) {
								var name by remember { mutableStateOf(order.form.name) }
								var phone by remember { mutableStateOf(order.form.phone) }
								var street by remember { mutableStateOf(order.form.street) }
								var additionalInfo by remember { mutableStateOf(order.form.additionalInfo) }
								var region by remember { mutableStateOf(order.form.region) }
								var city by remember { mutableStateOf(order.form.city) }
								var country by remember { mutableStateOf(order.form.country) }

								Text("Contact / Delivery Info", style = MaterialTheme.typography.titleSmall)
								Spacer(modifier = Modifier.height(6.dp))
								OutlinedTextField(
									value = name,
									onValueChange = { name = it },
									label = { Text("Name") },
									singleLine = true,
									modifier = Modifier.fillMaxWidth()
								)
								Spacer(modifier = Modifier.height(8.dp))
								OutlinedTextField(
									value = phone,
									onValueChange = { phone = it },
									label = { Text("Phone Number") },
									singleLine = true,
									modifier = Modifier.fillMaxWidth()
								)
								Spacer(modifier = Modifier.height(8.dp))
								OutlinedTextField(
									value = street,
									onValueChange = { street = it },
									label = { Text("Street Name") },
									singleLine = true,
									modifier = Modifier.fillMaxWidth()
								)
								Spacer(modifier = Modifier.height(8.dp))
								OutlinedTextField(
									value = additionalInfo,
									onValueChange = { additionalInfo = it },
									label = { Text("Additional Information") },
									modifier = Modifier.fillMaxWidth()
								)
								Spacer(modifier = Modifier.height(8.dp))
								OutlinedTextField(
									value = region,
									onValueChange = { region = it },
									label = { Text("Region") },
									singleLine = true,
									modifier = Modifier.fillMaxWidth()
								)
								Spacer(modifier = Modifier.height(8.dp))
								OutlinedTextField(
									value = city,
									onValueChange = { city = it },
									label = { Text("City") },
									singleLine = true,
									modifier = Modifier.fillMaxWidth()
								)
								Spacer(modifier = Modifier.height(8.dp))
								OutlinedTextField(
									value = country,
									onValueChange = { country = it },
									label = { Text("Country") },
									singleLine = true,
									modifier = Modifier.fillMaxWidth()
								)

								Spacer(modifier = Modifier.height(12.dp))
								Text("Items", style = MaterialTheme.typography.titleSmall)
								Spacer(modifier = Modifier.height(6.dp))
								order.items.forEach { (item, qty) ->
									Text("• ${item.name}  x$qty  | Size: ${item.size}  | $${item.price}", style = MaterialTheme.typography.bodySmall)
								}
								Spacer(modifier = Modifier.height(8.dp))
								Text("Total: $${"%.2f".format(order.total)}", style = MaterialTheme.typography.titleMedium)
							}
						},
						confirmButton = {
							TextButton(onClick = {
								showOrderDialog = false
								selectedOrder = null
							}) { Text("Close") }
						}
					)
				}
            }
        } else {
            Text("No user logged in.", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun FavoriteScreen(viewModel: ClothViewModel, onItemClick: (com.example.clothshopping.data.ClothItem) -> Unit) {
    val favoriteClothes by viewModel.favoriteClothes.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    Box(modifier = Modifier.fillMaxSize()) {
        if (favoriteClothes.isEmpty()) {
            Text(
                "No favorite items yet!",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(favoriteClothes) { clothItem ->
                    ClothItemCard(
                        clothItem = clothItem,
                        onItemClick = onItemClick,
                        modifier = Modifier.padding(4.dp),
                        isFavorite = true,
                        onFavoriteClick = { viewModel.removeFromFavorites(clothItem.id) },
                        onAddToCart = { viewModel.addToCart(clothItem.id) }
                    )
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun CartScreen(
    viewModel: ClothViewModel,
    isAuthenticated: Boolean = true,
    onAuthRequired: () -> Unit = {}
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val total = viewModel.getCartTotal()
    val context = LocalContext.current
    var showPaymentSheet by remember { mutableStateOf(false) }
    var selectedPayment by remember { mutableStateOf<String?>(null) }
    var showOrderForm by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    Box(modifier = Modifier.fillMaxSize()) {
    if (cartItems.isEmpty()) {
            Text("Your cart is empty!", style = MaterialTheme.typography.titleLarge, modifier = Modifier.align(Alignment.Center))
    } else {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text("Cart", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.weight(1f)) {
                    items(cartItems) { pair ->
                        val (item, qty) = pair
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                                Image(
                                    painter = rememberAsyncImagePainter(item.imageUrl),
                                contentDescription = item.name,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text("$${item.price}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Size: ${item.size}", style = MaterialTheme.typography.bodySmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { viewModel.updateCartQuantity(item.id, qty - 1) }, enabled = qty > 1) {
                                        Text("-")
                                    }
                                    Text(qty.toString(), modifier = Modifier.padding(horizontal = 8.dp))
                                    IconButton(onClick = { viewModel.updateCartQuantity(item.id, qty + 1) }) {
                                        Text("+")
                                    }
                                }
                                IconButton(onClick = { viewModel.removeFromCart(item.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Total: $${"%.2f".format(total)}", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                
                // Quick contact buttons for order support
                QuickContactButtons()
                
                Spacer(modifier = Modifier.height(8.dp))
            Button(
                    onClick = {
                        if (!isAuthenticated) {
                            onAuthRequired()
                        } else {
                            selectedPayment = null
                            showPaymentSheet = true
                        }
                    },
                modifier = Modifier.fillMaxWidth(),
                enabled = cartItems.isNotEmpty()
            ) {
                Text("Checkout")
                }
            }
        }
    }
    if (showPaymentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPaymentSheet = false },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)) {
                if (!showOrderForm) {
                    Text("Select payment method", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    val options = listOf(
                        "Airtel Money",
                        "MTN MoMo",
                        "PayPal",
                        "Visa",
                        "Mastercard",
                        "Cash on Delivery"
                    )
                    options.forEach { option ->
                        OutlinedButton(
                            onClick = { selectedPayment = option },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selectedPayment == option) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent
                            )
                        ) {
                            Text(option)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (selectedPayment != null) {
                                showOrderForm = true
                            } else {
                                Toast.makeText(context, "Select a payment method first", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedPayment != null
                    ) {
                        Text("Proceed")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Note: This is a preview UI. Integrate actual gateways later.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                    ) {
                        var name by remember { mutableStateOf("") }
                        var phone by remember { mutableStateOf("") }
                        var street by remember { mutableStateOf("") }
                        var additionalInfo by remember { mutableStateOf("") }
                        var region by remember { mutableStateOf("") }
                        var city by remember { mutableStateOf("") }
                        var country by remember { mutableStateOf("") }

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = street,
                            onValueChange = { street = it },
                            label = { Text("Street Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = additionalInfo,
                            onValueChange = { additionalInfo = it },
                            label = { Text("Additional Information") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = region,
                            onValueChange = { region = it },
                            label = { Text("Region") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = country,
                            onValueChange = { country = it },
                            label = { Text("Country") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    Button(
                            onClick = {
                                val requiredOk = name.isNotBlank() && phone.isNotBlank() && street.isNotBlank() && region.isNotBlank() && city.isNotBlank() && country.isNotBlank()
                                if (requiredOk) {
                                val method = selectedPayment ?: "Payment"
                                coroutineScope.launch {
                                    Toast.makeText(context, "Order placed ($method)", Toast.LENGTH_SHORT).show()
                                    // Save order and clear cart
                                    viewModel.addOrder(
                                        cartItems,
                                        total,
                                        com.example.clothshopping.ui.ClothViewModel.OrderForm(
                                            name = name,
                                            phone = phone,
                                            street = street,
                                            additionalInfo = additionalInfo,
                                            region = region,
                                            city = city,
                                            country = country
                                        )
                                    )
                                    viewModel.clearCart()
                                    // Smoothly hide sheet to avoid UI freeze
                                    sheetState.hide()
                                    showPaymentSheet = false
                                    showOrderForm = false
                                }
                                } else {
                                    Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Place Order")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryItemsScreen(
    category: ClothCategory?,
    items: List<com.example.clothshopping.data.ClothItem>,
    onBack: () -> Unit,
    onItemClick: (com.example.clothshopping.data.ClothItem) -> Unit,
    isFavorite: (String) -> Boolean,
    onFavoriteClick: (String) -> Unit,
    onAddToCart: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category?.displayName ?: "All") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp),
            modifier = Modifier.padding(innerPadding).fillMaxSize()
        ) {
            items(items) { clothItem ->
                ClothItemCard(
                    clothItem = clothItem,
                    onItemClick = onItemClick,
                    modifier = Modifier.padding(4.dp),
                    isFavorite = isFavorite(clothItem.id),
                    onFavoriteClick = { onFavoriteClick(clothItem.id) },
                    onAddToCart = { onAddToCart(clothItem.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailsScreen(
    item: ClothItem,
    related: List<ClothItem>,
    onBack: () -> Unit,
    onSelectRelated: (ClothItem) -> Unit,
    onAddToCart: () -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(item.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Image(
                painter = rememberAsyncImagePainter(item.imageUrl),
                contentDescription = item.name,
                modifier = Modifier.fillMaxWidth().height(220.dp),
                alignment = Alignment.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = item.name, style = MaterialTheme.typography.titleLarge)
            Text(text = "$${item.price}", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "Size: ${item.size}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = item.description, style = MaterialTheme.typography.bodySmall)
            if (!item.available) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Out of Stock", color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onAddToCart) {
                    Text("Add to Cart")
                }
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedButton(onClick = onToggleFavorite) {
                    Text(if (isFavorite) "Remove Favorite" else "Add Favorite")
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Quick contact for product inquiries
            QuickContactButtons()
            
            Spacer(modifier = Modifier.height(16.dp))
            if (related.isNotEmpty()) {
                Text("Related items", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                val loopCount = Int.MAX_VALUE
                val size = related.size
                val base = loopCount / 2
                val startIndex = if (size > 0) base - (base % max(size, 1)) else 0
                val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
                LaunchedEffect(size) {
                    if (size > 1) {
                        while (true) {
                            kotlinx.coroutines.delay(2200)
                            val nextIndex = listState.firstVisibleItemIndex + 1
                            listState.animateScrollToItem(nextIndex)
                        }
                    }
                }
                Box(modifier = Modifier.padding(bottom = 80.dp)) {
                    LazyRow(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                    items(loopCount) { idx ->
                        val rel = related[idx % size]
                        Card(
                            modifier = Modifier
                                .width(160.dp)
                                .height(200.dp)
                                .clickable { onSelectRelated(rel) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = rememberAsyncImagePainter(rel.imageUrl),
                                    contentDescription = rel.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                )
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(rel.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                                    Text("$${rel.price}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: ClothViewModel,
    authViewModel: com.example.clothshopping.ui.AuthViewModel,
    isAuthenticated: Boolean,
    onItemClick: (com.example.clothshopping.data.ClothItem) -> Unit,
    onSignOut: () -> Unit,
    onAuthRequired: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val clothes by viewModel.filteredClothes.collectAsState()
    val allClothes by viewModel.allClothes.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val favoritesCount = viewModel.favoriteClothes.collectAsState().value.size
    var selectedCategoryScreen by remember { mutableStateOf<ClothCategory?>(null) }
    var showCategoryItems by remember { mutableStateOf(false) }
    var selectedItemHome by remember { mutableStateOf<ClothItem?>(null) }
    var selectedItemFav by remember { mutableStateOf<ClothItem?>(null) }
    var showAuthDialog by remember { mutableStateOf(false) }
    var authDialogMessage by remember { mutableStateOf("") }
    
    // Handle tab selection with auth check
    fun handleTabSelection(tabIndex: Int) {
        if (!isAuthenticated && (tabIndex == 1 || tabIndex == 4)) {
            // Show auth dialog for favorites (1) or profile (4)
            authDialogMessage = when (tabIndex) {
                1 -> "Please sign in or sign up to access your favorites."
                4 -> "Please sign in or sign up to access your profile."
                else -> ""
            }
            showAuthDialog = true
            // Don't change tab, keep current tab
        } else {
            selectedTab = tabIndex
        }
    }

    // Auth dialog
    if (showAuthDialog) {
        AlertDialog(
            onDismissRequest = { showAuthDialog = false },
            title = { Text("Authentication Required") },
            text = { Text(authDialogMessage) },
            confirmButton = {
                Button(
                    onClick = {
                        showAuthDialog = false
                        onAuthRequired()
                    }
                ) {
                    Text("Sign In / Sign Up")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAuthDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    Scaffold(
        bottomBar = {
            BottomNavBar(selectedIndex = selectedTab, onItemSelected = { handleTabSelection(it) }, favoritesCount = favoritesCount)
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> {
                when {
                    selectedItemHome != null -> {
                        val item = selectedItemHome!!
                        val related = allClothes.filter { it.category == item.category && it.id != item.id }
                        ItemDetailsScreen(
                            item = item,
                            related = related,
                            onBack = { selectedItemHome = null },
                            onSelectRelated = { selectedItemHome = it },
                            onAddToCart = { viewModel.addToCart(item.id) },
                            isFavorite = viewModel.isFavorite(item.id),
                            onToggleFavorite = {
                                if (!isAuthenticated) {
                                    authDialogMessage = "Please sign in or sign up to add items to favorites."
                                    showAuthDialog = true
                                } else {
                                    if (viewModel.isFavorite(item.id)) viewModel.removeFromFavorites(item.id) else viewModel.addToFavorites(item.id)
                                }
                            }
                        )
                    }
                    showCategoryItems -> {
                        val items = if (selectedCategoryScreen == null) allClothes else allClothes.filter { it.category == selectedCategoryScreen }
                        CategoryItemsScreen(
                            category = selectedCategoryScreen,
                            items = items,
                            onBack = { showCategoryItems = false },
                            onItemClick = { selectedItemHome = it },
                            isFavorite = { viewModel.isFavorite(it) },
                            onFavoriteClick = {
                                if (!isAuthenticated) {
                                    authDialogMessage = "Please sign in or sign up to add items to favorites."
                                    showAuthDialog = true
                                } else {
                                    if (viewModel.isFavorite(it)) viewModel.removeFromFavorites(it) else viewModel.addToFavorites(it)
                                }
                            },
                            onAddToCart = { viewModel.addToCart(it) }
                        )
                    }
                    else -> {
                        val gridState = rememberLazyGridState()
                        val coroutineScope = rememberCoroutineScope()
                        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            CategorySelector(
                                selectedCategory = selectedCategory,
                                onCategorySelected = {
                                    selectedCategoryScreen = it
                                    showCategoryItems = true
                                },
                                allClothItems = clothes,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .padding(top = 30.dp)
                            )
                            Box(modifier = Modifier.fillMaxSize()) {
                                when {
                                    isLoading -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                    error != null -> {
                                        Text(
                                            text = error ?: "Unknown error occurred",
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .padding(16.dp)
                                        )
                                    }
                                    clothes.isEmpty() -> {
                                        Text(
                                            text = if (selectedCategory != null)
                                                "No items found in ${selectedCategory?.displayName} category"
                                            else
                                                "No items found",
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .padding(16.dp)
                                        )
                                    }
                                    else -> {
                                        LazyVerticalGrid(
                                            state = gridState,
                                            columns = GridCells.Fixed(2),
                                            contentPadding = PaddingValues(8.dp),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(clothes) { clothItem ->
                                                ClothItemCard(
                                                    clothItem = clothItem,
                                                    onItemClick = { selectedItemHome = clothItem },
                                                    modifier = Modifier.padding(4.dp),
                                                    isFavorite = viewModel.isFavorite(clothItem.id),
                                                    onFavoriteClick = {
                                                        if (!isAuthenticated) {
                                                            authDialogMessage = "Please sign in or sign up to add items to favorites."
                                                            showAuthDialog = true
                                                        } else {
                                                            if (viewModel.isFavorite(clothItem.id)) viewModel.removeFromFavorites(clothItem.id)
                                                            else viewModel.addToFavorites(clothItem.id)
                                                        }
                                                    },
                                                    onAddToCart = { viewModel.addToCart(clothItem.id) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                if (selectedItemFav != null) {
                    val item = selectedItemFav!!
                    val related = allClothes.filter { it.category == item.category && it.id != item.id }
                    ItemDetailsScreen(
                        item = item,
                        related = related,
                        onBack = { selectedItemFav = null },
                        onSelectRelated = { selectedItemFav = it },
                        onAddToCart = { viewModel.addToCart(item.id) },
                        isFavorite = viewModel.isFavorite(item.id),
                        onToggleFavorite = {
                            if (viewModel.isFavorite(item.id)) viewModel.removeFromFavorites(item.id) else viewModel.addToFavorites(item.id)
                        }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        FavoriteScreen(viewModel = viewModel, onItemClick = { selectedItemFav = it })
                    }
                }
            }
            2 -> Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) { 
                CartScreen(
                    viewModel = viewModel, 
                    isAuthenticated = isAuthenticated,
                    onAuthRequired = {
                        authDialogMessage = "Please sign in or sign up to proceed with checkout."
                        showAuthDialog = true
                    }
                ) 
            }
            3 -> Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) { SupportScreen() }
            4 -> Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) { ProfileTabContent(viewModel = viewModel, onSignOut = onSignOut) }
        }
    }
} 