package com.example.booklibrary.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import com.example.booklibrary.data.Book
import com.example.booklibrary.ui.components.NavigationDrawerContent
import com.example.booklibrary.viewmodel.AuthViewModel
import com.example.booklibrary.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookListScreen(
    onAddBook: () -> Unit,
    onEditBook: (Book) -> Unit,
    onSignOut: () -> Unit,
    onFilterClick: () -> Unit,
    onNavigate: (String) -> Unit,
    currentRoute: String?,
    bookViewModel: BookViewModel,
    authViewModel: AuthViewModel,
    filterType: String? = null // "popular" or "bestseller"
) {
    val uiState by bookViewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var isSearchBarVisible by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var hasStartedDownloading by remember { mutableStateOf(false) }
    
    // Show success/error messages for downloads
    LaunchedEffect(uiState.isDownloading) {
        if (uiState.isDownloading) {
            hasStartedDownloading = true
        } else if (hasStartedDownloading && !uiState.isDownloading) {
            if (uiState.errorMessage == null) {
                snackbarHostState.showSnackbar(
                    message = "Book downloaded to your library!",
                    duration = SnackbarDuration.Short
                )
                bookViewModel.loadBooks() // Reload user's library
            } else {
                snackbarHostState.showSnackbar(
                    message = uiState.errorMessage ?: "Download failed",
                    duration = SnackbarDuration.Short
                )
            }
            hasStartedDownloading = false
        }
    }
    
    // Apply filter based on filterType
    LaunchedEffect(filterType, uiState.books) {
        when (filterType) {
            "popular" -> {
                val popularBooks = uiState.books.filter { it.isPopular }
                // You can update filter state or create a new state
            }
            "bestseller" -> {
                val bestsellerBooks = uiState.books.filter { it.isBestseller }
                // You can update filter state or create a new state
            }
        }
    }
    
    // Filter books based on filterType
    // Exclude audiobooks from regular books screen
    val regularBooks = remember(uiState.books) {
        uiState.books.filter { 
            it.bookFormat != "Audiobook" && !it.bookFormat.contains("Audio", ignoreCase = true)
        }
    }
    
    var hasAutoSeeded by remember { mutableStateOf(false) }
    
    // Load books when screen appears
    LaunchedEffect(Unit) {
        bookViewModel.loadBooks()
        bookViewModel.loadStoreBooks() // Also load store books to check for download
    }
    
    // Auto-seed fake data if no books exist (only once per session)
    LaunchedEffect(regularBooks.isEmpty(), uiState.isLoading, hasAutoSeeded) {
        if (!uiState.isLoading && 
            regularBooks.isEmpty() && 
            !hasAutoSeeded &&
            authViewModel.getCurrentUser() != null) {
            // Auto-seed fake data for first-time users
            hasAutoSeeded = true
            bookViewModel.seedFakeData()
        }
    }
    
    val displayBooks = remember(uiState.filteredBooks, regularBooks, filterType, uiState.filterState) {
        when (filterType) {
            "popular" -> regularBooks.filter { it.isPopular }
            "bestseller" -> regularBooks.filter { it.isBestseller }
            else -> {
                // If no active filters and filteredBooks is empty but books exist, show all regular books
                if (uiState.filteredBooks.isEmpty() && regularBooks.isNotEmpty() && !uiState.filterState.hasActiveFilters()) {
                    regularBooks
                } else {
                    uiState.filteredBooks
                }
            }
        }
    }
    
    // Update search query in filter state
    LaunchedEffect(searchQuery) {
        val currentFilter = uiState.filterState
        val updatedFilter = currentFilter.copy(searchQuery = searchQuery)
        bookViewModel.setFilterState(updatedFilter)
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
                    SearchBar(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        onClose = { 
                            isSearchBarVisible = false
                            searchQuery = ""
                        }
                    )
                } else {
                        TopAppBar(
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "Menu"
                                    )
                                }
                            },
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("📚", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        when (filterType) {
                                            "popular" -> "Popular Now"
                                            "bestseller" -> "Bestsellers"
                                            else -> "Book Library"
                                        },
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            },
                        actions = {
                            IconButton(onClick = { onNavigate("store") }) {
                                Icon(Icons.Default.Download, contentDescription = "Download Books")
                            }
                            IconButton(onClick = { isSearchBarVisible = true }) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                            IconButton(onClick = onFilterClick) {
                                Icon(Icons.Default.FilterList, contentDescription = "Filter")
                            }
                        }
                    )
                }
            }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                (displayBooks.isEmpty() && regularBooks.isEmpty() && !uiState.isLoading) -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = when (filterType) {
                                    "popular" -> "No popular books yet"
                                    "bestseller" -> "No bestseller books yet"
                                    else -> "No books yet"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            if (filterType == null && uiState.filterState.hasActiveFilters()) {
                                Text(
                                    text = "No books match your filters",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                TextButton(onClick = { bookViewModel.clearFilters() }) {
                                    Text("Clear Filters")
                                }
                            } else {
                                Text(
                                    text = "No books in your library yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                else -> {
                    Column {
                        // Show active filters count
                        if (filterType == null && uiState.filterState.hasActiveFilters()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Showing ${displayBooks.size} of ${regularBooks.size} books",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(onClick = { bookViewModel.clearFilters() }) {
                                    Text("Clear Filters")
                                }
                            }
                        } else if (filterType != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Showing ${displayBooks.size} ${filterType} books",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(displayBooks) { book ->
                                BookItem(
                                    book = book,
                                    onEdit = { onEditBook(book) },
                                    onDelete = { bookViewModel.deleteBook(book.id) },
                                    onViewDetails = { /* Will show details dialog */ },
                                    bookViewModel = bookViewModel,
                                    userBooks = uiState.books,
                                    storeBooks = uiState.storeBooks
                                )
                            }
                        }
                    }
                }
            }
            
            // Snackbar for messages
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(16.dp)
            )
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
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
fun BookItem(
    book: Book,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onViewDetails: () -> Unit = {},
    bookViewModel: BookViewModel? = null,
    userBooks: List<Book> = emptyList(),
    storeBooks: List<Book> = emptyList()
) {
    val context = LocalContext.current
    var showDetailsDialog by remember { mutableStateOf(false) }
    
    val authRepository = remember { com.example.booklibrary.repository.AuthRepository() }
    val currentUserId = authRepository.getCurrentUser()?.uid
    
    // Check if book is from store (not owned by current user)
    val isFromStore = book.userId != currentUserId
    
    // Check if book is already in user's library
    val isInLibrary = userBooks.any { 
        it.title == book.title && it.author == book.author 
    }
    
    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            // Handle error - URL might be invalid
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = { showDetailsDialog = true },
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Book Cover Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            ) {
                if (book.coverImageUrl.isNotBlank()) {
                    AsyncImage(
                        model = book.coverImageUrl,
                        contentDescription = book.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Placeholder if no image
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📚",
                            style = MaterialTheme.typography.displayLarge
                        )
                    }
                }
            }
            
            // Book Title and Rating
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Title and Rating in a Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    // Rating
                    if (book.rating > 0f) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${book.rating.toInt()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "⭐",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                
                // Author
                Text(
                    text = "By ${book.author}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Category and Language chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    if (book.category.isNotBlank()) {
                        AssistChip(
                            onClick = {},
                            label = { 
                                Text(
                                    book.category, 
                                    style = MaterialTheme.typography.labelSmall
                                ) 
                            }
                        )
                    }
                    if (book.language.isNotBlank()) {
                        AssistChip(
                            onClick = {},
                            label = { 
                                Text(
                                    book.language, 
                                    style = MaterialTheme.typography.labelSmall
                                ) 
                            }
                        )
                    }
                }
            }
        }
    }
    
    // Book Details Dialog with Download Option
    if (showDetailsDialog) {
        BookDetailsDialog(
            book = book,
            isFromStore = isFromStore,
            isInLibrary = isInLibrary,
            isDownloading = bookViewModel?.uiState?.value?.isDownloading ?: false,
            onDismiss = { showDetailsDialog = false },
            onDownload = {
                if (isFromStore && !isInLibrary) {
                    bookViewModel?.downloadBookToLibrary(book)
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsDialog(
    book: Book,
    isFromStore: Boolean,
    isInLibrary: Boolean,
    isDownloading: Boolean,
    onDismiss: () -> Unit,
    onDownload: () -> Unit
) {
    val context = LocalContext.current
    
    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            // Handle error
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "By ${book.author}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (book.description.isNotEmpty()) {
                    Text(
                        text = book.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Divider()
                }
                
                // Book Info
                if (book.category.isNotBlank()) {
                    Row {
                        Text("Category: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text(book.category, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (book.language.isNotBlank()) {
                    Row {
                        Text("Language: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text(book.language, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (book.publisher.isNotBlank()) {
                    Row {
                        Text("Publisher: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text(book.publisher, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (book.yearOfPublication > 0) {
                    Row {
                        Text("Year: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text(book.yearOfPublication.toString(), style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (book.rating > 0f) {
                    Row {
                        Text("Rating: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("${book.rating.toInt()} ⭐", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (book.price > 0) {
                    Row {
                        Text("Price: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("$${"%.2f".format(book.price)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                
                // PDF and Audio Links
                if (book.pdfUrl.isNotBlank() || book.audioUrl.isNotBlank()) {
                    Divider()
                    Text("Files:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    if (book.pdfUrl.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(20.dp))
                            TextButton(onClick = { openUrl(book.pdfUrl) }) {
                                Text("View/Download PDF")
                            }
                        }
                    }
                    if (book.audioUrl.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(20.dp))
                            TextButton(onClick = { openUrl(book.audioUrl) }) {
                                Text("Play/Download Audio")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Download Button (show for all books that are not in user's library)
                if (!isInLibrary) {
                    Button(
                        onClick = onDownload,
                        enabled = !isDownloading
                    ) {
                        if (isDownloading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Download")
                        }
                    }
                }
                
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        },
        dismissButton = null
    )
}

