package com.example.booklibrary.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.booklibrary.data.Book
import com.example.booklibrary.repository.AuthRepository
import com.example.booklibrary.ui.components.NavigationDrawerContent
import com.example.booklibrary.viewmodel.BookViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(
    onNavigate: (String) -> Unit,
    currentRoute: String?,
    bookViewModel: BookViewModel? = null
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Books", "Audiobooks")
    
    val uiState = if (bookViewModel != null) {
        bookViewModel.uiState.collectAsState().value
    } else {
        com.example.booklibrary.viewmodel.BookUiState()
    }
    
    val authRepository = remember { AuthRepository() }
    val currentUserId = authRepository.getCurrentUser()?.uid
    
    // Load store books when screen appears
    LaunchedEffect(Unit) {
        bookViewModel?.loadStoreBooks()
        bookViewModel?.loadBooks() // Also load user's library to check downloaded books
    }
    
    val snackbarHostState = remember { SnackbarHostState() }
    var hasStartedDownloading by remember { mutableStateOf(false) }
    
    // Track download state and show success/error messages
    LaunchedEffect(uiState.isDownloading) {
        if (uiState.isDownloading) {
            hasStartedDownloading = true
        } else if (hasStartedDownloading && !uiState.isDownloading) {
            // Download completed
            if (uiState.errorMessage == null) {
                // Success
                snackbarHostState.showSnackbar(
                    message = "Book downloaded to your library!",
                    duration = SnackbarDuration.Short
                )
                bookViewModel?.loadStoreBooks()
                bookViewModel?.loadBooks()
            } else {
                // Error
                snackbarHostState.showSnackbar(
                    message = uiState.errorMessage ?: "Download failed",
                    duration = SnackbarDuration.Short
                )
            }
            hasStartedDownloading = false
        }
    }
    
    // Filter books and audiobooks (show all books including user's own)
    val storeBooks = remember(uiState.storeBooks) {
        uiState.storeBooks.filter { 
            it.bookFormat != "Audiobook" && !it.bookFormat.contains("Audio", ignoreCase = true)
        }
    }
    
    val storeAudiobooks = remember(uiState.storeBooks) {
        uiState.storeBooks.filter { 
            it.bookFormat == "Audiobook" || it.bookFormat.contains("Audio", ignoreCase = true)
        }
    }
    
    // Check if book is already in user's library
    fun isBookDownloaded(book: Book): Boolean {
        return uiState.books.any { 
            it.title == book.title && it.author == book.author 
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
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Text("Store", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Tabs for Books and Audiobooks
                TabRow(selectedTabIndex = selectedTabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = { Text(title) }
                        )
                    }
                }
                
                // Content based on selected tab
                when {
                    uiState.isLoadingStore -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    selectedTabIndex == 0 -> {
                        // Books Tab
                        if (storeBooks.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = "Books",
                                        modifier = Modifier.size(64.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "No books in store yet",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(storeBooks) { book ->
                                    StoreBookItem(
                                        book = book,
                                        isDownloaded = isBookDownloaded(book),
                                        onDownload = {
                                            bookViewModel?.downloadBookToLibrary(book)
                                        },
                                        onDelete = {
                                            bookViewModel?.deleteBook(book.id)
                                        },
                                        isDownloading = uiState.isDownloading,
                                        currentUserId = currentUserId
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        // Audiobooks Tab
                        if (storeAudiobooks.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = "Audiobooks",
                                        modifier = Modifier.size(64.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "No audiobooks in store yet",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(storeAudiobooks) { audiobook ->
                                    StoreBookItem(
                                        book = audiobook,
                                        isDownloaded = isBookDownloaded(audiobook),
                                        onDownload = {
                                            bookViewModel?.downloadBookToLibrary(audiobook)
                                        },
                                        onDelete = {
                                            bookViewModel?.deleteBook(audiobook.id)
                                        },
                                        isDownloading = uiState.isDownloading,
                                        currentUserId = currentUserId
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Snackbar for error messages
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreBookItem(
    book: Book,
    isDownloaded: Boolean,
    onDownload: () -> Unit,
    onDelete: () -> Unit,
    isDownloading: Boolean,
    currentUserId: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "By ${book.author}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (book.price > 0) {
                    Text(
                        text = "$${"%.2f".format(book.price)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (book.description.isNotEmpty()) {
                    Text(
                        text = book.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            
            // Action Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Delete Button (only show if book belongs to current user)
                if (book.userId == currentUserId) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                
                // Download Button
                if (isDownloaded) {
                    IconButton(onClick = {}) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Downloaded",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    IconButton(
                        onClick = onDownload,
                        enabled = !isDownloading
                    ) {
                        if (isDownloading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                Icons.Default.Download,
                                contentDescription = "Download",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

