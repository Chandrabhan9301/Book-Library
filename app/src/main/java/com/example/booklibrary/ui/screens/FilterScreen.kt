package com.example.booklibrary.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    currentFilter: FilterState,
    onApplyFilters: (FilterState) -> Unit,
    onBack: () -> Unit
) {
    var filterState by remember { mutableStateOf(currentFilter) }
    val scrollState = rememberScrollState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filter Books") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            filterState = FilterState()
                            onApplyFilters(FilterState())
                        }
                    ) {
                        Text("Clear All")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Query
            OutlinedTextField(
                value = filterState.searchQuery,
                onValueChange = { filterState = filterState.copy(searchQuery = it) },
                label = { Text("Search (Title/Author/Description)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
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
                    value = filterState.category ?: "All Categories",
                    onValueChange = {},
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedCategory,
                    onDismissRequest = { expandedCategory = false }
                ) {
                    BookCategories.categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                filterState = filterState.copy(
                                    category = if (category == "All Categories") null else category
                                )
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
                    value = filterState.language ?: "All Languages",
                    onValueChange = {},
                    label = { Text("Language") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLanguage) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedLanguage,
                    onDismissRequest = { expandedLanguage = false }
                ) {
                    BookLanguages.languages.forEach { language ->
                        DropdownMenuItem(
                            text = { Text(language) },
                            onClick = {
                                filterState = filterState.copy(
                                    language = if (language == "All Languages") null else language
                                )
                                expandedLanguage = false
                            }
                        )
                    }
                }
            }
            
            // Author
            OutlinedTextField(
                value = filterState.author ?: "",
                onValueChange = { filterState = filterState.copy(author = it.takeIf { it.isNotBlank() }) },
                label = { Text("Author") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            // Publisher
            OutlinedTextField(
                value = filterState.publisher ?: "",
                onValueChange = { filterState = filterState.copy(publisher = it.takeIf { it.isNotBlank() }) },
                label = { Text("Publisher") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            // Year Range
            Text("Year of Publication", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = filterState.minYear?.toString() ?: "",
                    onValueChange = {
                        filterState = filterState.copy(minYear = it.toIntOrNull())
                    },
                    label = { Text("From Year") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("e.g., 2020") }
                )
                OutlinedTextField(
                    value = filterState.maxYear?.toString() ?: "",
                    onValueChange = {
                        filterState = filterState.copy(maxYear = it.toIntOrNull())
                    },
                    label = { Text("To Year") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("e.g., 2025") }
                )
            }
            
            // Book Format
            Text("Book Format", style = MaterialTheme.typography.titleMedium)
            var expandedFormat by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedFormat,
                onExpandedChange = { expandedFormat = !expandedFormat }
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = filterState.bookFormat ?: "All Formats",
                    onValueChange = {},
                    label = { Text("Format") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFormat) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedFormat,
                    onDismissRequest = { expandedFormat = false }
                ) {
                    BookFormats.formats.forEach { format ->
                        DropdownMenuItem(
                            text = { Text(format) },
                            onClick = {
                                filterState = filterState.copy(
                                    bookFormat = if (format == "All Formats") null else format
                                )
                                expandedFormat = false
                            }
                        )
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
                    value = filterState.availability ?: "All",
                    onValueChange = {},
                    label = { Text("Availability") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAvailability) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedAvailability,
                    onDismissRequest = { expandedAvailability = false }
                ) {
                    AvailabilityStatus.statuses.forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status) },
                            onClick = {
                                filterState = filterState.copy(
                                    availability = if (status == "All") null else status
                                )
                                expandedAvailability = false
                            }
                        )
                    }
                }
            }
            
            // Rating
            Text("Minimum Rating", style = MaterialTheme.typography.titleMedium)
            var ratingSlider by remember { mutableStateOf(filterState.minRating ?: 0f) }
            Slider(
                value = ratingSlider,
                onValueChange = { ratingSlider = it },
                valueRange = 0f..5f,
                steps = 9, // 0.5 increments
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("0 ⭐", style = MaterialTheme.typography.bodySmall)
                Text("${ratingSlider.toInt()} ⭐", style = MaterialTheme.typography.bodyMedium)
                Text("5 ⭐", style = MaterialTheme.typography.bodySmall)
            }
            LaunchedEffect(ratingSlider) {
                filterState = filterState.copy(
                    minRating = if (ratingSlider > 0f) ratingSlider else null
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Apply Button
            Button(
                onClick = {
                    onApplyFilters(filterState)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Apply Filters")
            }
        }
    }
}

