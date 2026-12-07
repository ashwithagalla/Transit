package com.campuslib.repository;

import com.campuslib.model.BookTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<BookTransaction, Long> {
    List<BookTransaction> findByUserId(Long userId);
}