package com.example.booklibrary.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class AuthRepository {
    
    private val auth = FirebaseAuth.getInstance()
    
    fun getCurrentUser(): FirebaseUser? = auth.currentUser
    
    suspend fun signUp(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.failure(Exception("User creation failed: No user returned"))
            Result.success(user)
        } catch (e: Exception) {
            // Better error messages for common Firebase Auth errors
            val errorMsg = when {
                e.message?.contains("email-already-in-use", ignoreCase = true) == true -> 
                    "This email is already registered. Please sign in instead."
                e.message?.contains("invalid-email", ignoreCase = true) == true -> 
                    "Invalid email format. Please check your email address."
                e.message?.contains("weak-password", ignoreCase = true) == true -> 
                    "Password is too weak. Please use a stronger password."
                e.message?.contains("network", ignoreCase = true) == true -> 
                    "Network error. Please check your internet connection."
                else -> "Sign up failed: ${e.message ?: "Unknown error"}"
            }
            Result.failure(Exception(errorMsg))
        }
    }
    
    suspend fun signIn(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.failure(Exception("Sign in failed: No user returned"))
            Result.success(user)
        } catch (e: Exception) {
            // Better error messages for common Firebase Auth errors
            val errorMsg = when {
                e.message?.contains("user-not-found", ignoreCase = true) == true -> 
                    "No account found with this email. Please sign up first."
                e.message?.contains("wrong-password", ignoreCase = true) == true -> 
                    "Incorrect password. Please try again."
                e.message?.contains("invalid-email", ignoreCase = true) == true -> 
                    "Invalid email format. Please check your email address."
                e.message?.contains("user-disabled", ignoreCase = true) == true -> 
                    "This account has been disabled. Please contact support."
                e.message?.contains("network", ignoreCase = true) == true -> 
                    "Network error. Please check your internet connection."
                else -> "Sign in failed: ${e.message ?: "Unknown error"}"
            }
            Result.failure(Exception(errorMsg))
        }
    }
    
    fun signOut() {
        auth.signOut()
    }
    
    fun isUserLoggedIn(): Boolean = auth.currentUser != null
}

