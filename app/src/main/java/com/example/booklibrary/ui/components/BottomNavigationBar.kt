package com.example.booklibrary.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val shortTitle: String = title,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", "Home", "Home", Icons.Default.Home)
    object Books : BottomNavItem("book_list", "Books", "Books", Icons.Default.MenuBook)
    object Audiobooks : BottomNavItem("audiobooks", "Audiobooks", "Audio", Icons.Default.MusicNote)
    object Store : BottomNavItem("store", "Store", "Store", Icons.Default.ShoppingCart)
    object Profile : BottomNavItem("profile", "Profile", "Profile", Icons.Default.Person)
}

@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onItemClick: (String) -> Unit
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Books,
        BottomNavItem.Audiobooks,
        BottomNavItem.Store,
        BottomNavItem.Profile
    )
    
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { 
                    Text(
                        text = item.shortTitle,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    ) 
                },
                selected = currentRoute == item.route,
                onClick = { onItemClick(item.route) }
            )
        }
    }
}

