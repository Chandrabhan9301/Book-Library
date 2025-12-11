# Firebase Storage Setup Guide - Demo PDF और Audio Files Add करने के लिए

## 📋 Step-by-Step Instructions

### 1. Firebase Console में Storage Enable करें

1. **Firebase Console** खोलें: https://console.firebase.google.com/
2. अपना **Project** select करें
3. बाएं menu से **Storage** click करें
4. **Get Started** button click करें
5. Security rules set करें:
   ```
   rules_version = '2';
   service firebase.storage {
     match /b/{bucket}/o {
       match /{allPaths=**} {
         allow read, write: if request.auth != null;
       }
     }
   }
   ```
6. **Location** select करें (अपने region के अनुसार)
7. **Done** click करें

---

### 2. Demo PDF File Upload करें

#### Option A: Firebase Console से Direct Upload

1. **Storage** section में जाएं
2. **"Start"** या **Upload File** button click करें
3. Folder structure बनाएं:
   ```
   pdfs/
     └── {your-user-id}/
         └── demo-book.pdf
   ```
4. **demo-book.pdf** file select करें (कोई भी PDF file)
5. Upload complete होने के बाद:
   - File पर **right-click** करें
   - **"Get download URL"** select करें
   - **URL copy** करें (जैसे: `https://firebasestorage.googleapis.com/v0/b/...`)
   - इस URL को save करें (DemoDataSeeder.kt में use करेंगे)

#### Option B: App से Upload (Recommended)

1. App में **Add Book** screen पर जाएं
2. **"Upload PDF"** button click करें
3. कोई भी PDF file select करें
4. Upload complete होने पर URL automatically save हो जाएगी
5. Book add करें - PDF URL automatically include होगी

---

### 3. Demo Audio File Upload करें

#### Option A: Firebase Console से Direct Upload

1. **Storage** section में जाएं
2. **Upload File** button click करें
3. Folder structure बनाएं:
   ```
   audio/
     └── {your-user-id}/
         └── demo-audio.mp3
   ```
4. **demo-audio.mp3** file select करें (कोई भी audio file)
5. Upload complete होने के बाद:
   - File पर **right-click** करें
   - **"Get download URL"** select करें
   - **URL copy** करें
   - इस URL को save करें

#### Option B: App से Upload (Recommended)

1. App में **Add Book** screen पर जाएं
2. **"Upload Audio"** button click करें
3. कोई भी audio file select करें (MP3, M4A, etc.)
4. Upload complete होने पर URL automatically save हो जाएगी
5. Book add करें - Audio URL automatically include होगी

---

### 4. Folder Structure Example

Firebase Storage में structure कुछ इस तरह होनी चाहिए:

```
your-project.appspot.com/
├── pdfs/
│   └── {your-user-id}/
│       ├── book1.pdf
│       ├── book2.pdf
│       └── ...
└── audio/
    └── {your-user-id}/
        ├── audio1.mp3
        ├── audio2.mp3
        └── ...
```

---

### 5. Download URL Format

Firebase Storage में uploaded file का URL इस format में होता है:

```
https://firebasestorage.googleapis.com/v0/b/{project-id}.appspot.com/o/pdfs%2F{userId}%2F{filename}.pdf?alt=media&token={token}
```

या

```
gs://{project-id}.appspot.com/pdfs/{userId}/{filename}.pdf
```

---

## 🎯 Quick Demo Setup

### Fastest Method (App से ही करें):

1. **App में Sign Up/Login** करें
2. **Add Book** screen पर जाएं
3. Book details fill करें:
   - Title: "Demo Book"
   - Author: "Demo Author"
   - और बाकी details
4. **"Upload PDF"** click करें → PDF file select करें
5. **"Upload Audio"** click करें → Audio file select करें
6. **"Add Book"** button click करें
7. Book add हो जाएगा with PDF और Audio URLs

---

## ✅ Verification

1. Book list में जाकर check करें
2. Book item में **PDF** और **Audio** buttons दिखने चाहिए
3. Buttons click करने पर files open/download होनी चाहिए

---

## 📝 Notes

- **File Size Limit**: Firebase Free tier में 5GB storage limit है
- **File Types**: PDF और Audio (MP3, M4A, WAV, etc.) support होते हैं
- **Security**: Files authenticated users के लिए accessible हैं
- **URLs**: Once uploaded, URLs permanently valid हैं (unless manually deleted)

---

## 🆘 Troubleshooting

### Problem: Files upload नहीं हो रही
**Solution**: 
- Check internet connection
- Verify Firebase Storage is enabled
- Check security rules

### Problem: URLs work नहीं कर रही
**Solution**:
- Verify URL format is correct
- Check file is actually uploaded
- Verify user is authenticated

### Problem: Files download नहीं हो रही
**Solution**:
- Check file URL is correct
- Verify internet connection
- Try opening in browser first

---

## 🎉 Success!

अब आप Firebase Storage में PDF और Audio files upload कर सकते हैं और उन्हें app में use कर सकते हैं!

