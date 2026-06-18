package com.accenture.carddemo.repository;

import com.accenture.carddemo.domain.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, String> {

    /** COCRDLIC: list cards for an account. */
    List<Card> findByAcctIdOrderByCardNum(Long acctId);

    Page<Card> findByAcctId(Long acctId, Pageable pageable);
}
