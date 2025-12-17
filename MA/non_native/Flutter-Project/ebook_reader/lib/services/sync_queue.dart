import 'dart:convert';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/book.dart';

enum SyncOperationType { create, update, delete }

class SyncOperation {
  final String id;
  final SyncOperationType type;
  final Book? book;
  final String? bookId;
  final DateTime timestamp;
  int retryCount;

  SyncOperation({
    required this.id,
    required this.type,
    this.book,
    this.bookId,
    required this.timestamp,
    this.retryCount = 0,
  });

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'type': type.toString().split('.').last,
      'book': book?.toJson(),
      'bookId': bookId,
      'timestamp': timestamp.toIso8601String(),
      'retryCount': retryCount,
    };
  }

  factory SyncOperation.fromJson(Map<String, dynamic> json) {
    return SyncOperation(
      id: json['id'] as String,
      type: SyncOperationType.values.firstWhere(
        (e) => e.toString().split('.').last == json['type'],
      ),
      book: json['book'] != null
          ? Book.fromJson(json['book'] as Map<String, dynamic>)
          : null,
      bookId: json['bookId'] as String?,
      timestamp: DateTime.parse(json['timestamp'] as String),
      retryCount: json['retryCount'] as int? ?? 0,
    );
  }
}

class SyncQueue {
  static final SyncQueue _instance = SyncQueue._init();
  static const String _storageKey = 'sync_queue';
  late SharedPreferences _prefs;
  List<SyncOperation> _queue = [];

  SyncQueue._init();

  factory SyncQueue() {
    return _instance;
  }

  Future<void> init() async {
    _prefs = await SharedPreferences.getInstance();
    await _loadQueue();
  }

  /// Load queue from persistent storage
  Future<void> _loadQueue() async {
    final jsonString = _prefs.getString(_storageKey);
    if (jsonString != null) {
      try {
        final List<dynamic> jsonList = jsonDecode(jsonString);
        _queue = jsonList
            .map((json) => SyncOperation.fromJson(json as Map<String, dynamic>))
            .toList();
      } catch (e) {
        _queue = [];
      }
    }
  }

  /// Save queue to persistent storage
  Future<void> _saveQueue() async {
    final jsonList = _queue.map((op) => op.toJson()).toList();
    await _prefs.setString(_storageKey, jsonEncode(jsonList));
  }

  /// Add a create operation to queue
  Future<void> queueCreateBook(Book book) async {
    _queue.add(
      SyncOperation(
        id: DateTime.now().millisecondsSinceEpoch.toString(),
        type: SyncOperationType.create,
        book: book,
        timestamp: DateTime.now(),
      ),
    );
    await _saveQueue();
  }

  /// Add an update operation to queue
  Future<void> queueUpdateBook(String bookId, Book book) async {
    _queue.add(
      SyncOperation(
        id: DateTime.now().millisecondsSinceEpoch.toString(),
        type: SyncOperationType.update,
        bookId: bookId,
        book: book,
        timestamp: DateTime.now(),
      ),
    );
    await _saveQueue();
  }

  /// Add a delete operation to queue
  Future<void> queueDeleteBook(String bookId) async {
    _queue.add(
      SyncOperation(
        id: DateTime.now().millisecondsSinceEpoch.toString(),
        type: SyncOperationType.delete,
        bookId: bookId,
        timestamp: DateTime.now(),
      ),
    );
    await _saveQueue();
  }

  /// Get all pending operations
  List<SyncOperation> getPendingOperations() => List.from(_queue);

  /// Remove operation from queue
  Future<void> removeOperation(String operationId) async {
    _queue.removeWhere((op) => op.id == operationId);
    await _saveQueue();
  }

  /// Clear all operations from queue
  Future<void> clearQueue() async {
    _queue = [];
    await _saveQueue();
  }

  /// Increment retry count for an operation
  Future<void> incrementRetryCount(String operationId) async {
    try {
      final operation = _queue.firstWhere((op) => op.id == operationId);
      operation.retryCount++;
      await _saveQueue();
    } catch (e) {
      // Operation not found, ignore
    }
  }
}
