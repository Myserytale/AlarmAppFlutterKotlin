import 'package:flutter/foundation.dart';
import '../models/book.dart';
import '../services/book_service.dart';
import '../services/connectivity_service.dart';
import '../services/sync_queue.dart';

class BookProvider extends ChangeNotifier {
  final BookService _bookService = BookService();
  final ConnectivityService _connectivityService = ConnectivityService();
  final SyncQueue _syncQueue = SyncQueue();
  
  List<Book> _books = [];
  bool _isOnline = true;
  bool _isLoading = false;
  String? _errorMessage;
  
  // Like StateFlow - exposes immutable list
  List<Book> get books => List.unmodifiable(_books);
  bool get isOnline => _isOnline;
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;
  
  int get pendingSyncCount => _syncQueue.getPendingOperations().length;

  BookProvider() {
    _initialize();
  }

  Future<void> _initialize() async {
    // Initialize services
    await _connectivityService.init();
    await _syncQueue.init();
    _isOnline = _connectivityService.isOnline;
    
    // Load initial books
    await _loadBooks();
    
    // Try to sync pending operations if online
    if (_isOnline) {
      await syncPendingOperations();
    }
  }

  Future<void> _loadBooks() async {
    try {
      _isLoading = true;
      _errorMessage = null;
      notifyListeners();
      
      _books = await _bookService.getAllBooks();
      _errorMessage = null;
    } catch (e) {
      _errorMessage = 'Failed to load books: $e';
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }
  
  // CRUD operations that notify listeners
  Future<void> addBook(Book book) async {
    try {
      _errorMessage = null;
      await _bookService.addBook(book);
      await _loadBooks();
    } catch (e) {
      _errorMessage = 'Failed to add book: $e';
      notifyListeners();
    }
  }
  
  Future<void> deleteBook(String id) async {
    try {
      _errorMessage = null;
      await _bookService.deleteBook(id);
      await _loadBooks();
    } catch (e) {
      _errorMessage = 'Failed to delete book: $e';
      notifyListeners();
    }
  }
  
  Future<void> updateBook(String id, Book book) async {
    try {
      _errorMessage = null;
      await _bookService.updateBook(id, book);
      await _loadBooks();
    } catch (e) {
      _errorMessage = 'Failed to update book: $e';
      notifyListeners();
    }
  }
  
  Book? getBookById(String id) {
    try {
      return _books.firstWhere((book) => book.id == id);
    } catch (e) {
      return null;
    }
  }
  
  /// Sync pending operations with remote server
  Future<void> syncPendingOperations() async {
    try {
      _errorMessage = null;
      await _bookService.syncPendingOperations();
      
      // Reload books after sync to ensure UI is up-to-date
      await _loadBooks();
    } catch (e) {
      _errorMessage = 'Failed to sync: $e';
      notifyListeners();
    }
  }
  
  /// Manually trigger a refresh of books from server
  Future<void> refreshBooks() async {
    await _loadBooks();
  }
  
  /// Update online/offline status
  void updateConnectivityStatus(bool isOnline) {
    if (_isOnline != isOnline) {
      _isOnline = isOnline;
      notifyListeners();
      
      // If coming back online, try to sync pending operations
      if (isOnline) {
        syncPendingOperations();
      }
    }
  }
}