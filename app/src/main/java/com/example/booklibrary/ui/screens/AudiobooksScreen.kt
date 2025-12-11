package com.example.booklibrary.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.booklibrary.data.Book
import com.example.booklibrary.repository.AuthRepository
import com.example.booklibrary.ui.components.NavigationDrawerContent
import com.example.booklibrary.viewmodel.BookViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudiobooksScreen(
    onNavigate: (String) -> Unit,
    onAddAudiobook: () -> Unit,
    currentRoute: String?,
    bookViewModel: BookViewModel? = null
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var isSearchBarVisible by remember { mutableStateOf(false) }
    
    val uiState = if (bookViewModel != null) {
        bookViewModel.uiState.collectAsState().value
    } else {
        com.example.booklibrary.viewmodel.BookUiState()
    }
    
    val snackbarHostState = remember { SnackbarHostState() }
    var hasStartedDownloading by remember { mutableStateOf(false) }
    
    val authRepository = remember { com.example.booklibrary.repository.AuthRepository() }
    var hasAutoSeeded by remember { mutableStateOf(false) }
    
    // Load books when screen appears
    LaunchedEffect(Unit) {
        bookViewModel?.loadBooks()
        bookViewModel?.loadStoreBooks() // Also load store books to check for download
    }
    
    // Show success/error messages for downloads
    LaunchedEffect(uiState.isDownloading) {
        if (uiState.isDownloading) {
            hasStartedDownloading = true
        } else if (hasStartedDownloading && !uiState.isDownloading) {
            if (uiState.errorMessage == null) {
                snackbarHostState.showSnackbar(
                    message = "Audiobook downloaded to your library!",
                    duration = SnackbarDuration.Short
                )
                bookViewModel?.loadBooks() // Reload user's library
            } else {
                snackbarHostState.showSnackbar(
                    message = uiState.errorMessage ?: "Download failed",
                    duration = SnackbarDuration.Short
                )
            }
            hasStartedDownloading = false
        }
    }
    
    // Filter only audiobooks - exclude Audiobook format from regular books
    val audiobooks = remember(uiState.books, searchQuery) {
        val allAudiobooks = uiState.books.filter { 
            it.bookFormat == "Audiobook" || it.bookFormat.contains("Audio", ignoreCase = true)
        }
        
        // Apply search filter if search query exists
        if (searchQuery.isNotBlank()) {
            allAudiobooks.filter { 
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.author.contains(searchQuery, ignoreCase = true)
            }
        } else {
            allAudiobooks
        }
    }
    
    // Auto-seed fake data if no audiobooks exist (only once per session)
    LaunchedEffect(audiobooks.isEmpty(), uiState.isLoading, hasAutoSeeded) {
        if (!uiState.isLoading && 
            audiobooks.isEmpty() && 
            !hasAutoSeeded &&
            bookViewModel != null &&
            authRepository.getCurrentUser() != null) {
            // Auto-seed fake data for first-time users
            hasAutoSeeded = true
            bookViewModel.seedFakeData()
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
                    AudioSearchBar(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { newQuery -> searchQuery = newQuery },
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
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text("Audiobooks", style = MaterialTheme.typography.titleLarge)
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
                    (audiobooks.isEmpty() && !uiState.isLoading) -> {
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
                                    text = "No audiobooks yet",
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Text(
                                    text = "No audiobooks in your library yet",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(audiobooks) { audiobook ->
                                AudiobookItem(
                                    book = audiobook,
                                    onEdit = {
                                        onNavigate("edit_book/${audiobook.id}")
                                    },
                                    onDelete = {
                                        bookViewModel?.deleteBook(audiobook.id)
                                    },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudiobookItem(
    book: Book,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    bookViewModel: BookViewModel? = null,
    userBooks: List<Book> = emptyList(),
    storeBooks: List<Book> = emptyList()
) {
    val context = LocalContext.current
    var showDetailsDialog by remember { mutableStateOf(false) }
    
    val authRepository = remember { AuthRepository() }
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
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = { showDetailsDialog = true }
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "By ${book.author}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Audio Download Button
                if (book.audioUrl.isNotBlank()) {
                    AssistChip(
                        onClick = { openUrl(book.audioUrl) },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("Play Audio", style = MaterialTheme.typography.labelSmall)
                            }
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
            
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Audio Play Button
                if (book.audioUrl.isNotBlank()) {
                    IconButton(onClick = { openUrl(book.audioUrl) }) {
                        Icon(
                            Icons.Default.VolumeUp,
                            contentDescription = "Play Audio",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
    
    // Audiobook Details Dialog with Download Option
    if (showDetailsDialog) {
        val currentUiState = bookViewModel?.uiState?.value
        AudiobookDetailsDialog(
            book = book,
            isFromStore = isFromStore,
            isInLibrary = isInLibrary,
            isDownloading = currentUiState?.isDownloading ?: false,
            onDismiss = { showDetailsDialog = false },
            onDownload = {
                if (isFromStore && !isInLibrary) {
                    bookViewModel?.downloadBookToLibrary(book)
                    showDetailsDialog = false // Close dialog after download
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudiobookDetailsDialog(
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
                
                // Audiobook Info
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
                
                // Audio Link
                if (book.audioUrl.isNotBlank()) {
                    Divider()
                    Text("Audio File:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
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
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Download Button (show for all audiobooks that are not in user's library)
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

@Composable
fun AudioSearchBar(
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
            placeholder = { Text("Search audiobooks by name, author...") },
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
