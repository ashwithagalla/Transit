package com.campuslib;

import com.campuslib.model.User;
import com.campuslib.model.Book;
import com.campuslib.repository.UserRepository;
import com.campuslib.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CampusLibApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusLibApplication.class, args);
    }

    @Bean
    public CommandLineRunner initDatabase(UserRepository userRepository, BookRepository bookRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User("STU1024", "123", "John Student", "STUDENT"));
                userRepository.save(new User("FAC501", "123", "Dr. Smith (Faculty)", "FACULTY"));
            }

            if (bookRepository.count() == 0) {
                // Point coverImageUrl to images/your-filename.jpg or any image link
                bookRepository.save(new Book("Data Structures in Java", "Robert Lafore", "Computer Science", "Data Structures", "Central Library - CS Rack A1", "images/book1.jpg"));
                bookRepository.save(new Book("Operating System Concepts", "Silberschatz", "Computer Science", "Operating Systems", "Central Library - CS Rack B1", "images/book2.jpg"));
                bookRepository.save(new Book("Concepts of Modern Physics", "Arthur Beiser", "Physics", "Quantum Mechanics", "Block 2 Library - Physics Shelf 3", "images/book3.jpg"));
            }
        };
    }
}