package com.campuslib.controller;

import com.campuslib.model.Book;
import com.campuslib.model.BookTransaction;
import com.campuslib.model.User;
import com.campuslib.repository.BookRepository;
import com.campuslib.repository.TransactionRepository;
import com.campuslib.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    // Borrow / Take a book
    @PostMapping("/issue")
    public ResponseEntity<?> issueBook(@RequestParam Long userId, @RequestParam Long bookId) {
        User user = userRepository.findById(userId).orElse(null);
        Book book = bookRepository.findById(bookId).orElse(null);

        if (user == null || book == null || !book.getIsAvailable()) {
            return ResponseEntity.badRequest().body("Book is currently unavailable.");
        }

        book.setIsAvailable(false);
        bookRepository.save(book);

        // Faculty gets 30 days due date, Students get 14 days
        int daysAllowed = user.getRole().equalsIgnoreCase("FACULTY") ? 30 : 14;
        BookTransaction transaction = new BookTransaction(user, book, LocalDate.now(), LocalDate.now().plusDays(daysAllowed));
        
        return ResponseEntity.ok(transactionRepository.save(transaction));
    }

    // Return a book
    @PostMapping("/return")
    public ResponseEntity<?> returnBook(@RequestParam Long transactionId) {
        BookTransaction transaction = transactionRepository.findById(transactionId).orElse(null);
        if (transaction == null || transaction.getStatus().equals("RETURNED")) {
            return ResponseEntity.badRequest().body("Invalid transaction.");
        }

        transaction.setReturnDate(LocalDate.now());
        transaction.setStatus("RETURNED");

        Book book = transaction.getBook();
        book.setIsAvailable(true);
        bookRepository.save(book);

        return ResponseEntity.ok(transactionRepository.save(transaction));
    }

    // Get user history
    @GetMapping("/user/{userId}")
    public List<BookTransaction> getUserHistory(@PathVariable Long userId) {
        return transactionRepository.findByUserId(userId);
    }
}