package com.campuslib.model;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String author;
    private String subject;
    private String topic;
    private String exactLocation;
    private String coverImageUrl; // <--- Path to your uploaded cover image
    private Boolean isAvailable = true;

    public Book() {}

    public Book(String title, String author, String subject, String topic, String exactLocation, String coverImageUrl) {
        this.title = title;
        this.author = author;
        this.subject = subject;
        this.topic = topic;
        this.exactLocation = exactLocation;
        this.coverImageUrl = coverImageUrl;
        this.isAvailable = true;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getExactLocation() { return exactLocation; }
    public void setExactLocation(String exactLocation) { this.exactLocation = exactLocation; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }
    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }
}