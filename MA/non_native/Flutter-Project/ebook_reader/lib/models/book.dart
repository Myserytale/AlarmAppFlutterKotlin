class Book {
  final String id;
  final String title;
  final String author;
  final String? filePath;
  final String? description;


  Book({
    required this.id,
    required this.title,
    required this.author,
    this.filePath,
    this.description,
  });

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'title': title,
      'author': author,
      'filePath': filePath,
      'description': description,
    };
  }

  factory Book.fromMap(Map<String, dynamic> map) {
    return Book(
      id: map['id'] as String,
      title: map['title'] as String,
      author: map['author'] as String,
      filePath: map['filePath'] as String?,
      description: map['description'] as String?,
    );
  }

  Map<String, dynamic> toJson() {
    return toMap();
  }

  factory Book.fromJson(Map<String, dynamic> json) {
    return Book.fromMap(json);
  }

  Book copyWith({
    String? id,
    String? title,
    String? author,
    String? filePath,
    String? description,
  }) {
    return Book(
      id: id ?? this.id,
      title: title ?? this.title,
      author: author ?? this.author,
      filePath: filePath ?? this.filePath,
      description: description ?? this.description,
    );
  }

  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      other is Book &&
          runtimeType == other.runtimeType &&
          id == other.id &&
          title == other.title &&
          author == other.author &&
          filePath == other.filePath &&
          description == other.description;

  @override
  int get hashCode =>
      id.hashCode ^
      title.hashCode ^
      author.hashCode ^
      filePath.hashCode ^
      description.hashCode;
}
