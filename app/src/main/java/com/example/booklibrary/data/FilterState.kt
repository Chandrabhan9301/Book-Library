package com.example.booklibrary.data

data class FilterState(
    val category: String? = null,
    val language: String? = null,
    val author: String? = null,
    val publisher: String? = null,
    val minYear: Int? = null,
    val maxYear: Int? = null,
    val bookFormat: String? = null,
    val availability: String? = null,
    val minRating: Float? = null,
    val searchQuery: String = ""
) {
    fun hasActiveFilters(): Boolean {
        return category != null ||
                language != null ||
                author != null ||
                publisher != null ||
                minYear != null ||
                maxYear != null ||
                bookFormat != null ||
                availability != null ||
                minRating != null ||
                searchQuery.isNotBlank()
    }
    
    fun clearFilters(): FilterState {
        return FilterState()
    }
}

object BookCategories {
    val categories = listOf(
        "All Categories",
        "Fiction",
        "Non-fiction",
        "Science",
        "History",
        "Romance",
        "Mystery",
        "Thriller",
        "Biography",
        "Fantasy",
        "Horror",
        "Adventure",
        "Philosophy",
        "Self-help",
        "Technology",
        "Business",
        "Education",
        "Religion",
        "Poetry",
        "Drama",
        "Comedy",
        "Other"
    )
}

object BookLanguages {
    val languages = listOf(
        "All Languages",
        "English",
        "Hindi",
        "Marathi",
        "Tamil",
        "Telugu",
        "Bengali",
        "Gujarati",
        "Kannada",
        "Malayalam",
        "Punjabi",
        "Urdu",
        "Sanskrit",
        "Other"
    )
}

object BookFormats {
    val formats = listOf(
        "All Formats",
        "eBook",
        "Audiobook",
        "PDF",
        "Printed Copy",
        "Hardcover",
        "Paperback",
        "Digital",
        "Other"
    )
}

object AvailabilityStatus {
    val statuses = listOf(
        "All",
        "Available",
        "Issued",
        "Reserved"
    )
}

