package com.campuslib.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String studentName;
    private String studentEmail;
    private String pickupQrCode;

    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Reservation() {}

    public Reservation(String studentName, String studentEmail, String pickupQrCode, Book book) {
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.pickupQrCode = pickupQrCode;
        this.book = book;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    public String getPickupQrCode() { return pickupQrCode; }
    public void setPickupQrCode(String pickupQrCode) { this.pickupQrCode = pickupQrCode; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}