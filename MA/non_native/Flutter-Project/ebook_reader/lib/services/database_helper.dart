import 'package:path/path.dart';
import 'package:sqflite/sqflite.dart';
import '../models/book.dart';

class DatabaseHelper {
  static final DatabaseHelper instance = DatabaseHelper._init();
  static Database? _database;

  DatabaseHelper._init();

  Future<Database> get database async {
    if (_database != null) return _database!;
    _database = await _initDB('books.db');
    return _database!;
  }

  Future<Database> _initDB(String filePath) async {
    final dbPath = await getDatabasesPath();
    final path = join(dbPath, filePath);

    return await openDatabase(
      path,
      version: 1,
      onCreate: _createDB,
    );
  }

  Future _createDB(Database db, int version) async {
    await db.execute('''
      CREATE TABLE books (
        id TEXT PRIMARY KEY,
        title TEXT NOT NULL,
        author TEXT NOT NULL,
        filePath TEXT,
        description TEXT
      )
    ''');

    // Insert initial data
    final initialBooks = [
      Book(
        id: '1',
        title: 'The Great Gatsby',
        author: 'F. Scott Fitzgerald',
        filePath: '/path/to/the_great_gatsby.epub',
        description: 'A classic novel set in the Jazz Age that explores themes of wealth, love, and the American Dream.',
      ),
      Book(
        id: '2',
        title: 'To Kill a Mockingbird',
        author: 'Harper Lee',
        filePath: '/path/to/to_kill_a_mockingbird.epub',
        description: 'A gripping tale of racial injustice and childhood innocence in the American South.',
      ),
      Book(
        id: '3',
        title: '1984',
        author: 'George Orwell',
        filePath: '/path/to/1984.epub',
        description: 'A dystopian social science fiction novel and cautionary tale about totalitarianism.',
      ),
      Book(
        id: '4',
        title: 'Pride and Prejudice',
        author: 'Jane Austen',
        filePath: '/path/to/pride_and_prejudice.epub',
        description: 'A romantic novel of manners that critiques the British landed gentry at the end of the 18th century.',
      ),
      Book(
        id: '5',
        title: 'The Catcher in the Rye',
        author: 'J.D. Salinger',
        filePath: '/path/to/the_catcher_in_the_rye.epub',
        description: 'A story about teenage rebellion and alienation narrated by Holden Caulfield.',
      ),
    ];

    for (var book in initialBooks) {
      await db.insert('books', book.toMap());
    }
  }

  Future<void> insertBook(Book book) async {
    final db = await instance.database;
    await db.insert(
      'books',
      book.toMap(),
      conflictAlgorithm: ConflictAlgorithm.replace,
    );
  }

  Future<List<Book>> getAllBooks() async {
    final db = await instance.database;
    final result = await db.query('books');
    return result.map((json) => Book.fromMap(json)).toList();
  }

  Future<Book?> getBookById(String id) async {
    final db = await instance.database;
    final maps = await db.query(
      'books',
      columns: ['id', 'title', 'author', 'filePath', 'description'],
      where: 'id = ?',
      whereArgs: [id],
    );

    if (maps.isNotEmpty) {
      return Book.fromMap(maps.first);
    } else {
      return null;
    }
  }

  Future<int> updateBook(Book book) async {
    final db = await instance.database;
    return await db.update(
      'books',
      book.toMap(),
      where: 'id = ?',
      whereArgs: [book.id],
    );
  }

  Future<int> deleteBook(String id) async {
    final db = await instance.database;
    return await db.delete(
      'books',
      where: 'id = ?',
      whereArgs: [id],
    );
  }
}
