package com.accenture.carddemo.service;

import com.accenture.carddemo.domain.Card;
import com.accenture.carddemo.domain.Transaction;
import com.accenture.carddemo.dto.TransactionDtos.TransactionAddRequest;
import com.accenture.carddemo.dto.TransactionDtos.TransactionView;
import com.accenture.carddemo.exception.ResourceNotFoundException;
import com.accenture.carddemo.repository.CardRepository;
import com.accenture.carddemo.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Transaction list / view / add (COTRN00C / COTRN01C / COTRN02C). */
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;
    private final SequenceService sequenceService;

    public TransactionService(TransactionRepository transactionRepository,
                              CardRepository cardRepository,
                              SequenceService sequenceService) {
        this.transactionRepository = transactionRepository;
        this.cardRepository = cardRepository;
        this.sequenceService = sequenceService;
    }

    @Transactional(readOnly = true)
    public Page<TransactionView> listByCard(String cardNum, int page, int size) {
        return transactionRepository
                .findByCardNumOrderByOrigTsDesc(cardNum, PageRequest.of(page, size))
                .map(TransactionView::from);
    }

    @Transactional(readOnly = true)
    public TransactionView view(String tranId) {
        Transaction t = transactionRepository.findById(tranId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + tranId));
        return TransactionView.from(t);
    }

    /**
     * COTRN02C: register a new unposted transaction. Posting to the account
     * balance is performed later by the posting batch (CBTRN02C equivalent).
     */
    @Transactional
    public TransactionView add(TransactionAddRequest req) {
        Card card = cardRepository.findById(req.cardNum())
                .orElseThrow(() -> new ResourceNotFoundException("Card not found: " + req.cardNum()));

        Transaction t = Transaction.builder()
                .tranId(sequenceService.nextTransactionId())
                .typeCd(req.typeCd())
                .catCd(req.catCd())
                .source(req.source() != null ? req.source() : "ONLINE")
                .description(req.description())
                .amount(req.amount())
                .merchantId(req.merchantId())
                .merchantName(req.merchantName())
                .merchantCity(req.merchantCity())
                .merchantZip(req.merchantZip())
                .cardNum(card.getCardNum())
                .origTs(Instant.now())
                .procTs(null)
                .build();

        return TransactionView.from(transactionRepository.save(t));
    }
}
