package com.accenture.carddemo.repository;

import com.accenture.carddemo.domain.TransactionCategoryBalance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionCategoryBalanceRepository
        extends JpaRepository<TransactionCategoryBalance, TransactionCategoryBalance.TranCatBalId> {
}
