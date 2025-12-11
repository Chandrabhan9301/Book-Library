# 📚 Book Library App

एक comprehensive Android application जो आपको अपनी book library को manage करने की सुविधा देती है। यह app Firebase के साथ built है और modern Jetpack Compose UI का use करती है।

## ✨ Features

### 🔐 Authentication
- **Sign Up / Sign In** - Firebase Authentication के साथ secure login
- **User Profile Management** - अपनी profile edit करें
- **Sign Out** - आसानी से logout करें

### 📖 Book Management
- **Add Books** - नई books add करें (PDF, eBook, Printed Copy)
- **View All Books** - अपनी सभी books को list में देखें
- **Edit Books** - Existing books को update करें
- **Delete Books** - Unwanted books को delete करें
- **Book Details** - Book की पूरी information देखें
- **Download Books** - Store से books download करें

### 🎧 Audiobooks
- **Audiobook Support** - Audio format की books add करें
- **Audiobook Player** - Audio books को play करें
- **Separate Audiobook Screen** - सभी audiobooks एक जगह

### 🏠 Home Screen
- **Popular Now Section** - Popular books horizontal scroll में
- **Bestsellers Section** - Top-rated bestseller books
- **All Books Section** - सभी books vertical list में
- **Auto Data Seeding** - First-time users के लिए sample data

### 🛒 Store
- **Browse Store** - सभी users की books browse करें
- **Download from Store** - Store से books अपनी library में add करें
- **Search & Filter** - Books को search और filter करें

### 🎨 UI/UX Features
- **Material Design 3** - Modern और beautiful UI
- **Navigation Drawer** - Easy navigation
- **Card-based Layout** - Books को beautiful cards में
- **Cover Images** - Book cover images support
- **Ratings & Reviews** - Books को rate और review करें
- **Filter Options** - Category, Language, Format के हिसाब से filter
- **Search Functionality** - Books को search करें

### 🔒 Security Features
- **User-specific Data** - हर user अपनी books ही देख/edit/delete कर सकता है
- **Input Validation** - Email, password validation
- **File Size Limits** - PDF, Audio, Images के लिए size limits
- **Error Handling** - User-friendly error messages

## 🛠 Tech Stack

- **Kotlin** - Programming language
- **Jetpack Compose** - Modern Android UI toolkit
- **Material Design 3** - UI components
- **Firebase Authentication** - User authentication
- **Firebase Firestore** - Cloud database
- **Firebase Storage** - File storage (PDF, Audio, Images)
- **MVVM Architecture** - Clean architecture pattern
- **Navigation Compose** - Navigation between screens
- **ViewModel** - State management
- **Coroutines & Flow** - Asynchronous operations
- **Coil** - Image loading library

## 📋 Requirements

- **Android Studio** Hedgehog (2023.1.1) या newer
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Kotlin**: 2.2.21
- **Gradle**: Latest version

## 🚀 Setup Instructions

### 1. Firebase Setup

#### Create Firebase Project
1. [Firebase Console](https://console.firebase.google.com/) पर जाएं
2. नया project create करें या existing project select करें
3. Android app add करें:
   - Package name: `com.example.booklibrary`
   - App nickname (optional)
   - Download `google-services.json` file
4. `google-services.json` file को `app/` directory में place करें

#### Firebase Firestore Setup
1. Firebase Console में **Firestore Database** पर जाएं
2. **Create Database** click करें
3. **Test mode** में start करें (development के लिए)
4. Database location select करें
5. Enable Firestore

#### Firebase Authentication Setup
1. Firebase Console में **Authentication** पर जाएं
2. **Get Started** click करें
3. **Email/Password** sign-in method enable करें

#### Firebase Storage Setup
1. Firebase Console में **Storage** पर जाएं
2. **Get Started** click करें
3. **Test mode** में start करें
4. Storage location select करें

#### Firestore Index (Required)
Firestore में index create करें:

1. Firebase Console में **Firestore Database** → **Indexes** tab पर जाएं
2. Required index के लिए link पर click करें
3. या manually index create करें:
   - **Collection ID**: `books`
   - **Fields to index**:
     - `userId` (Ascending)
     - `timestamp` (Descending)

### 2. Project Setup

1. **Clone or Download** project
2. **Android Studio** में project open करें
3. **Gradle Sync** करें
4. **Build** project
5. **Run** on emulator या physical device

### 3. First Time Setup

App पहली बार run करने पर:
- **Sign Up** करें (या Sign In)
- **Auto Data Seeding** होगी - sample books automatically add होंगी
- **Home Screen** पर Popular, Bestseller, और All Books sections देखें

### 4. Manual Data Seeding (Optional)

अगर आप manually fake data add करना चाहते हैं:
1. **Profile Screen** में जाएं
2. **"Add Fake Books & Audiobooks"** button click करें
3. Sample books automatically add हो जाएंगी

## 📁 Project Structure

```
app/src/main/java/com/example/booklibrary/
├── data/
│   ├── Book.kt                    # Book data model
│   └── FilterState.kt             # Filter state model
├── repository/
│   ├── AuthRepository.kt          # Authentication operations
│   ├── BookRepository.kt          # Book CRUD operations
│   └── StorageRepository.kt       # File upload/download operations
├── viewmodel/
│   ├── AuthViewModel.kt           # Authentication state management
│   └── BookViewModel.kt           # Book state management
├── ui/
│   ├── screens/
│   │   ├── LoginScreen.kt         # Login/Sign up screen
│   │   ├── HomeScreen.kt          # Home screen with Popular/Bestseller
│   │   ├── BookListScreen.kt      # Book list screen
│   │   ├── AddEditBookScreen.kt   # Add/Edit book screen
│   │   ├── StoreScreen.kt         # Store screen
│   │   ├── AudiobooksScreen.kt    # Audiobooks screen
│   │   └── ProfileScreen.kt       # Profile screen
│   └── components/
│       ├── BookCard.kt            # Book card component
│       ├── SectionHeader.kt        # Section header component
│       └── NavigationDrawerContent.kt  # Navigation drawer
├── navigation/
│   └── AppNavigation.kt           # Navigation setup
├── utils/
│   └── DemoDataSeeder.kt          # Fake data seeder
└── MainActivity.kt                 # Main entry point
```

## 📱 Usage Guide

### Sign Up / Sign In
1. App launch करें
2. नया account create करें या existing credentials से sign in करें
3. Email और password validation automatically होगा

### Add Book
1. **Books Screen** पर `+` button click करें
2. Book details fill करें:
   - Title, Author, Description
   - Category, Language, Publisher
   - Year of Publication, Format
   - Rating, Review
   - Cover Image (optional)
   - PDF File (optional)
   - Price (Store books के लिए)
3. **"Add Book"** button click करें

### View Books
- **Home Screen**: Popular, Bestseller, और All Books sections
- **Books Screen**: सभी books vertical cards में
- **Store Screen**: सभी users की books browse करें
- **Audiobooks Screen**: सभी audiobooks

### Edit Book
1. Book card पर **Edit** icon click करें
2. Details modify करें
3. **"Update Book"** button click करें

### Delete Book
1. Book card पर **Delete** icon click करें
2. Confirmation dialog में **Delete** confirm करें

### Download Book from Store
1. **Store Screen** में जाएं
2. Book card पर click करें
3. **"Download"** button click करें
4. Book आपकी library में add हो जाएगी

### Filter & Search
1. **Books Screen** पर **Filter** icon click करें
2. Category, Language, Format, या Availability select करें
3. **Search** bar में book name type करें
4. **Apply Filters** button click करें

### Audiobooks
1. **Audiobooks Screen** में जाएं
2. Audiobook पर click करें
3. **"Download"** या **"Play"** option select करें

### Profile Management
1. **Profile Screen** में जाएं
2. **Edit Profile** button click करें
3. Profile information update करें
4. **Save** करें

## 🔒 Security Rules (Production)

Production deployment के लिए Firestore security rules update करें:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /books/{bookId} {
      // Read: Users can read their own books and all store books
      allow read: if request.auth != null && 
        (resource.data.userId == request.auth.uid || 
         resource.data.userId != request.auth.uid);
      
      // Write: Users can only write their own books
      allow create: if request.auth != null && 
        request.auth.uid == request.resource.data.userId;
      
      allow update, delete: if request.auth != null && 
        request.auth.uid == resource.data.userId;
    }
  }
}
```

Firebase Storage security rules:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /book_files/{userId}/{allPaths=**} {
      // Users can only upload to their own folder
      allow write: if request.auth != null && 
        request.auth.uid == userId;
      
      // Anyone can read files
      allow read: if request.auth != null;
    }
  }
}
```

## 📊 Data Model

### Book Model
```kotlin
data class Book(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val description: String = "",
    val category: String = "",
    val language: String = "",
    val publisher: String = "",
    val yearOfPublication: Int = 0,
    val bookFormat: String = "", // "eBook", "Printed Copy", "Audiobook"
    val availability: String = "",
    val rating: Float = 0f,
    val review: String = "",
    val pdfUrl: String = "",
    val audioUrl: String = "",
    val coverImageUrl: String = "",
    val price: Double = 0.0,
    val isPopular: Boolean = false,
    val isBestseller: Boolean = false,
    val userId: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
```

## 🎯 Key Features Explained

### Popular & Bestseller Books
- **Popular Books**: `isPopular = true` वाली books, या top-rated books (rating >= 4.0)
- **Bestseller Books**: `isBestseller = true` वाली books, या top-rated books (rating >= 4.5)
- Smart fallback: अगर marked books नहीं हैं, तो top-rated books automatically show होंगी

### Auto Data Seeding
- First-time users के लिए automatically sample data add होती है
- 11 sample books (8 regular + 3 audiobooks)
- Profile screen से manually भी add कर सकते हैं

### File Size Limits
- **PDF Files**: Maximum 10 MB
- **Audio Files**: Maximum 50 MB
- **Images**: Maximum 5 MB

### Filtering Logic
- **Regular Books**: Audiobooks excluded
- **Audiobooks**: Books with "Audiobook" या "Audio" in format
- **Store Books**: All users की books (downloadable)

## 🐛 Known Issues & Future Improvements

See `PROJECT_IMPROVEMENTS.md` for detailed list of improvements और future enhancements.

### Quick Improvements Needed:
- Network connectivity check (offline handling)
- Pagination for Store screen
- Better loading indicators और skeleton screens
- Image compression for cover images
- Crash reporting (Firebase Crashlytics)

## 📝 License

This project is for educational purposes.

## 🤝 Contributing

Contributions welcome हैं! Please feel free to submit a Pull Request.

## 📞 Support

अगर कोई issue है या help चाहिए:
1. GitHub Issues में report करें
2. Project documentation check करें
3. Firebase documentation refer करें

---

**Made with ❤️ using Kotlin, Jetpack Compose, and Firebase**
