package com.example.service;

import com.example.model.Book;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BookService {

    // In-memory database
    private final Map<String, Book> books = new ConcurrentHashMap<>();

    public BookService() {
        // Initialize with sample data
        initializeSampleBooks();
    }

    private void initializeSampleBooks() {
        books.put("1", new Book("1", "The Great Gatsby", "F. Scott Fitzgerald",
                "/books/the-great-gatsby.epub", "A classic American novel set in the Jazz Age."));
        books.put("2", new Book("2", "To Kill a Mockingbird", "Harper Lee",
                "/books/to-kill-a-mockingbird.epub", "A gripping tale of racial injustice and childhood innocence."));
        books.put("3", new Book("3", "1984", "George Orwell",
                "/books/1984.epub", "A dystopian social science fiction novel."));
        books.put("4", new Book("4", "Pride and Prejudice", "Jane Austen",
                "/books/pride-and-prejudice.epub", "A romantic novel of manners."));
        books.put("5", new Book("5", "Wuthering Heights", "Emily Brontë",
                "/books/wuthering-heights.epub", "A Gothic novel of passion and revenge."));
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public Book getBookById(String id) {
        return books.get(id);
    }

    public Book createBook(Book book) {
        String id = UUID.randomUUID().toString();
        book.setId(id);
        books.put(id, book);
        return book;
    }

    public Book updateBook(String id, Book updatedBook) {
        Book existingBook = books.get(id);
        if (existingBook == null) {
            return null;
        }

        if (updatedBook.getTitle() != null) {
            existingBook.setTitle(updatedBook.getTitle());
        }
        if (updatedBook.getAuthor() != null) {
            existingBook.setAuthor(updatedBook.getAuthor());
        }
        if (updatedBook.getFilePath() != null) {
            existingBook.setFilePath(updatedBook.getFilePath());
        }
        if (updatedBook.getDescription() != null) {
            existingBook.setDescription(updatedBook.getDescription());
        }

        books.put(id, existingBook);
        return existingBook;
    }

    public boolean deleteBook(String id) {
        return books.remove(id) != null;
    }
}