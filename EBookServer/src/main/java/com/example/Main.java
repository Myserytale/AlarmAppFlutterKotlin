package com.example;

import com.example.controller.BookController;
import com.example.model.Book;
import com.example.service.BookService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class Main {

    private static final int PORT = 3000;

    public static void main(String[] args) throws IOException {
        BookService bookService = new BookService();
        BookController bookController = new BookController(bookService);
        Gson gson = new GsonBuilder().create();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // /health
        server.createContext("/health", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendStatus(exchange, 405);
                return;
            }
            sendJson(exchange, 200, "{\"status\":\"ok\"}");
        });

        // /books and /books/{id}
        server.createContext("/books", new BooksHandler(bookController, gson));

        server.setExecutor(null); // default executor
        System.out.println("Starting HTTP BookServer on http://localhost:" + PORT);
        server.start();
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", "application/json; charset=utf-8");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendStatus(HttpExchange exchange, int statusCode) throws IOException {
        exchange.sendResponseHeaders(statusCode, -1); // no body
        exchange.close();
    }

    private static class BooksHandler implements HttpHandler {
        private final BookController controller;
        private final Gson gson;

        BooksHandler(BookController controller, Gson gson) {
            this.controller = controller;
            this.gson = gson;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath(); // e.g. /books or /books/123
            String[] parts = path.split("/");
            String id = parts.length == 3 ? parts[2] : null;

            try {
                switch (method) {
                    case "GET":
                        if (id == null) {
                            handleGetAll(exchange);
                        } else {
                            handleGetById(exchange, id);
                        }
                        break;
                    case "POST":
                        if (id != null) {
                            sendStatus(exchange, 404);
                        } else {
                            handleCreate(exchange);
                        }
                        break;
                    case "PUT":
                        if (id == null) {
                            sendStatus(exchange, 400);
                        } else {
                            handleUpdate(exchange, id);
                        }
                        break;
                    case "DELETE":
                        if (id == null) {
                            sendStatus(exchange, 400);
                        } else {
                            handleDelete(exchange, id);
                        }
                        break;
                    default:
                        sendStatus(exchange, 405);
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendStatus(exchange, 500);
            }
        }

        private void handleGetAll(HttpExchange exchange) throws IOException {
            List<Book> books = controller.getAllBooks();
            String json = gson.toJson(books);
            sendJson(exchange, 200, json);
        }

        private void handleGetById(HttpExchange exchange, String id) throws IOException {
            Book book = controller.getBookById(id);
            if (book == null) {
                sendStatus(exchange, 404);
            } else {
                String json = gson.toJson(book);
                sendJson(exchange, 200, json);
            }
        }

        private void handleCreate(HttpExchange exchange) throws IOException {
            Book incoming = readRequestBodyAsBook(exchange);
            Book created = controller.createBook(incoming);
            if (created == null) {
                sendStatus(exchange, 400);
            } else {
                String json = gson.toJson(created);
                sendJson(exchange, 201, json);
            }
        }

        private void handleUpdate(HttpExchange exchange, String id) throws IOException {
            Book incoming = readRequestBodyAsBook(exchange);
            Book updated = controller.updateBook(id, incoming);
            if (updated == null) {
                sendStatus(exchange, 404);
            } else {
                String json = gson.toJson(updated);
                sendJson(exchange, 200, json);
            }
        }

        private void handleDelete(HttpExchange exchange, String id) throws IOException {
            boolean deleted = controller.deleteBook(id);
            if (!deleted) {
                sendStatus(exchange, 404);
            } else {
                sendStatus(exchange, 204); // matches Dart expectation
            }
        }

        private Book readRequestBodyAsBook(HttpExchange exchange) throws IOException {
            try (Reader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
                String body = new java.io.BufferedReader(reader)
                        .lines()
                        .collect(Collectors.joining("\n"));
                return gson.fromJson(body, Book.class);
            }
        }
    }
}
