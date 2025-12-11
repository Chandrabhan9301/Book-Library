package com.example.booklibrary.repository

import com.example.booklibrary.data.Book
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class BookRepository {
    
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    fun getCurrentUserId(): String? = auth.currentUser?.uid
    
    suspend fun getAllBooks(): List<Book> {
        val userId = getCurrentUserId() ?: return emptyList()
        return try {
            val snapshot = firestore
                .collection("books")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Book::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun addBook(book: Book): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not logged in"))
        return try {
            val bookWithUserId = book.copy(
                userId = userId,
                timestamp = System.currentTimeMillis()
            )
            firestore.collection("books")
                .add(bookWithUserId)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateBook(book: Book): Result<Unit> {
        if (book.id.isEmpty()) return Result.failure(Exception("Book ID is required"))
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not logged in"))
        
        return try {
            // Security check: Verify user owns this book before updating
            val existingBook = firestore.collection("books")
                .document(book.id)
                .get()
                .await()
            
            val existingBookData = existingBook.toObject(Book::class.java)
            if (existingBookData?.userId != userId) {
                return Result.failure(Exception("You can only update your own books"))
            }
            
            // Ensure userId is preserved
            val bookToUpdate = book.copy(userId = userId)
            firestore.collection("books")
                .document(book.id)
                .set(bookToUpdate)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteBook(bookId: String): Result<Unit> {
        if (bookId.isEmpty()) return Result.failure(Exception("Book ID is required"))
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not logged in"))
        
        return try {
            // Security check: Verify user owns this book before deleting
            val existingBook = firestore.collection("books")
                .document(bookId)
                .get()
                .await()
            
            val existingBookData = existingBook.toObject(Book::class.java)
            if (existingBookData?.userId != userId) {
                return Result.failure(Exception("You can only delete your own books"))
            }
            
            // Delete associated files from Storage
            val storageRepository = StorageRepository()
            coroutineScope {
                val deleteTasks = mutableListOf<kotlinx.coroutines.Deferred<Result<Unit>>>()
                
                existingBookData?.pdfUrl?.takeIf { it.isNotBlank() }?.let { pdfUrl ->
                    deleteTasks.add(async { storageRepository.deleteFile(pdfUrl) })
                }
                
                existingBookData?.audioUrl?.takeIf { it.isNotBlank() }?.let { audioUrl ->
                    deleteTasks.add(async { storageRepository.deleteFile(audioUrl) })
                }
                
                existingBookData?.coverImageUrl?.takeIf { it.isNotBlank() }?.let { imageUrl ->
                    deleteTasks.add(async { storageRepository.deleteFile(imageUrl) })
                }
                
                // Wait for all delete operations (don't fail if file deletion fails)
                deleteTasks.forEach { it.await() }
            }
            
            // Delete book document from Firestore
            firestore.collection("books")
                .document(bookId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Get all books from store (all users' books)
    suspend fun getAllBooksFromStore(): List<Book> {
        return try {
            val snapshot = firestore
                .collection("books")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Book::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    // Download book to user's library (copy with current user's ID)
    suspend fun downloadBookToLibrary(book: Book): Result<Unit> {
        val userId = getCurrentUserId() ?: return Result.failure(Exception("User not logged in"))
        return try {
            val bookForUser = book.copy(
                id = "", // New ID will be generated
                userId = userId,
                timestamp = System.currentTimeMillis()
            )
            firestore.collection("books")
                .add(bookForUser)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

