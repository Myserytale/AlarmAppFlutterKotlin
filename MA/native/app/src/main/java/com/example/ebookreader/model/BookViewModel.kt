package com.example.ebookreader.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ebookreader.model.Book
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class BookViewModel : ViewModel() {
    // Private mutable state for the list of books
    private val _books = MutableStateFlow<List<Book>>(emptyList())
    // Public immutable state flow for the UI to observe the book list
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    // Private mutable state for the currently selected book (for viewing details or editing)
    private val _selectedBook = MutableStateFlow<Book?>(null)
    // Public immutable state flow for the UI to observe the selected book
    val selectedBook: StateFlow<Book?> = _selectedBook.asStateFlow()

    init {
        // Add some initial data for testing
        _books.value = listOf(
            Book(
                id = UUID.randomUUID().toString(),
                title = "The Great Gatsby",
                author = "F. Scott Fitzgerald",
                description = "The story primarily concerns the young and mysterious millionaire Jay Gatsby and his quixotic passion and obsession with the beautiful former debutante Daisy Buchanan.",
                filepath = "/Downloads/"
            ),
            Book(
                id = UUID.randomUUID().toString(),
                title = "To Kill a Mockingbird",
                author = "Harper Lee",
                description = "The unforgettable novel of a childhood in a sleepy Southern town and the crisis of conscience that rocked it, To Kill A Mockingbird became both an instant bestseller and a critical success when it was first published in 1960.",
                filepath = "/Downloads/"
            )
        )
    }

    fun addBook(book: Book) {
        _books.update { currentList -> currentList + book }
    }

    /**
     * Deletes a book from the list based on its unique ID.
     * This is called from the popup menu in the BookListScreen.
     */
    fun deleteBook(bookId: String) {
        _books.update { currentList -> currentList.filterNot { it.id == bookId } }
    }

    /**
     * Updates an existing book in the list.
     * Finds the book by its ID and replaces it with the updated version.
     */
    fun updateBook(updatedBook: Book) {
        _books.update { currentList ->
            currentList.map { book ->
                if (book.id == updatedBook.id) {
                    updatedBook // Replace with the updated book
                } else {
                    book // Keep the old one
                }
            }
        }
    }

    /**
     * Finds a book by its ID and sets it as the `selectedBook`.
     * This is used by the detail and edit screens to load the correct book's data
     * after navigating with just the book's ID.
     */
    fun selectBookById(bookId: String?) {
        if (bookId == null) {
            _selectedBook.value = null
            return
        }
        _selectedBook.value = _books.value.find { it.id == bookId }
    }

    /**
     * Clears the current book selection.
     * Useful when navigating away from a detail or edit screen.
     */
    fun clearBookSelection() {
        _selectedBook.value = null
    }
}