package com.accenture.carddemo.service;

import com.accenture.carddemo.domain.Transaction;
import com.accenture.carddemo.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Transaction detail report (CORPT00C submit / CBTRN03C). */
@Service
public class ReportService {

    private final TransactionRepository transactionRepository;

    public ReportService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public record ReportLine(String tranId, String cardNum, String typeCd, Integer catCd,
                             BigDecimal amount, String description, Instant procTs) {
    }

    public record TransactionReport(Instant from, Instant to, int count,
                                    BigDecimal totalAmount, List<ReportLine> lines) {
    }

    @Transactional(readOnly = true)
    public TransactionReport byProcessingDate(Instant from, Instant to) {
        List<Transaction> txns = transactionRepository.findByProcTsBetweenOrderByProcTsAsc(from, to);
        List<ReportLine> lines = txns.stream()
                .map(t -> new ReportLine(t.getTranId(), t.getCardNum(), t.getTypeCd(),
                        t.getCatCd(), t.getAmount(), t.getDescription(), t.getProcTs()))
                .toList();
        BigDecimal total = txns.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new TransactionReport(from, to, lines.size(), total, lines);
    }
}
