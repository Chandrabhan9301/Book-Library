package com.example.booklibrary.utils

import com.example.booklibrary.data.Book
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Fake Data Seeder - Sample Books और Audiobooks को Firestore में add करता है
 * 
 * यह function एक button click से call होगा और automatically
 * sample data Firestore में add कर देगा।
 */

object DemoDataSeeder {
    
    private val firestore = FirebaseFirestore.getInstance()
    
    // Unsplash placeholder images for book covers (random book-themed images)
    private val coverImageUrls = listOf(
        "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400&h=600&fit=crop",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400&h=600&fit=crop",
        "https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400&h=600&fit=crop",
        "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400&h=600&fit=crop",
        "https://images.unsplash.com/photo-1516979187457-637abb4f9353?w=400&h=600&fit=crop",
        "https://images.unsplash.com/photo-1532012197267-da84d127e765?w=400&h=600&fit=crop",
        "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=400&h=600&fit=crop",
        "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=400&h=600&fit=crop",
        "https://images.unsplash.com/photo-1519682337058-a94e51952bcb?w=400&h=600&fit=crop",
        "https://images.unsplash.com/photo-1532619675605-1ede6c4ed92b?w=400&h=600&fit=crop"
    )
    
    // Sample PDF URLs (public test PDFs)
    private val samplePdfUrls = listOf(
        "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf",
        "https://mozilla.github.io/pdf.js/web/compressed.tracemonkey-pldi-09.pdf",
        "https://www.africau.edu/images/default/sample.pdf"
    )
    
    // Sample Audio URLs (public test audio files)
    private val sampleAudioUrls = listOf(
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
        "https://www2.cs.uic.edu/~i101/SoundFiles/BabyElephantWalk60.wav"
    )
    
    /**
     * Generate Fake Books - विभिन्न categories और formats में
     */
    fun getFakeBooks(userId: String): List<Book> {
        val currentTime = System.currentTimeMillis()
        var timeOffset = 0L
        
        return listOf(
            // Fiction Books
            Book(
                id = "",
                title = "The Great Gatsby",
                author = "F. Scott Fitzgerald",
                description = "A classic American novel set in the Jazz Age, exploring themes of wealth, class, and the American Dream through the eyes of Nick Carraway.",
                category = "Fiction",
                language = "English",
                publisher = "Scribner",
                yearOfPublication = 1925,
                bookFormat = "eBook",
                availability = "Available",
                rating = 4.5f,
                review = "A masterpiece of American literature that captures the essence of the 1920s.",
                pdfUrl = samplePdfUrls[0],
                audioUrl = "",
                coverImageUrl = coverImageUrls[0],
                price = 9.99,
                isPopular = true,
                isBestseller = true,
                userId = userId,
                timestamp = currentTime - timeOffset++
            ),
            Book(
                id = "",
                title = "To Kill a Mockingbird",
                author = "Harper Lee",
                description = "A gripping tale of racial injustice and childhood innocence in the American South, told through the eyes of Scout Finch.",
                category = "Fiction",
                language = "English",
                publisher = "J.B. Lippincott & Co.",
                yearOfPublication = 1960,
                bookFormat = "Printed Copy",
                availability = "Available",
                rating = 5.0f,
                review = "One of the most important American novels ever written. A timeless classic.",
                pdfUrl = "",
                audioUrl = "",
                coverImageUrl = coverImageUrls[1],
                price = 12.99,
                isPopular = true,
                isBestseller = true,
                userId = userId,
                timestamp = currentTime - timeOffset++
            ),
            Book(
                id = "",
                title = "1984",
                author = "George Orwell",
                description = "A dystopian novel about totalitarianism, surveillance, and thought control in a future society.",
                category = "Fiction",
                language = "English",
                publisher = "Secker & Warburg",
                yearOfPublication = 1949,
                bookFormat = "eBook",
                availability = "Available",
                rating = 4.8f,
                review = "A thought-provoking classic that remains relevant today.",
                pdfUrl = samplePdfUrls[1],
                audioUrl = "",
                coverImageUrl = coverImageUrls[2],
                price = 8.99,
                isPopular = true,
                isBestseller = false,
                userId = userId,
                timestamp = currentTime - timeOffset++
            ),
            Book(
                id = "",
                title = "Pride and Prejudice",
                author = "Jane Austen",
                description = "A romantic novel about Elizabeth Bennet and Mr. Darcy, exploring themes of love, class, and social expectations.",
                category = "Romance",
                language = "English",
                publisher = "T. Egerton",
                yearOfPublication = 1813,
                bookFormat = "eBook",
                availability = "Available",
                rating = 4.7f,
                review = "A delightful classic that never gets old.",
                pdfUrl = "",
                audioUrl = "",
                coverImageUrl = coverImageUrls[3],
                price = 7.99,
                isPopular = false,
                isBestseller = true,
                userId = userId,
                timestamp = currentTime - timeOffset++
            ),
            
            // Non-Fiction Books
            Book(
                id = "",
                title = "Sapiens: A Brief History of Humankind",
                author = "Yuval Noah Harari",
                description = "An exploration of how Homo sapiens conquered the world through the power of belief and imagination.",
                category = "History",
                language = "English",
                publisher = "Harper",
                yearOfPublication = 2014,
                bookFormat = "eBook",
                availability = "Available",
                rating = 4.6f,
                review = "A fascinating journey through human history. Eye-opening and thought-provoking.",
                pdfUrl = samplePdfUrls[2],
                audioUrl = "",
                coverImageUrl = coverImageUrls[4],
                price = 14.99,
                isPopular = true,
                isBestseller = false,
                userId = userId,
                timestamp = currentTime - timeOffset++
            ),
            Book(
                id = "",
                title = "The Immortal Life of Henrietta Lacks",
                author = "Rebecca Skloot",
                description = "The story of how one woman's cells changed medical science forever, raising questions about ethics and consent.",
                category = "Science",
                language = "English",
                publisher = "Crown Publishing Group",
                yearOfPublication = 2010,
                bookFormat = "Printed Copy",
                availability = "Available",
                rating = 4.5f,
                review = "A powerful and important book that everyone should read.",
                pdfUrl = "",
                audioUrl = "",
                coverImageUrl = coverImageUrls[5],
                price = 13.99,
                isPopular = false,
                isBestseller = true,
                userId = userId,
                timestamp = currentTime - timeOffset++
            ),
            
            // Mystery Books
            Book(
                id = "",
                title = "The Girl with the Dragon Tattoo",
                author = "Stieg Larsson",
                description = "A journalist and a hacker investigate a decades-old disappearance in this thrilling mystery.",
                category = "Mystery",
                language = "English",
                publisher = "Norstedts Förlag",
                yearOfPublication = 2005,
                bookFormat = "eBook",
                availability = "Available",
                rating = 4.3f,
                review = "A gripping thriller with complex characters and an intricate plot.",
                pdfUrl = "",
                audioUrl = "",
                coverImageUrl = coverImageUrls[6],
                price = 11.99,
                isPopular = false,
                isBestseller = false,
                userId = userId,
                timestamp = currentTime - timeOffset++
            ),
            
            // Hindi Books
            Book(
                id = "",
                title = "Godan",
                author = "Munshi Premchand",
                description = "A classic Hindi novel depicting the struggles of Indian farmers and the exploitation they face.",
                category = "Fiction",
                language = "Hindi",
                publisher = "Rajkamal Prakashan",
                yearOfPublication = 1936,
                bookFormat = "Printed Copy",
                availability = "Available",
                rating = 4.9f,
                review = "Premchand की masterpiece. हर Indian को पढ़नी चाहिए।",
                pdfUrl = "",
                audioUrl = "",
                coverImageUrl = coverImageUrls[7],
                price = 5.99,
                isPopular = true,
                isBestseller = false,
                userId = userId,
                timestamp = currentTime - timeOffset++
            ),
            
            // Audiobooks
            Book(
                id = "",
                title = "The Hobbit",
                author = "J.R.R. Tolkien",
                description = "A fantasy novel about Bilbo Baggins and his unexpected journey with a group of dwarves.",
                category = "Fantasy",
                language = "English",
                publisher = "Allen & Unwin",
                yearOfPublication = 1937,
                bookFormat = "Audiobook",
                availability = "Available",
                rating = 4.8f,
                review = "A magical adventure perfect for audiobook format. The narration brings the story to life.",
                pdfUrl = "",
                audioUrl = sampleAudioUrls[0],
                coverImageUrl = coverImageUrls[8],
                price = 15.99,
                isPopular = true,
                isBestseller = true,
                userId = userId,
                timestamp = currentTime - timeOffset++
            ),
            Book(
                id = "",
                title = "Harry Potter and the Philosopher's Stone",
                author = "J.K. Rowling",
                description = "The first book in the Harry Potter series, introducing the wizarding world and its most famous student.",
                category = "Fantasy",
                language = "English",
                publisher = "Bloomsbury",
                yearOfPublication = 1997,
                bookFormat = "Audiobook",
                availability = "Available",
                rating = 5.0f,
                review = "The audiobook version is fantastic! Perfect for long drives or relaxing at home.",
                pdfUrl = "",
                audioUrl = sampleAudioUrls[1],
                coverImageUrl = coverImageUrls[9],
                price = 18.99,
                isPopular = true,
                isBestseller = true,
                userId = userId,
                timestamp = currentTime - timeOffset++
            ),
            Book(
                id = "",
                title = "Atomic Habits",
                author = "James Clear",
                description = "An easy and proven way to build good habits and break bad ones, backed by science.",
                category = "Self-Help",
                language = "English",
                publisher = "Avery",
                yearOfPublication = 2018,
                bookFormat = "Audiobook",
                availability = "Available",
                rating = 4.7f,
                review = "A life-changing book. The audiobook format makes it easy to absorb while multitasking.",
                pdfUrl = "",
                audioUrl = sampleAudioUrls[2],
                coverImageUrl = coverImageUrls[0],
                price = 16.99,
                isPopular = false,
                isBestseller = true,
                userId = userId,
                timestamp = currentTime - timeOffset++
            )
        )
    }
    
    /**
     * Seed Fake Data to Firestore
     * यह function सभी fake books को Firestore में add करेगा
     */
    suspend fun seedFakeData(userId: String): Result<String> {
        return try {
            val fakeBooks = getFakeBooks(userId)
            var successCount = 0
            var errorCount = 0
            
            fakeBooks.forEach { book ->
                try {
                    firestore.collection("books")
                        .add(book)
                        .await()
                    successCount++
                } catch (e: Exception) {
                    errorCount++
                }
            }
            
            Result.success("Added $successCount books successfully. ${if (errorCount > 0) "$errorCount failed." else ""}")
        } catch (e: Exception) {
            Result.failure(Exception("Failed to seed fake data: ${e.message}"))
        }
    }
}

