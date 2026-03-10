package com.example.clothshopping.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clothshopping.data.ClothCategory
import com.example.clothshopping.data.ClothItem
import com.example.clothshopping.data.ClothRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuth.AuthStateListener
import com.google.firebase.firestore.FirebaseFirestore

class ClothViewModel : ViewModel() {
    private val repository = ClothRepository()
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var authStateListener: AuthStateListener? = null

    private val _clothes = MutableStateFlow<List<ClothItem>>(emptyList())
    private val _selectedCategory = MutableStateFlow<ClothCategory?>(null)
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    // Favorite management
    private val _favoriteClothes = MutableStateFlow<Set<String>>(emptySet())
    val favoriteClothes: StateFlow<List<ClothItem>> = combine(_clothes, _favoriteClothes) { clothes, favIds ->
        clothes.filter { favIds.contains(it.id) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Cart management
    private val _cartItems = MutableStateFlow<Map<String, Int>>(emptyMap())
    val cartItems: StateFlow<List<Pair<ClothItem, Int>>> = combine(_clothes, _cartItems) { clothes, cartMap ->
        clothes.mapNotNull { item ->
            cartMap[item.id]?.let { qty -> item to qty }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Order history management
    data class OrderForm(
        val name: String,
        val phone: String,
        val street: String,
        val additionalInfo: String,
        val region: String,
        val city: String,
        val country: String
    )

    data class Order(
        val items: List<Pair<ClothItem, Int>>,
        val total: Double,
        val timestamp: Date,
        val form: OrderForm
    )
    private val _orderHistory = MutableStateFlow<List<Order>>(emptyList())
    val orderHistory: StateFlow<List<Order>> = _orderHistory

    val selectedCategory: StateFlow<ClothCategory?> = _selectedCategory
    val isLoading: StateFlow<Boolean> = _isLoading
    val error: StateFlow<String?> = _error
    val allClothes: StateFlow<List<ClothItem>> = _clothes

    val filteredClothes: StateFlow<List<ClothItem>> = combine(_clothes, _selectedCategory) { clothes, category ->
        when (category) {
            null -> clothes
            else -> clothes.filter { it.category == category }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        loadClothes()
        // Initial load if already signed in
        loadUserData()
        // Observe auth changes to keep per-user data in sync across logout/login
        authStateListener = AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user != null) {
                loadUserData()
            } else {
                clearUserData()
            }
        }
        auth.addAuthStateListener(authStateListener!!)
    }

    private fun loadClothes() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAllClothes()
                .catch { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
                .collect { clothesList ->
                    _clothes.value = clothesList
                    _isLoading.value = false
                }
        }
    }

    private fun loadUserData() {
        val uid = auth.currentUser?.uid ?: return
        // Save current local cart before loading server cart
        val localCart = getLocalCart()
        
        // Load favorites
        firestore.collection("users").document(uid).collection("data").document("favorites").get()
            .addOnSuccessListener { doc ->
                val favs = doc.get("ids") as? List<String>
                if (favs != null) _favoriteClothes.value = favs.toSet()
            }
        // Load cart and merge with local cart
        firestore.collection("users").document(uid).collection("data").document("cart").get()
            .addOnSuccessListener { doc ->
                val cartMap = doc.get("items") as? Map<String, Long>
                if (cartMap != null) {
                    val serverCart = cartMap.mapValues { it.value.toInt() }
                    // Merge local and server cart (local takes precedence for quantities)
                    val mergedCart = serverCart.toMutableMap()
                    localCart.forEach { (itemId, qty) ->
                        mergedCart[itemId] = (mergedCart[itemId] ?: 0) + qty
                    }
                    _cartItems.value = mergedCart
                    // Save merged cart back to server
                    if (mergedCart.isNotEmpty()) {
                        saveCartToFirestore()
                    }
                } else {
                    // No server cart, use local cart
                    if (localCart.isNotEmpty()) {
                        _cartItems.value = localCart
                        saveCartToFirestore()
                    }
                }
            }
    }

    private fun clearUserData() {
        _favoriteClothes.value = emptySet()
        _cartItems.value = emptyMap()
    }

    private fun saveFavoritesToFirestore() {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).collection("data").document("favorites")
            .set(mapOf("ids" to _favoriteClothes.value.toList()))
    }

    private fun saveCartToFirestore() {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).collection("data").document("cart")
            .set(mapOf("items" to _cartItems.value))
    }
    
    // Preserve cart data locally when not authenticated
    private fun getLocalCart(): Map<String, Int> {
        // For now, cart is stored in memory. In a real app, you might want to use SharedPreferences
        // to persist cart across app restarts for unauthenticated users
        return _cartItems.value
    }
    
    private fun setLocalCart(cart: Map<String, Int>) {
        _cartItems.value = cart
    }

    fun selectCategory(category: ClothCategory?) {
        _selectedCategory.value = category
    }

    fun addClothItem(clothItem: ClothItem) {
        viewModelScope.launch {
            try {
                repository.addClothItem(clothItem)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun updateClothItem(clothItem: ClothItem) {
        viewModelScope.launch {
            try {
                repository.updateClothItem(clothItem)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun deleteClothItem(clothId: String) {
        viewModelScope.launch {
            try {
                repository.deleteClothItem(clothId)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    // Favorite management
    fun isFavorite(clothId: String): Boolean = _favoriteClothes.value.contains(clothId)

    fun addToFavorites(clothId: String) {
        if (!_favoriteClothes.value.contains(clothId)) {
            _favoriteClothes.value = _favoriteClothes.value + clothId
            saveFavoritesToFirestore()
        }
    }

    fun removeFromFavorites(clothId: String) {
        _favoriteClothes.value = _favoriteClothes.value - clothId
        saveFavoritesToFirestore()
    }

    fun addToCart(clothId: String) {
        _cartItems.value = _cartItems.value.toMutableMap().apply {
            this[clothId] = (this[clothId] ?: 0) + 1
        }
        // Only save to Firestore if user is authenticated
        if (auth.currentUser != null) {
            saveCartToFirestore()
        }
    }

    fun removeFromCart(clothId: String) {
        _cartItems.value = _cartItems.value.toMutableMap().apply {
            remove(clothId)
        }
        // Only save to Firestore if user is authenticated
        if (auth.currentUser != null) {
            saveCartToFirestore()
        }
    }

    fun updateCartQuantity(clothId: String, quantity: Int) {
        _cartItems.value = _cartItems.value.toMutableMap().apply {
            if (quantity > 0) this[clothId] = quantity else remove(clothId)
        }
        // Only save to Firestore if user is authenticated
        if (auth.currentUser != null) {
            saveCartToFirestore()
        }
    }

    fun clearCart() {
        _cartItems.value = emptyMap()
        // Only save to Firestore if user is authenticated
        if (auth.currentUser != null) {
            saveCartToFirestore()
        }
    }

    fun getCartTotal(): Double {
        val clothes = _clothes.value.associateBy { it.id }
        return _cartItems.value.entries.sumOf { (id, qty) ->
            (clothes[id]?.price ?: 0.0) * qty
        }
    }

    fun addOrder(items: List<Pair<ClothItem, Int>>, total: Double, form: OrderForm) {
        val newOrder = Order(items, total, Date(), form)
        _orderHistory.value = _orderHistory.value + newOrder
    }

    override fun onCleared() {
        super.onCleared()
        authStateListener?.let { auth.removeAuthStateListener(it) }
    }
} 