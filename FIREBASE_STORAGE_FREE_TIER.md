# Firebase Storage Free Tier (Spark Plan) Setup Guide

## 🆓 Free Tier Limits

Firebase Spark Plan (Free) में आपको मिलता है:
- ✅ **5GB Storage** (काफी है college project के लिए)
- ✅ **1GB/day Download Bandwidth**
- ✅ **20,000 uploads/day**
- ✅ **50,000 downloads/day**

**College level project के लिए यह बिल्कुल पर्याप्त है!**

---

## ✅ Free Tier Setup Steps

### 1. Firebase Console में Storage Rules Update करें

1. **Firebase Console** खोलें: https://console.firebase.google.com/
2. अपना **Project** select करें
3. बाएं menu से **Storage** click करें
4. **Rules** tab पर click करें
5. नीचे दिए गए rules paste करें:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Authenticated users can read/write their own files
    match /pdfs/{userId}/{fileName} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    match /audio/{userId}/{fileName} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Public read access (if needed)
    match /{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && 
                   resource == null; // Only allow creating new files
    }
  }
}
```

6. **Publish** button click करें

---

### 2. Project Settings में Billing Check करें

1. Firebase Console में **Project Settings** (⚙️ icon) पर click करें
2. **Billing** tab check करें
3. अगर **Spark Plan** (Free) selected है तो सब ठीक है ✅
4. अगर upgrade prompt आ रहा है, तो:
   - **Upgrade** को ignore करें
   - **Spark Plan** को select करें

---

### 3. Storage Usage Monitor करें

1. **Storage** section में जाएं
2. **Usage** tab में check करें:
   - Storage used: X GB / 5 GB
   - Downloads today: X GB / 1 GB
3. अगर limit के करीब है, तो:
   - Old files delete करें
   - Unused files remove करें

---

## 💡 Free Tier में Optimize करने के Tips

### 1. File Size Reduce करें

- **PDF Files**: 
  - File size 10-20 MB तक रखें
  - Quality optimize करें
  - Unnecessary pages remove करें

- **Audio Files**:
  - MP3 format use करें (compressed)
  - Bitrate 128-192 kbps (sufficient quality)
  - File size 5-10 MB तक रखें

### 2. Unused Files Delete करें

- Old demo files remove करें
- Test files delete करें
- Duplicate files avoid करें

### 3. Selective Upload करें

- सिर्फ जरूरी files upload करें
- Demo के लिए small files use करें

---

## 🔧 App में Storage Optimization

### Code में File Size Check करें

```kotlin
// StorageRepository में add करें
suspend fun uploadPdfFile(fileUri: Uri, maxSizeInMB: Int = 20): Result<String> {
    // File size check
    val fileSizeInMB = getFileSize(fileUri) / (1024 * 1024)
    if (fileSizeInMB > maxSizeInMB) {
        return Result.failure(Exception("File size exceeds ${maxSizeInMB}MB limit"))
    }
    // Upload...
}
```

---

## 📊 Free Tier Usage Tips

### College Project के लिए:

1. **Small Demo Files Use करें**:
   - PDF: 1-5 MB
   - Audio: 2-5 MB

2. **Only Upload What You Need**:
   - सिर्फ demo/testing के लिए files upload करें
   - Production files बाद में add करें

3. **Clean Up Regularly**:
   - Monthly old files delete करें
   - Usage monitor करते रहें

---

## ✅ Verification

Free tier सही से setup है अगर:
- ✅ Spark Plan selected है
- ✅ Storage rules properly set हैं
- ✅ Files upload हो रही हैं
- ✅ No upgrade prompts

---

## 🆘 Troubleshooting

### Problem: "Upgrade Required" Message

**Solution**:
1. Firebase Console → Project Settings → Billing
2. **Spark Plan** (Free) confirm करें
3. Upgrade prompts ignore करें
4. Storage rules properly set करें

### Problem: "Permission Denied"

**Solution**:
1. Storage Rules check करें
2. User authenticated है confirm करें
3. File path correct है check करें

### Problem: Storage Full

**Solution**:
1. Old files delete करें
2. Unused files remove करें
3. File sizes reduce करें

---

## 🎉 Summary

**Free Tier (Spark Plan) बिल्कुल काफी है college project के लिए!**

- 5GB storage = लगभग 500-1000 PDF/Audio files
- Daily download = 1GB = 100-200 file downloads
- सब कुछ FREE है! 🎉

**बस storage rules properly set करें और files optimize रखें!**

