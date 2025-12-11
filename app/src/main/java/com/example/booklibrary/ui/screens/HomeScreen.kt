package com.example.booklibrary.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.booklibrary.data.Book
import com.example.booklibrary.ui.components.BookCard
import com.example.booklibrary.ui.components.NavigationDrawerContent
import com.example.booklibrary.ui.components.SectionHeader
import com.example.booklibrary.navigation.Screen
import com.example.booklibrary.viewmodel.BookViewModel
import com.example.booklibrary.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Search books by name, author...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search")
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true
        )
        TextButton(onClick = onClose) {
            Text("Cancel")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    currentRoute: String?,
    bookViewModel: BookViewModel? = null,
    authViewModel: AuthViewModel? = null
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var isSearchBarVisible by remember { mutableStateOf(false) }
    
    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            // Handle error - URL might be invalid
        }
    }
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavigationDrawerContent(
                currentRoute = currentRoute,
                onItemClick = { route ->
                    scope.launch { drawerState.close() }
                    onNavigate(route)
                },
                onClose = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            topBar = {
                if (isSearchBarVisible) {
                    HomeSearchBar(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { newQuery: String -> searchQuery = newQuery },
                        onClose = { 
                            isSearchBarVisible = false
                            searchQuery = ""
                        }
                    )
                } else {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("📚", style = MaterialTheme.typography.titleLarge)
                                Text("Book Library", style = MaterialTheme.typography.titleLarge)
                            }
                        },
                        actions = {
                            IconButton(onClick = { isSearchBarVisible = true }) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                        }
                    )
                }
            }
        ) { padding ->
            val uiState = if (bookViewModel != null) {
                bookViewModel.uiState.collectAsState().value
            } else {
                com.example.booklibrary.viewmodel.BookUiState()
            }
            
            var hasAutoSeeded by remember { mutableStateOf(false) }
            
            // Load books when screen appears
            LaunchedEffect(Unit) {
                bookViewModel?.loadBooks()
            }
            
            // Auto-seed fake data if no books exist (only once per session)
            LaunchedEffect(uiState.books.isEmpty(), uiState.isLoading, hasAutoSeeded) {
                if (!uiState.isLoading && 
                    uiState.books.isEmpty() && 
                    !hasAutoSeeded && 
                    bookViewModel != null &&
                    authViewModel?.getCurrentUser() != null) {
                    // Auto-seed fake data for first-time users
                    hasAutoSeeded = true
                    bookViewModel.seedFakeData()
                    // Wait a bit for seeding to complete, then reload
                    kotlinx.coroutines.delay(2000)
                    bookViewModel.loadBooks()
                }
            }
            
            // Get popular books - prioritize isPopular flag, but also include top-rated books
            val popularBooks = remember(uiState.books, searchQuery) {
                val regularBooks = uiState.books.filter { 
                    it.bookFormat != "Audiobook" && 
                    !it.bookFormat.contains("Audio", ignoreCase = true)
                }
                
                // Apply search filter if search query exists
                val filteredBooks = if (searchQuery.isNotBlank()) {
                    regularBooks.filter { 
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.author.contains(searchQuery, ignoreCase = true)
                    }
                } else {
                    regularBooks
                }
                
                val markedPopular = filteredBooks.filter { it.isPopular }
                
                // If we have marked popular books, use them (sorted by rating)
                // Otherwise, use top-rated books (rating >= 4.0) as fallback
                // If still empty, show any available books sorted by rating
                when {
                    markedPopular.isNotEmpty() -> {
                        markedPopular.sortedByDescending { it.rating }.take(10)
                    }
                    filteredBooks.any { it.rating >= 4.0f } -> {
                        filteredBooks
                            .filter { it.rating >= 4.0f }
                            .sortedByDescending { it.rating }
                            .take(10)
                    }
                    else -> {
                        // Show any books available, sorted by rating
                        filteredBooks.sortedByDescending { it.rating }.take(10)
                    }
                }
            }
            
            // Get bestseller books - prioritize isBestseller flag, but also include top-rated books
            val bestsellerBooks = remember(uiState.books, searchQuery) {
                val regularBooks = uiState.books.filter { 
                    it.bookFormat != "Audiobook" && 
                    !it.bookFormat.contains("Audio", ignoreCase = true)
                }
                
                // Apply search filter if search query exists
                val filteredBooks = if (searchQuery.isNotBlank()) {
                    regularBooks.filter { 
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.author.contains(searchQuery, ignoreCase = true)
                    }
                } else {
                    regularBooks
                }
                
                val markedBestseller = filteredBooks.filter { it.isBestseller }
                
                // If we have marked bestseller books, use them (sorted by rating)
                // Otherwise, use top-rated books (rating >= 4.5) as fallback
                // If still empty, show any available books sorted by rating
                when {
                    markedBestseller.isNotEmpty() -> {
                        markedBestseller.sortedByDescending { it.rating }.take(10)
                    }
                    filteredBooks.any { it.rating >= 4.5f } -> {
                        filteredBooks
                            .filter { it.rating >= 4.5f }
                            .sortedByDescending { it.rating }
                            .take(10)
                    }
                    else -> {
                        // Show any books available, sorted by rating
                        filteredBooks.sortedByDescending { it.rating }.take(10)
                    }
                }
            }
            
            // Get all regular books (exclude audiobooks)
            val allRegularBooks = remember(uiState.books, searchQuery) {
                val regularBooks = uiState.books.filter { 
                    it.bookFormat != "Audiobook" && !it.bookFormat.contains("Audio", ignoreCase = true)
                }
                
                // Apply search filter if search query exists
                if (searchQuery.isNotBlank()) {
                    regularBooks.filter { 
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.author.contains(searchQuery, ignoreCase = true)
                    }
                } else {
                    regularBooks
                }
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Popular Now Section
                SectionHeader(
                    title = "Popular Now",
                    onSeeAllClick = {
                        // Navigate to Popular Books list with filter
                        onNavigate(Screen.BookList.createRoute("popular"))
                    }
                )
                
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (popularBooks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No popular books yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(popularBooks) { book ->
                            BookCard(
                                book = book,
                                onClick = {
                                    // Open PDF if available, otherwise do nothing
                                    if (book.pdfUrl.isNotBlank()) {
                                        openUrl(book.pdfUrl)
                                    }
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Bestsellers Section
                SectionHeader(
                    title = "Bestsellers",
                    onSeeAllClick = {
                        // Navigate to Bestsellers list with filter
                        onNavigate(Screen.BookList.createRoute("bestseller"))
                    }
                )
                
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (bestsellerBooks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No bestseller books yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(bestsellerBooks) { book ->
                            BookCard(
                                book = book,
                                onClick = {
                                    // Open PDF if available, otherwise do nothing
                                    if (book.pdfUrl.isNotBlank()) {
                                        openUrl(book.pdfUrl)
                                    }
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // All Books Section
                SectionHeader(
                    title = "All Books",
                    onSeeAllClick = {
                        // Navigate to Books list
                        onNavigate(Screen.BookList.route)
                    }
                )
                
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (allRegularBooks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "📚",
                                style = MaterialTheme.typography.displayMedium
                            )
                            Text(
                                text = "No books yet",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Tap + button to add your first book",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    // Show all books in a vertical list
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.heightIn(max = 600.dp) // Limit height to allow scrolling
                    ) {
                        items(allRegularBooks.take(10)) { book -> // Show max 10 books on home
                            BookItem(
                                book = book,
                                onEdit = { /* Removed edit option */ },
                                onDelete = { /* Removed delete option */ },
                                onViewDetails = { /* Will show details dialog */ },
                                bookViewModel = bookViewModel,
                                userBooks = uiState.books,
                                storeBooks = uiState.storeBooks
                            )
                        }
                        
                        // Show "See All" button if more books exist
                        if (allRegularBooks.size > 10) {
                            item {
                                Button(
                                    onClick = { onNavigate(Screen.BookList.route) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                ) {
                                    Text("View All ${allRegularBooks.size} Books")
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

