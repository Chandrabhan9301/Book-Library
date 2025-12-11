package com.example.booklibrary.data

import com.google.firebase.firestore.DocumentId

data class Book(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val description: String = "",
    val category: String = "", // Fiction, Non-fiction, Science, History, Romance, Mystery, etc.
    val language: String = "", // English, Hindi, Marathi, Tamil, etc.
    val publisher: String = "",
    val yearOfPublication: Int = 0, // Year of publication
    val bookFormat: String = "", // eBook, Audiobook, PDF, Printed Copy, etc.
    val availability: String = "Available", // Available, Issued, Reserved
    val rating: Float = 0f, // Rating from 0.0 to 5.0
    val review: String = "",
    val pdfUrl: String = "", // PDF file URL from Firebase Storage
    val audioUrl: String = "", // Audio file URL from Firebase Storage
    val coverImageUrl: String = "", // Book cover image URL
    val price: Double = 0.0, // Book price
    val isPopular: Boolean = false, // Popular book flag
    val isBestseller: Boolean = false, // Bestseller book flag
    val userId: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    constructor() : this(
        id = "",
        title = "",
        author = "",
        description = "",
        category = "",
        language = "",
        publisher = "",
        yearOfPublication = 0,
        bookFormat = "",
        availability = "Available",
        rating = 0f,
        review = "",
        pdfUrl = "",
        audioUrl = "",
        coverImageUrl = "",
        price = 0.0,
        isPopular = false,
        isBestseller = false,
        userId = "",
        timestamp = 0
    )
}

