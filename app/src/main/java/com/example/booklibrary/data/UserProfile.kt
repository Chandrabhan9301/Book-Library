package com.example.booklibrary.data

import com.google.firebase.firestore.DocumentId

data class UserProfile(
    @DocumentId
    val id: String = "",
    val userId: String = "", // Firebase Auth UID
    val fullName: String = "",
    val age: Int = 0,
    val gender: String = "", // Male, Female, Other
    val email: String = "",
    val photoUrl: String = "", // Profile photo URL from Firebase Storage
    val timestamp: Long = System.currentTimeMillis()
) {
    constructor() : this(
        id = "",
        userId = "",
        fullName = "",
        age = 0,
        gender = "",
        email = "",
        photoUrl = "",
        timestamp = 0
    )
}

