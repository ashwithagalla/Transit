package com.campuslib.controller;

import com.campuslib.model.Book;
import com.campuslib.model.Reservation;
import com.campuslib.repository.BookRepository;
import com.campuslib.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private BookRepository bookRepository;

    @PostMapping
    public ResponseEntity<?> createReservation(@RequestParam Long bookId, 
                                               @RequestParam String studentName, 
                                               @RequestParam String studentEmail) {
        Book book = bookRepository.findById(bookId).orElse(null);
        if (book == null || !book.getIsAvailable()) {
            return ResponseEntity.badRequest().body("Book is not available for reservation.");
        }

        book.setIsAvailable(false);
        bookRepository.save(book);

        String qrCodeText = "PICKUP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Reservation reservation = new Reservation(studentName, studentEmail, qrCodeText, book);
        Reservation savedReservation = reservationRepository.save(reservation);

        return ResponseEntity.ok(savedReservation);
    }
}