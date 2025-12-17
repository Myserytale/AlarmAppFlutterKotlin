/*
package com.example.controller;

import com.example.model.Book;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

*/
/**
 * Translates simple line-based protocol commands to BookController calls.
 *
 * Protocol (one command per line, fields separated by '|'):
 *  - GET_ALL
 *  - GET|<id>
 *  - CREATE|<title>|<author>|<filePath>|<description>
 *  - UPDATE|<id>|<title>|<author>|<filePath>|<description> (use '_' to leave a field unchanged)
 *  - DELETE|<id>
 *  - QUIT (handled at connection level, not here)
 *
 * Responses:
 *  - Success, no payload: "OK"
 *  - Error: "ERROR|<message>"
 *  - Single book: "OK|<id>|<title>|<author>|<filePath>|<description>"
 *  - Multiple books:
 *      line 1: "OK|<count>"
 *      next N lines: "BOOK|<id>|<title>|<author>|<filePath>|<description>"
 *//*

public class BookProtocolHandler {

    private final BookController controller;

    public BookProtocolHandler(BookController controller) {
        this.controller = controller;
    }

    */
/**
     * Handle a single protocol line and return one or more response lines.
     *//*

    public List<String> handle(String line) {
        List<String> responses = new ArrayList<>();
        if (line == null) {
            responses.add("ERROR|Empty request");
            return responses;
        }
        line = line.trim();
        if (line.isEmpty()) {
            responses.add("ERROR|Empty request");
            return responses;
        }

        String[] parts = line.split("\\|", -1); // keep empty trailing fields
        String command = parts[0].toUpperCase();

        try {
            switch (command) {
                case "GET_ALL":
                    handleGetAll(responses);
                    break;
                case "GET":
                    handleGet(parts, responses);
                    break;
                case "CREATE":
                    handleCreate(parts, responses);
                    break;
                case "UPDATE":
                    handleUpdate(parts, responses);
                    break;
                case "DELETE":
                    handleDelete(parts, responses);
                    break;
                default:
                    responses.add("ERROR|Unknown command");
            }
        } catch (Exception e) {
            e.printStackTrace();
            responses.clear();
            responses.add("ERROR|Server error");
        }

        return responses;
    }

    private void handleGetAll(List<String> responses) {
        List<Book> books = controller.getAllBooks();
        responses.add("OK|" + books.size());
        for (Book b : books) {
            responses.add("BOOK|" + formatBook(b));
        }
    }

    private void handleGet(String[] parts, List<String> responses) {
        if (parts.length < 2) {
            responses.add("ERROR|Invalid arguments");
            return;
        }
        String id = parts[1];
        Book book = controller.getBookById(id);
        if (book == null) {
            responses.add("ERROR|Book not found");
        } else {
            responses.add("OK|" + formatBook(book));
        }
    }

    private void handleCreate(String[] parts, List<String> responses) {
        if (parts.length < 5) {
            responses.add("ERROR|Invalid arguments");
            return;
        }
        Book book = new Book();
        book.setTitle(parts[1]);
        book.setAuthor(parts[2]);
        book.setFilePath(parts[3]);
        book.setDescription(parts[4]);

        Book created = controller.createBook(book);
        if (created == null) {
            responses.add("ERROR|Validation failed (title and author required)");
        } else {
            responses.add("OK|" + formatBook(created));
        }
    }

    private void handleUpdate(String[] parts, List<String> responses) {
        if (parts.length < 6) {
            responses.add("ERROR|Invalid arguments");
            return;
        }
        String id = parts[1];
        Book updates = new Book();

        // Use '_' as "no change" marker
        if (!"_".equals(parts[2])) {
            updates.setTitle(parts[2]);
        }
        if (!"_".equals(parts[3])) {
            updates.setAuthor(parts[3]);
        }
        if (!"_".equals(parts[4])) {
            updates.setFilePath(parts[4]);
        }
        if (!"_".equals(parts[5])) {
            updates.setDescription(parts[5]);
        }

        Book updated = controller.updateBook(id, updates);
        if (updated == null) {
            responses.add("ERROR|Book not found");
        } else {
            responses.add("OK|" + formatBook(updated));
        }
    }

    private void handleDelete(String[] parts, List<String> responses) {
        if (parts.length < 2) {
            responses.add("ERROR|Invalid arguments");
            return;
        }
        String id = parts[1];
        boolean deleted = controller.deleteBook(id);
        if (!deleted) {
            responses.add("ERROR|Book not found");
        } else {
            responses.add("OK");
        }
    }

    private String formatBook(Book b) {
        StringJoiner j = new StringJoiner("|");
        j.add(nullToEmpty(b.getId()));
        j.add(nullToEmpty(b.getTitle()));
        j.add(nullToEmpty(b.getAuthor()));
        j.add(nullToEmpty(b.getFilePath()));
        j.add(nullToEmpty(b.getDescription()));
        return j.toString();
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}

*/
