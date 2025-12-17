package com.example.model;

public class Book {
    private String id;
    private String title;
    private String author;
    private String filePath;
    private String description;

    // Constructors
    public Book() {}

    public Book(String id, String title, String author, String filePath, String description) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.filePath = filePath;
        this.description = description;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}