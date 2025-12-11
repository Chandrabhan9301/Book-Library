package com.example.booklibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.booklibrary.navigation.AppNavigation
import com.example.booklibrary.navigation.Screen
import com.example.booklibrary.ui.theme.BookLibraryTheme
import com.example.booklibrary.viewmodel.AuthViewModel
import com.example.booklibrary.viewmodel.BookViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge and configure status bar
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()
        
        // Set status bar color to transparent
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        // Status bar icons color will be set based on theme in BookLibraryTheme
        
        setContent {
            BookLibraryTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = viewModel()
                    val bookViewModel: BookViewModel = viewModel()
                    
                    AppWithBackHandler(
                        navController = navController,
                        authViewModel = authViewModel,
                        bookViewModel = bookViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun AppWithBackHandler(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    bookViewModel: BookViewModel
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    var showExitDialog by remember { mutableStateOf(false) }
    
    val currentRoute = backStackEntry?.destination?.route
    
    // Handle back button press - only show exit dialog when on BookList screen
    BackHandler(enabled = currentRoute == Screen.BookList.route) {
        showExitDialog = true
    }
    
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit App") },
            text = { Text("Are you sure you want to exit the app?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        android.os.Process.killProcess(android.os.Process.myPid())
                    }
                ) {
                    Text(
                        "Exit",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    AppNavigation(
        navController = navController,
        authViewModel = authViewModel,
        bookViewModel = bookViewModel
    )
}