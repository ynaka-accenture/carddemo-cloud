package com.accenture.carddemo.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Centralized key generation, replacing COBOL sequential record-key assignment. */
@Service
public class SequenceService {

    private final JdbcTemplate jdbcTemplate;

    public SequenceService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** 16-char zero-padded transaction id (TRAN-ID PIC X(16)). */
    public String nextTransactionId() {
        Long next = jdbcTemplate.queryForObject("SELECT nextval('tran_id_seq')", Long.class);
        return String.format("%016d", next);
    }
}
