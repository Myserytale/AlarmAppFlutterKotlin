import 'dart:convert';
import 'package:http/http.dart' as http;
import '../models/book.dart';

class RemoteRepository {
  static final RemoteRepository _instance = RemoteRepository._init();
  
  static const String baseUrl = 'http://localhost:3000';
  late http.Client _httpClient;

  RemoteRepository._init() {
    _httpClient = http.Client();
  }

  factory RemoteRepository() {
    return _instance;
  }

  /// GET all books from remote server
  Future<List<Book>> getAllBooks() async {
    try {
      final response = await _httpClient
          .get(Uri.parse('$baseUrl/books'))
          .timeout(const Duration(seconds: 10));

      if (response.statusCode == 200) {
        final List<dynamic> jsonList = jsonDecode(response.body);
        return jsonList.map((json) => Book.fromJson(json as Map<String, dynamic>)).toList();
      } else {
        throw Exception('Failed to fetch books: ${response.statusCode}');
      }
    } catch (e) {
      throw Exception('Error fetching books: $e');
    }
  }

  /// GET a single book by ID from remote server
  Future<Book?> getBookById(String id) async {
    try {
      final response = await _httpClient
          .get(Uri.parse('$baseUrl/books/$id'))
          .timeout(const Duration(seconds: 10));

      if (response.statusCode == 200) {
        final json = jsonDecode(response.body);
        return Book.fromJson(json as Map<String, dynamic>);
      } else if (response.statusCode == 404) {
        return null;
      } else {
        throw Exception('Failed to fetch book: ${response.statusCode}');
      }
    } catch (e) {
      throw Exception('Error fetching book: $e');
    }
  }

  /// POST a new book to remote server
  Future<Book> addBook(Book book) async {
    try {
      final response = await _httpClient
          .post(
            Uri.parse('$baseUrl/books'),
            headers: {'Content-Type': 'application/json'},
            body: jsonEncode(book.toJson()),
          )
          .timeout(const Duration(seconds: 10));

      if (response.statusCode == 201) {
        final json = jsonDecode(response.body);
        return Book.fromJson(json as Map<String, dynamic>);
      } else {
        throw Exception('Failed to add book: ${response.statusCode}');
      }
    } catch (e) {
      throw Exception('Error adding book: $e');
    }
  }

  /// PUT to update a book on remote server
  Future<Book> updateBook(String id, Book book) async {
    try {
      final response = await _httpClient
          .put(
            Uri.parse('$baseUrl/books/$id'),
            headers: {'Content-Type': 'application/json'},
            body: jsonEncode(book.toJson()),
          )
          .timeout(const Duration(seconds: 10));

      if (response.statusCode == 200) {
        final json = jsonDecode(response.body);
        return Book.fromJson(json as Map<String, dynamic>);
      } else {
        throw Exception('Failed to update book: ${response.statusCode}');
      }
    } catch (e) {
      throw Exception('Error updating book: $e');
    }
  }

  /// DELETE a book from remote server
  Future<void> deleteBook(String id) async {
    try {
      final response = await _httpClient
          .delete(Uri.parse('$baseUrl/books/$id'))
          .timeout(const Duration(seconds: 10));

      if (response.statusCode != 204 && response.statusCode != 200) {
        throw Exception('Failed to delete book: ${response.statusCode}');
      }
    } catch (e) {
      throw Exception('Error deleting book: $e');
    }
  }

  /// Check if server is reachable
  Future<bool> isServerReachable() async {
    try {
      final response = await _httpClient
          .get(Uri.parse('$baseUrl/health'))
          .timeout(const Duration(seconds: 5));
      return response.statusCode == 200;
    } catch (e) {
      return false;
    }
  }
}
