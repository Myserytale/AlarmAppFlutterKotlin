# 📚 Ebook Reader

A **production-ready Flutter app** with **offline-first architecture**, **automatic server sync**, and a JAVA REST API SERVER.

## ✨ Features

- ✅ **Full Offline Support** - Works perfectly without internet
- ✅ **Automatic Server Sync** - Background sync when online
- ✅ **Complete CRUD Operations** - Create, read, update, delete with server
- ✅ **REST API Server** - Express.js demo server included
- ✅ **Real-time Status** - Online/offline badge with pending sync count
- ✅ **Persistent Queue** - Offline operations sync on reconnect
- ✅ **Error Handling** - User-friendly error messages and retry logic
- ✅ **Local Cache** - SQLite database for offline access




## 📁 Project Structure

```
ebook_reader/
├── lib/
│   ├── models/book.dart                    # Data model
│   ├── provider/book_provider.dart        # State management
│   ├── screens/                            # UI screens
│   └── services/                           # Business logic
│       ├── book_service.dart              # Facade
│       ├── remote_repository.dart         # HTTP client
│       ├── connectivity_service.dart      # Network monitor
│       └── sync_queue.dart                # Offline queue
├── pubspec.yaml                            # Flutter deps
├── IMPLEMENTATION_COMPLETE.md              # Implementation summary
├── IMPLEMENTATION_GUIDE.md                 # Usage guide
├── SERVER_SETUP.md                        # Architecture details
├── setup.sh                                # Auto-setup (Linux/macOS)
├── setup.bat                               # Auto-setup (Windows)
└── README.md                               # This file
```



**Pattern:** Offline-First with Local-First Writes & Remote Fallback Reads

## 🔑 Key Endpoints

```
GET    /health              # Server health check
GET    /books               # Get all books
GET    /books/:id           # Get single book
POST   /books               # Create book
PUT    /books/:id           # Update book
DELETE /books/:id           # Delete book
```

## ⚙️ Configuration

### Change Server URL
Edit `lib/services/remote_repository.dart`:
```dart
static const String baseUrl = 'http://localhost:3000';
// For mobile: 'http://192.168.1.x:3000'
```

