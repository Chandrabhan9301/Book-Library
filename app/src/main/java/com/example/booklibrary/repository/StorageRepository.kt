package com.example.booklibrary.repository

import android.content.ContentResolver
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * StorageRepository - Firebase Storage के साथ काम करता है
 * 
 * FREE TIER (Spark Plan) में:
 * - 5GB Storage
 * - 1GB/day Download
 * - College project के लिए बिल्कुल काफी!
 */

class StorageRepository {
    
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    // File size limits (in bytes)
    companion object {
        private const val MAX_PDF_SIZE = 50 * 1024 * 1024 // 50MB
        private const val MAX_AUDIO_SIZE = 100 * 1024 * 1024 // 100MB
        private const val MAX_IMAGE_SIZE = 5 * 1024 * 1024 // 5MB
    }
    
    fun getCurrentUserId(): String? = auth.currentUser?.uid
    
    private suspend fun checkFileSize(fileUri: Uri, maxSize: Long, fileType: String): Result<Unit> {
        return try {
            // Note: Getting file size from URI requires ContentResolver
            // For now, we'll let Firebase Storage handle size limits
            // In production, you might want to read file size before upload
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to check $fileType file size"))
        }
    }
    
    suspend fun uploadPdfFile(fileUri: Uri): Result<String> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not logged in"))
        
        return try {
            val fileName = "pdfs/${userId}/${UUID.randomUUID()}.pdf"
            val storageRef = storage.reference.child(fileName)
            
            // Note: Firebase Storage will throw exception if file is too large
            // In production, consider checking file size before upload using ContentResolver
            storageRef.putFile(fileUri).await()
            val downloadUrl = storageRef.downloadUrl.await()
            
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            // Better error messages
            val errorMsg = when {
                e.message?.contains("quota", ignoreCase = true) == true -> 
                    "Storage quota exceeded. Please contact support."
                e.message?.contains("size", ignoreCase = true) == true || 
                e.message?.contains("large", ignoreCase = true) == true -> 
                    "PDF file is too large. Maximum size is 50MB."
                e.message?.contains("network", ignoreCase = true) == true -> 
                    "Network error. Please check your internet connection."
                else -> "Failed to upload PDF: ${e.message ?: "Unknown error"}"
            }
            Result.failure(Exception(errorMsg))
        }
    }
    
    suspend fun uploadAudioFile(fileUri: Uri): Result<String> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not logged in"))
        
        return try {
            val fileName = "audio/${userId}/${UUID.randomUUID()}.mp3"
            val storageRef = storage.reference.child(fileName)
            
            storageRef.putFile(fileUri).await()
            val downloadUrl = storageRef.downloadUrl.await()
            
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            val errorMsg = when {
                e.message?.contains("quota", ignoreCase = true) == true -> 
                    "Storage quota exceeded. Please contact support."
                e.message?.contains("size", ignoreCase = true) == true || 
                e.message?.contains("large", ignoreCase = true) == true -> 
                    "Audio file is too large. Maximum size is 100MB."
                e.message?.contains("network", ignoreCase = true) == true -> 
                    "Network error. Please check your internet connection."
                else -> "Failed to upload audio: ${e.message ?: "Unknown error"}"
            }
            Result.failure(Exception(errorMsg))
        }
    }
    
    suspend fun uploadImageFile(fileUri: Uri): Result<String> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not logged in"))
        
        return try {
            val fileName = "images/${userId}/${UUID.randomUUID()}.jpg"
            val storageRef = storage.reference.child(fileName)
            
            storageRef.putFile(fileUri).await()
            val downloadUrl = storageRef.downloadUrl.await()
            
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            val errorMsg = when {
                e.message?.contains("quota", ignoreCase = true) == true -> 
                    "Storage quota exceeded. Please contact support."
                e.message?.contains("size", ignoreCase = true) == true || 
                e.message?.contains("large", ignoreCase = true) == true -> 
                    "Image file is too large. Maximum size is 5MB."
                e.message?.contains("network", ignoreCase = true) == true -> 
                    "Network error. Please check your internet connection."
                else -> "Failed to upload image: ${e.message ?: "Unknown error"}"
            }
            Result.failure(Exception(errorMsg))
        }
    }
    
    suspend fun deleteFile(fileUrl: String): Result<Unit> {
        return try {
            if (fileUrl.isNotBlank()) {
                val storageRef = storage.getReferenceFromUrl(fileUrl)
                storageRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

