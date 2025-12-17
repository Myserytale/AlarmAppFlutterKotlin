import '../models/book.dart';
import 'database_helper.dart';
import 'remote_repository.dart';
import 'connectivity_service.dart';
import 'sync_queue.dart';
import 'package:uuid/uuid.dart';

class BookService {
  final DatabaseHelper _dbHelper = DatabaseHelper.instance;
  final RemoteRepository _remoteRepository = RemoteRepository();
  final ConnectivityService _connectivityService = ConnectivityService();
  final SyncQueue _syncQueue = SyncQueue();

  // Create - Add a new book
  Future<void> addBook(Book book) async {
    // Always save to local DB first
    await _dbHelper.insertBook(book);

    // Try to sync with remote server if online
    if (_connectivityService.isOnline) {
      try {
        await _remoteRepository.addBook(book);
      } catch (e) {
        // Queue the operation for later retry if remote fails
        await _syncQueue.queueCreateBook(book);
      }
    } else {
      // Queue for sync when back online
      await _syncQueue.queueCreateBook(book);
    }
  }

  // Read - Get all books
  Future<List<Book>> getAllBooks() async {
    if (_connectivityService.isOnline) {
      try {
        // Try to get from remote first
        final remoteBooks = await _remoteRepository.getAllBooks();
        
        // Sync remote books to local DB
        for (var book in remoteBooks) {
          await _dbHelper.insertBook(book);
        }
        
        return remoteBooks;
      } catch (e) {
        // Fall back to local DB on error
        return await _dbHelper.getAllBooks();
      }
    } else {
      // Offline: use local DB only
      return await _dbHelper.getAllBooks();
    }
  }

  // Read - Get a book by ID
  Future<Book?> getBookById(String id) async {
    if (_connectivityService.isOnline) {
      try {
        final remoteBook = await _remoteRepository.getBookById(id);
        if (remoteBook != null) {
          await _dbHelper.insertBook(remoteBook);
        }
        return remoteBook;
      } catch (e) {
        return await _dbHelper.getBookById(id);
      }
    } else {
      return await _dbHelper.getBookById(id);
    }
  }

  // Update - Update a book
  Future<bool> updateBook(String id, Book updatedBook) async {
    // Always update local DB first
    final localSuccess = await _dbHelper.updateBook(updatedBook);

    if (localSuccess > 0) {
      if (_connectivityService.isOnline) {
        try {
          await _remoteRepository.updateBook(id, updatedBook);
        } catch (e) {
          // Queue for retry if remote fails
          await _syncQueue.queueUpdateBook(id, updatedBook);
        }
      } else {
        // Queue for sync when back online
        await _syncQueue.queueUpdateBook(id, updatedBook);
      }
      return true;
    }
    return false;
  }

  // Delete - Remove a book by ID
  Future<bool> deleteBook(String id) async {
    // Always delete from local DB first
    final localSuccess = await _dbHelper.deleteBook(id);

    if (localSuccess > 0) {
      if (_connectivityService.isOnline) {
        try {
          await _remoteRepository.deleteBook(id);
        } catch (e) {
          // Queue for retry if remote fails
          await _syncQueue.queueDeleteBook(id);
        }
      } else {
        // Queue for sync when back online
        await _syncQueue.queueDeleteBook(id);
      }
      return true;
    }
    return false;
  }

  // Helper - Sync pending operations with remote server
  Future<void> syncPendingOperations() async {
    if (!_connectivityService.isOnline) {
      return;
    }

    final pendingOps = _syncQueue.getPendingOperations();
    
    for (var op in pendingOps) {
      try {
        switch (op.type) {
          case SyncOperationType.create:
            if (op.book != null) {
              await _remoteRepository.addBook(op.book!);
            }
            break;
          case SyncOperationType.update:
            if (op.book != null && op.bookId != null) {
              await _remoteRepository.updateBook(op.bookId!, op.book!);
            }
            break;
          case SyncOperationType.delete:
            if (op.bookId != null) {
              await _remoteRepository.deleteBook(op.bookId!);
            }
            break;
        }
        // Remove from queue on success
        await _syncQueue.removeOperation(op.id);
      } catch (e) {
        // Increment retry count and continue with next operation
        await _syncQueue.incrementRetryCount(op.id);
      }
    }
  }

  // Helper - Generate a unique ID
  Future<String> generateId() async {
    const uuid = Uuid();
    return uuid.v4();
  }
}

