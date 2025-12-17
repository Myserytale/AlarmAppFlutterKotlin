package com.example.controller;

import com.example.model.Book;
import com.example.service.BookService;

import java.util.List;
import java.util.Objects;

public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = Objects.requireNonNull(bookService, "bookService");
    }

    // Get all books
    public List<Book> getAllBooks() {
        List<Book> books = bookService.getAllBooks();
        System.out.println("GET_ALL - Retrieved " + books.size() + " books");
        return books;
    }

    // Get a specific book
    public Book getBookById(String id) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            System.out.println("GET " + id + " - Not found");
        } else {
            System.out.println("GET " + id + " - Found: " + book.getTitle());
        }
        return book;
    }

    // Create a new book; returns the created book or null if validation fails
    public Book createBook(Book book) {
        if (book == null || book.getTitle() == null || book.getAuthor() == null) {
            System.out.println("CREATE - Validation failed (title/author required)");
            return null;
        }
        Book createdBook = bookService.createBook(book);
        System.out.println("CREATE - Created book: " + createdBook.getId() + " - " + createdBook.getTitle());
        return createdBook;
    }

    // Update a book; returns updated book or null if not found
    public Book updateBook(String id, Book book) {
        Book updatedBook = bookService.updateBook(id, book);
        if (updatedBook == null) {
            System.out.println("UPDATE " + id + " - Not found");
        } else {
            System.out.println("UPDATE " + id + " - Updated: " + updatedBook.getTitle());
        }
        return updatedBook;
    }

    // Delete a book; returns true if deleted, false if not found
    public boolean deleteBook(String id) {
        boolean deleted = bookService.deleteBook(id);
        if (!deleted) {
            System.out.println("DELETE " + id + " - Not found");
        } else {
            System.out.println("DELETE " + id + " - Deleted");
        }
        return deleted;
    }
}