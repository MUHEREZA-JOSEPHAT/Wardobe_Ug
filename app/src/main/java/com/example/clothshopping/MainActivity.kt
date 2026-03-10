package com.example.clothshopping

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.clothshopping.ui.AuthViewModel
import com.example.clothshopping.ui.ClothViewModel
import com.example.clothshopping.ui.ConfigViewModel
import com.example.clothshopping.ui.screens.AuthScreen
import com.example.clothshopping.ui.screens.HomeScreen
import com.example.clothshopping.ui.theme.ClothShoppingTheme
import androidx.compose.runtime.collectAsState
import com.example.clothshopping.ui.AuthState
import com.example.clothshopping.data.ClothItem

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClothShoppingTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val authViewModel = remember { AuthViewModel() }
                    val clothViewModel = remember { ClothViewModel() }
                    val configViewModel = remember { ConfigViewModel() } // Loads config automatically
                    
                    val authState by authViewModel.authState.collectAsState()
                    val isAuthenticated = authState is AuthState.Success
                    var userSkippedAuth by remember { mutableStateOf(false) }
                    var showAuthScreen by remember { mutableStateOf(true) }

                    LaunchedEffect(isAuthenticated) {
                        if (isAuthenticated) {
                            showAuthScreen = false
                            userSkippedAuth = false
                        }
                    }

                    if (showAuthScreen && !isAuthenticated) {
                        AuthScreen(
                            viewModel = authViewModel,
                            onAuthSuccess = { 
                                showAuthScreen = false
                            },
                            onSkip = {
                                userSkippedAuth = true
                                showAuthScreen = false
                            }
                        )
                    } else {
                        HomeScreen(
                            viewModel = clothViewModel,
                            authViewModel = authViewModel,
                            isAuthenticated = isAuthenticated,
                            onItemClick = { /* Handle item click */ },
                            onSignOut = {
                                authViewModel.signOut()
                                showAuthScreen = true
                                userSkippedAuth = false
                            },
                            onAuthRequired = {
                                userSkippedAuth = false
                                showAuthScreen = true
                            }
                        )
                    }
                }
            }
        }
    }
}