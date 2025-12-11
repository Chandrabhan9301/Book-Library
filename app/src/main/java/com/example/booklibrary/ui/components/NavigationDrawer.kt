package com.example.booklibrary.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class DrawerItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun NavigationDrawerContent(
    currentRoute: String?,
    onItemClick: (String) -> Unit,
    onClose: () -> Unit
) {
    val drawerItems = listOf(
        DrawerItem("Home", Icons.Default.Home, "home"),
        DrawerItem("Books", Icons.Default.MenuBook, "book_list"),
        DrawerItem("Audiobooks", Icons.Default.MusicNote, "audiobooks"),
        DrawerItem("Store", Icons.Default.ShoppingCart, "store"),
        DrawerItem("Profile", Icons.Default.Person, "profile")
    )
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header with logo and app name
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "📚",
                    style = MaterialTheme.typography.displayMedium
                )
                Text(
                    text = "Book Library",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        // Drawer items with better contrast
        drawerItems.forEach { item ->
            val isSelected = currentRoute == item.route
            
            NavigationDrawerItem(
                icon = { 
                    Icon(
                        item.icon, 
                        contentDescription = item.title,
                        tint = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    ) 
                },
                label = { 
                    Text(
                        item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    ) 
                },
                selected = isSelected,
                onClick = {
                    onItemClick(item.route)
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 4.dp
                )
            )
        }
    }
}

