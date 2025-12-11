package com.example.booklibrary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booklibrary.data.Book
import com.example.booklibrary.data.FilterState
import com.example.booklibrary.repository.BookRepository
import com.example.booklibrary.utils.DemoDataSeeder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BookUiState(
    val books: List<Book> = emptyList(),
    val filteredBooks: List<Book> = emptyList(),
    val storeBooks: List<Book> = emptyList(), // All books from store
    val isLoading: Boolean = false,
    val isLoadingStore: Boolean = false,
    val errorMessage: String? = null,
    val isAdding: Boolean = false,
    val isUpdating: Boolean = false,
    val isDeleting: Boolean = false,
    val isDownloading: Boolean = false,
    val filterState: FilterState = FilterState()
)

class BookViewModel : ViewModel() {
    
    private val repository = BookRepository()
    
    private val _uiState = MutableStateFlow(BookUiState())
    val uiState: StateFlow<BookUiState> = _uiState.asStateFlow()
    
    fun loadBooks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val books = repository.getAllBooks()
                _uiState.value = _uiState.value.copy(
                    books = books,
                    filteredBooks = books, // Initialize filteredBooks with all books
                    isLoading = false
                )
                applyFilters() // Apply filters after loading
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to load books"
                )
            }
        }
    }
    
    fun setFilterState(filterState: FilterState) {
        _uiState.value = _uiState.value.copy(filterState = filterState)
        applyFilters()
    }
    
    fun clearFilters() {
        _uiState.value = _uiState.value.copy(filterState = FilterState())
        applyFilters()
    }
    
    private fun applyFilters() {
        val currentState = _uiState.value
        val books = currentState.books
        val filter = currentState.filterState
        
        // If no books, return empty list
        if (books.isEmpty()) {
            _uiState.value = currentState.copy(filteredBooks = emptyList())
            return
        }
        
        var filtered = books
        
        // Search query filter
        if (filter.searchQuery.isNotBlank()) {
            val query = filter.searchQuery.lowercase()
            filtered = filtered.filter {
                it.title.lowercase().contains(query) ||
                it.author.lowercase().contains(query) ||
                it.description.lowercase().contains(query)
            }
        }
        
        // Category filter
        filter.category?.takeIf { it.isNotBlank() && it != "All Categories" }?.let { category ->
            filtered = filtered.filter { it.category == category }
        }
        
        // Language filter
        filter.language?.takeIf { it.isNotBlank() && it != "All Languages" }?.let { language ->
            filtered = filtered.filter { it.language == language }
        }
        
        // Author filter
        filter.author?.takeIf { it.isNotBlank() }?.let { author ->
            filtered = filtered.filter { it.author.lowercase().contains(author.lowercase()) }
        }
        
        // Publisher filter
        filter.publisher?.takeIf { it.isNotBlank() }?.let { publisher ->
            filtered = filtered.filter { it.publisher.lowercase().contains(publisher.lowercase()) }
        }
        
        // Year range filter
        filter.minYear?.let { minYear ->
            filtered = filtered.filter { it.yearOfPublication >= minYear }
        }
        filter.maxYear?.let { maxYear ->
            filtered = filtered.filter { it.yearOfPublication <= maxYear }
        }
        
        // Book format filter - EXCLUDE Audiobooks from regular books list
        filter.bookFormat?.takeIf { it.isNotBlank() && it != "All Formats" }?.let { format ->
            filtered = filtered.filter { it.bookFormat == format }
        }
        
        // Always exclude Audiobooks from regular books screen
        // (Audiobooks should only show in AudiobooksScreen)
        filtered = filtered.filter { 
            it.bookFormat != "Audiobook" && !it.bookFormat.contains("Audio", ignoreCase = true)
        }
        
        // Availability filter
        filter.availability?.takeIf { it.isNotBlank() && it != "All" }?.let { availability ->
            filtered = filtered.filter { it.availability == availability }
        }
        
        // Rating filter
        filter.minRating?.let { minRating ->
            filtered = filtered.filter { it.rating >= minRating }
        }
        
        // If no active filters, show all books (after excluding audiobooks)
        val finalFiltered = if (!filter.hasActiveFilters()) {
            books.filter { 
                it.bookFormat != "Audiobook" && !it.bookFormat.contains("Audio", ignoreCase = true)
            }
        } else {
            filtered
        }
        
        _uiState.value = currentState.copy(filteredBooks = finalFiltered)
    }
    
    fun addBook(book: Book) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAdding = true, errorMessage = null)
            val result = repository.addBook(book)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(isAdding = false)
                loadBooks() // This will also apply filters
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isAdding = false,
                    errorMessage = e.message ?: "Failed to add book"
                )
            }
        }
    }
    
    fun updateBook(book: Book) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdating = true, errorMessage = null)
            val result = repository.updateBook(book)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(isUpdating = false)
                loadBooks() // This will also apply filters
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isUpdating = false,
                    errorMessage = e.message ?: "Failed to update book"
                )
            }
        }
    }
    
    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDeleting = true, errorMessage = null)
            val result = repository.deleteBook(bookId)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(isDeleting = false)
                loadBooks() // This will also apply filters
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isDeleting = false,
                    errorMessage = e.message ?: "Failed to delete book"
                )
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    // Load all books from store (for Store screen)
    fun loadStoreBooks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingStore = true, errorMessage = null)
            try {
                val books = repository.getAllBooksFromStore()
                _uiState.value = _uiState.value.copy(
                    storeBooks = books,
                    isLoadingStore = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoadingStore = false,
                    errorMessage = e.message ?: "Failed to load store books"
                )
            }
        }
    }
    
    // Download book from store to user's library
    fun downloadBookToLibrary(book: Book) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDownloading = true, errorMessage = null)
            val result = repository.downloadBookToLibrary(book)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(isDownloading = false)
                loadBooks() // Reload user's library
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isDownloading = false,
                    errorMessage = e.message ?: "Failed to download book"
                )
            }
        }
    }
    
    // Seed fake data (for testing/demo purposes)
    fun seedFakeData() {
        viewModelScope.launch {
            val userId = repository.getCurrentUserId() ?: run {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "User not logged in"
                )
                return@launch
            }
            
            _uiState.value = _uiState.value.copy(isAdding = true, errorMessage = null)
            val result: Result<String> = DemoDataSeeder.seedFakeData(userId)
            result.onSuccess { message: String ->
                _uiState.value = _uiState.value.copy(
                    isAdding = false,
                    errorMessage = null
                )
                // Reload books after seeding
                loadBooks()
                loadStoreBooks()
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isAdding = false,
                    errorMessage = e.message ?: "Failed to seed fake data"
                )
            }
        }
    }
}

