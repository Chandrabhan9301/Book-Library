package com.example.booklibrary.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.util.Calendar
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Upload
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.data.*
import com.example.booklibrary.repository.StorageRepository
import com.example.booklibrary.viewmodel.BookViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBookScreen(
    book: Book? = null,
    onBack: () -> Unit,
    bookViewModel: BookViewModel,
    isAudiobookMode: Boolean = false
) {
    var title by remember(book, isAudiobookMode) { 
        mutableStateOf(book?.title ?: "") 
    }
    var author by remember(book) { mutableStateOf(book?.author ?: "") }
    var description by remember(book) { mutableStateOf(book?.description ?: "") }
    var category by remember(book) { mutableStateOf(book?.category ?: "") }
    var language by remember(book) { mutableStateOf(book?.language ?: "") }
    var publisher by remember(book) { mutableStateOf(book?.publisher ?: "") }
    var yearOfPublication by remember(book) { mutableStateOf(book?.yearOfPublication?.toString() ?: "") }
    var bookFormat by remember(book, isAudiobookMode) { 
        mutableStateOf(
            if (book != null) {
                book.bookFormat
            } else if (isAudiobookMode) {
                "Audiobook"
            } else {
                ""
            }
        ) 
    }
    var availability by remember(book) { mutableStateOf(book?.availability ?: "Available") }
    var rating by remember(book) { mutableStateOf(book?.rating?.toString() ?: "0") }
    var review by remember(book) { mutableStateOf(book?.review ?: "") }
    var pdfUrl by remember(book) { mutableStateOf(book?.pdfUrl ?: "") }
    var audioUrl by remember(book) { mutableStateOf(book?.audioUrl ?: "") }
    var coverImageUrl by remember(book) { mutableStateOf(book?.coverImageUrl ?: "") }
    var price by remember(book) { mutableStateOf(book?.price?.toString() ?: "0") }
    var isPopular by remember(book) { mutableStateOf(book?.isPopular ?: false) }
    var isBestseller by remember(book) { mutableStateOf(book?.isBestseller ?: false) }
    
    // Validation errors
    var yearError by remember { mutableStateOf<String?>(null) }
    var ratingError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    
    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAudioUri by remember { mutableStateOf<Uri?>(null) }
    var selectedCoverImageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploadingPdf by remember { mutableStateOf(false) }
    var isUploadingAudio by remember { mutableStateOf(false) }
    var isUploadingCoverImage by remember { mutableStateOf(false) }
    
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val storageRepository = remember { StorageRepository() }
    
    val uiState by bookViewModel.uiState.collectAsState()
    
    // PDF File Picker
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedPdfUri = it
            scope.launch {
                isUploadingPdf = true
                val result = storageRepository.uploadPdfFile(it)
                result.onSuccess { url ->
                    pdfUrl = url
                    isUploadingPdf = false
                }.onFailure { e ->
                    isUploadingPdf = false
                }
            }
        }
    }
    
    // Audio File Picker
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedAudioUri = it
            scope.launch {
                isUploadingAudio = true
                val result = storageRepository.uploadAudioFile(it)
                result.onSuccess { url ->
                    audioUrl = url
                    isUploadingAudio = false
                }.onFailure { e ->
                    isUploadingAudio = false
                }
            }
        }
    }
    
    // Cover Image Picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedCoverImageUri = it
            scope.launch {
                isUploadingCoverImage = true
                val result = storageRepository.uploadImageFile(it)
                result.onSuccess { url ->
                    coverImageUrl = url
                    isUploadingCoverImage = false
                }.onFailure { e ->
                    isUploadingCoverImage = false
                }
            }
        }
    }
    
    // Track if operation was started
    var hasStartedAdding by remember { mutableStateOf(false) }
    var hasStartedUpdating by remember { mutableStateOf(false) }
    
    LaunchedEffect(uiState.isAdding) {
        if (uiState.isAdding) {
            hasStartedAdding = true
        } else if (hasStartedAdding && !uiState.isAdding) {
            // Operation completed
            if (uiState.errorMessage == null) {
                // Success - navigate back
                onBack()
            }
            hasStartedAdding = false
        }
    }
    
    LaunchedEffect(uiState.isUpdating) {
        if (uiState.isUpdating) {
            hasStartedUpdating = true
        } else if (hasStartedUpdating && !uiState.isUpdating) {
            // Operation completed
            if (uiState.errorMessage == null) {
                // Success - navigate back
                onBack()
            }
            hasStartedUpdating = false
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        when {
                            book != null -> "Edit ${if (isAudiobookMode || book.bookFormat == "Audiobook") "Audiobook" else "Book"}"
                            isAudiobookMode -> "Add Audiobook"
                            else -> "Add Book"
                        }
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Basic Info
                Text("Basic Information", style = MaterialTheme.typography.titleMedium)
                
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !uiState.isAdding && !uiState.isUpdating
                )
                
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Author *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !uiState.isAdding && !uiState.isUpdating
                )
                
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp),
                    minLines = 3,
                    maxLines = 6,
                    enabled = !uiState.isAdding && !uiState.isUpdating
                )
                
                Divider()
                
                // Category
                Text("Category", style = MaterialTheme.typography.titleMedium)
                var expandedCategory by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedCategory,
                    onExpandedChange = { expandedCategory = !expandedCategory }
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = category.ifBlank { "Select Category" },
                        onValueChange = {},
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        enabled = !uiState.isAdding && !uiState.isUpdating
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        BookCategories.categories.drop(1).forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }
                
                // Language
                Text("Language", style = MaterialTheme.typography.titleMedium)
                var expandedLanguage by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedLanguage,
                    onExpandedChange = { expandedLanguage = !expandedLanguage }
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = language.ifBlank { "Select Language" },
                        onValueChange = {},
                        label = { Text("Language") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLanguage) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        enabled = !uiState.isAdding && !uiState.isUpdating
                    )
                    ExposedDropdownMenu(
                        expanded = expandedLanguage,
                        onDismissRequest = { expandedLanguage = false }
                    ) {
                        BookLanguages.languages.drop(1).forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang) },
                                onClick = {
                                    language = lang
                                    expandedLanguage = false
                                }
                            )
                        }
                    }
                }
                
                // Publisher
                OutlinedTextField(
                    value = publisher,
                    onValueChange = { publisher = it },
                    label = { Text("Publisher") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !uiState.isAdding && !uiState.isUpdating
                )
                
                // Year of Publication
                OutlinedTextField(
                    value = yearOfPublication,
                    onValueChange = { 
                        yearOfPublication = it.filter { it.isDigit() }
                        // Validate year
                        val year = yearOfPublication.toIntOrNull()
                        yearError = when {
                            yearOfPublication.isBlank() -> null
                            year == null -> "Please enter a valid year"
                        year < 1000 -> "Year should be after 1000"
                        year > Calendar.getInstance().get(Calendar.YEAR) + 1 -> 
                            "Year cannot be in the future"
                        else -> null
                        }
                    },
                    label = { Text("Year of Publication") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("e.g., 2023") },
                    enabled = !uiState.isAdding && !uiState.isUpdating,
                    isError = yearError != null,
                    supportingText = yearError?.let { { Text(it) } }
                )
                
                // Book Format
                Text("Book Format", style = MaterialTheme.typography.titleMedium)
                if (isAudiobookMode && book == null) {
                    // In audiobook mode for new books, show as read-only
                    OutlinedTextField(
                        readOnly = true,
                        value = "Audiobook",
                        onValueChange = {},
                        label = { Text("Format") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false
                    )
                } else {
                    // Allow selection for regular books or when editing
                    var expandedFormat by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expandedFormat,
                        onExpandedChange = { expandedFormat = !expandedFormat }
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = bookFormat.ifBlank { "Select Format" },
                            onValueChange = {},
                            label = { Text("Format") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFormat) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            enabled = !uiState.isAdding && !uiState.isUpdating
                        )
                        ExposedDropdownMenu(
                            expanded = expandedFormat,
                            onDismissRequest = { expandedFormat = false }
                        ) {
                            BookFormats.formats.drop(1).forEach { format ->
                                DropdownMenuItem(
                                    text = { Text(format) },
                                    onClick = {
                                        bookFormat = format
                                        expandedFormat = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                // Availability
                Text("Availability", style = MaterialTheme.typography.titleMedium)
                var expandedAvailability by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expandedAvailability,
                    onExpandedChange = { expandedAvailability = !expandedAvailability }
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = availability,
                        onValueChange = {},
                        label = { Text("Availability") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAvailability) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        enabled = !uiState.isAdding && !uiState.isUpdating
                    )
                    ExposedDropdownMenu(
                        expanded = expandedAvailability,
                        onDismissRequest = { expandedAvailability = false }
                    ) {
                        AvailabilityStatus.statuses.drop(1).forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status) },
                                onClick = {
                                    availability = status
                                    expandedAvailability = false
                                }
                            )
                        }
                    }
                }
                
                // Rating
                Text("Rating (0-5 stars)", style = MaterialTheme.typography.titleMedium)
                var ratingSlider by remember { mutableStateOf(rating.toFloatOrNull() ?: 0f) }
                Slider(
                    value = ratingSlider,
                    onValueChange = { 
                        ratingSlider = it
                        rating = it.toString()
                    },
                    valueRange = 0f..5f,
                    steps = 9,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isAdding && !uiState.isUpdating
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("0 ⭐", style = MaterialTheme.typography.bodySmall)
                    Text("${ratingSlider.toInt()} ⭐", style = MaterialTheme.typography.bodyMedium)
                    Text("5 ⭐", style = MaterialTheme.typography.bodySmall)
                }
                
                // Review
                OutlinedTextField(
                    value = review,
                    onValueChange = { review = it },
                    label = { Text("Review") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp),
                    minLines = 3,
                    maxLines = 6,
                    enabled = !uiState.isAdding && !uiState.isUpdating
                )
                
                Divider()
                
                // Book Cover Image
                Text("Book Cover Image", style = MaterialTheme.typography.titleMedium)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Cover Image",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (coverImageUrl.isNotBlank()) {
                                    Text(
                                        text = "✓ Image uploaded",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        text = "No image uploaded",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isUploadingCoverImage) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    if (coverImageUrl.isNotBlank()) {
                                        IconButton(
                                            onClick = {
                                                coverImageUrl = ""
                                                selectedCoverImageUri = null
                                            },
                                            enabled = !uiState.isAdding && !uiState.isUpdating
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Remove Image",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { imagePickerLauncher.launch("image/*") },
                                        enabled = !uiState.isAdding && !uiState.isUpdating && !isUploadingCoverImage
                                    ) {
                                        Icon(
                                            Icons.Default.Upload,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Upload Cover")
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Price
                OutlinedTextField(
                    value = price,
                    onValueChange = { 
                        price = it.filter { char -> char.isDigit() || char == '.' }
                        // Validate price
                        val priceValue = price.toDoubleOrNull()
                        priceError = when {
                            price.isBlank() -> null
                            priceValue == null -> "Please enter a valid price"
                            priceValue < 0 -> "Price cannot be negative"
                            else -> null
                        }
                    },
                    label = { Text("Price ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("e.g., 22.00") },
                    prefix = { Text("$") },
                    enabled = !uiState.isAdding && !uiState.isUpdating,
                    isError = priceError != null,
                    supportingText = priceError?.let { { Text(it) } }
                )
                
                // Popular and Bestseller Checkboxes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isPopular,
                            onCheckedChange = { isPopular = it },
                            enabled = !uiState.isAdding && !uiState.isUpdating
                        )
                        Text(
                            text = "Popular",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isBestseller,
                            onCheckedChange = { isBestseller = it },
                            enabled = !uiState.isAdding && !uiState.isUpdating
                        )
                        Text(
                            text = "Bestseller",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                
                Divider()
                
                // File Uploads
                Text("File Uploads", style = MaterialTheme.typography.titleMedium)
                
                // PDF Upload
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PDF File",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (pdfUrl.isNotBlank()) {
                                    Text(
                                        text = "✓ PDF uploaded",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        text = "No PDF uploaded",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isUploadingPdf) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    if (pdfUrl.isNotBlank()) {
                                        IconButton(
                                            onClick = {
                                                pdfUrl = ""
                                                selectedPdfUri = null
                                            },
                                            enabled = !uiState.isAdding && !uiState.isUpdating
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Remove PDF",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { pdfPickerLauncher.launch("application/pdf") },
                                        enabled = !uiState.isAdding && !uiState.isUpdating && !isUploadingPdf
                                    ) {
                                        Icon(
                                            Icons.Default.Upload,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Upload PDF")
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Audio Upload
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Audio File",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (audioUrl.isNotBlank()) {
                                    Text(
                                        text = "✓ Audio uploaded",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        text = "No audio uploaded",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isUploadingAudio) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    if (audioUrl.isNotBlank()) {
                                        IconButton(
                                            onClick = {
                                                audioUrl = ""
                                                selectedAudioUri = null
                                            },
                                            enabled = !uiState.isAdding && !uiState.isUpdating
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Remove Audio",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { audioPickerLauncher.launch("audio/*") },
                                        enabled = !uiState.isAdding && !uiState.isUpdating && !isUploadingAudio
                                    ) {
                                        Icon(
                                            Icons.Default.Upload,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Upload Audio")
                                    }
                                }
                            }
                        }
                    }
                }
                
                uiState.errorMessage?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            
            // Bottom Button
            Button(
                onClick = {
                    // Validate all fields before saving
                    val year = yearOfPublication.toIntOrNull()
                    val ratingValue = rating.toFloatOrNull() ?: 0f
                    val priceValue = price.toDoubleOrNull()
                    
                    // Set validation errors
                    yearError = when {
                        yearOfPublication.isBlank() -> null
                        year == null -> "Please enter a valid year"
                        year < 1000 -> "Year should be after 1000"
                        year > Calendar.getInstance().get(Calendar.YEAR) + 1 -> 
                            "Year cannot be in the future"
                        else -> null
                    }
                    
                    ratingError = when {
                        ratingValue < 0f || ratingValue > 5f -> "Rating must be between 0 and 5"
                        else -> null
                    }
                    
                    priceError = when {
                        price.isBlank() -> null
                        priceValue == null -> "Please enter a valid price"
                        priceValue < 0 -> "Price cannot be negative"
                        else -> null
                    }
                    
                    // Only proceed if no validation errors and required fields are filled
                    if (title.isBlank() || author.isBlank() || 
                        yearError != null || ratingError != null || priceError != null) {
                        return@Button
                    }
                    
                    val bookToSave = Book(
                        id = book?.id ?: "",
                        title = title.trim(),
                        author = author.trim(),
                        description = description.trim(),
                        category = category.trim(),
                        language = language.trim(),
                        publisher = publisher.trim(),
                        yearOfPublication = year ?: 0,
                        bookFormat = bookFormat.trim(),
                        availability = availability,
                        rating = ratingValue.coerceIn(0f, 5f),
                        review = review.trim(),
                        pdfUrl = pdfUrl,
                        audioUrl = audioUrl,
                        coverImageUrl = coverImageUrl,
                        price = priceValue ?: 0.0,
                        isPopular = isPopular,
                        isBestseller = isBestseller,
                        userId = book?.userId ?: "",
                        timestamp = book?.timestamp ?: System.currentTimeMillis()
                    )
                    
                    if (book == null) {
                        bookViewModel.addBook(bookToSave)
                    } else {
                        bookViewModel.updateBook(bookToSave)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                enabled = !uiState.isAdding && !uiState.isUpdating && 
                         title.isNotBlank() && author.isNotBlank() &&
                         yearError == null && ratingError == null && priceError == null
            ) {
                if (uiState.isAdding || uiState.isUpdating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (book == null) "Add Book" else "Update Book")
                }
            }
        }
    }
}

