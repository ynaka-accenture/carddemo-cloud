package com.accenture.carddemo.repository;

import com.accenture.carddemo.domain.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

    /** COTRN00C: list transactions for a card, newest first. */
    Page<Transaction> findByCardNumOrderByOrigTsDesc(String cardNum, Pageable pageable);

    /** CORPT00C: transactions in a processing-date window. */
    List<Transaction> findByProcTsBetweenOrderByProcTsAsc(Instant from, Instant to);
}
