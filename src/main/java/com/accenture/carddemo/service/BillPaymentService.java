package com.accenture.carddemo.service;

import com.accenture.carddemo.domain.Account;
import com.accenture.carddemo.domain.CardXref;
import com.accenture.carddemo.domain.Transaction;
import com.accenture.carddemo.dto.BillPaymentDtos.BillPaymentRequest;
import com.accenture.carddemo.dto.BillPaymentDtos.BillPaymentResult;
import com.accenture.carddemo.exception.BusinessException;
import com.accenture.carddemo.exception.ResourceNotFoundException;
import com.accenture.carddemo.repository.AccountRepository;
import com.accenture.carddemo.repository.CardXrefRepository;
import com.accenture.carddemo.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Bill payment (COBIL00C equivalent): pays down the account balance and
 * records a payment transaction. Payment type/category default to ('PY', 1).
 */
@Service
public class BillPaymentService {

    private static final String PAYMENT_TYPE_CD = "PY";
    private static final int PAYMENT_CAT_CD = 1;

    private final AccountRepository accountRepository;
    private final CardXrefRepository cardXrefRepository;
    private final TransactionRepository transactionRepository;
    private final SequenceService sequenceService;

    public BillPaymentService(AccountRepository accountRepository,
                              CardXrefRepository cardXrefRepository,
                              TransactionRepository transactionRepository,
                              SequenceService sequenceService) {
        this.accountRepository = accountRepository;
        this.cardXrefRepository = cardXrefRepository;
        this.transactionRepository = transactionRepository;
        this.sequenceService = sequenceService;
    }

    @Transactional
    public BillPaymentResult pay(Long acctId, BillPaymentRequest req) {
        Account acct = accountRepository.findById(acctId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + acctId));

        BigDecimal amount = req.amount();
        if (amount.compareTo(acct.getCurrBal()) > 0) {
            throw new BusinessException("Payment amount exceeds current balance");
        }

        CardXref xref = cardXrefRepository.findFirstByAcctId(acctId)
                .orElseThrow(() -> new ResourceNotFoundException("No card linked to account: " + acctId));

        // Payment reduces the balance.
        acct.setCurrBal(acct.getCurrBal().subtract(amount));
        accountRepository.save(acct);

        Transaction t = Transaction.builder()
                .tranId(sequenceService.nextTransactionId())
                .typeCd(PAYMENT_TYPE_CD)
                .catCd(PAYMENT_CAT_CD)
                .source("BILLPAY")
                .description("BILL PAYMENT - ONLINE")
                .amount(amount.negate())
                .merchantId(0L)
                .merchantName("BILL PAYMENT")
                .cardNum(xref.getCardNum())
                .origTs(Instant.now())
                .procTs(Instant.now())
                .build();
        transactionRepository.save(t);

        return new BillPaymentResult(acctId, t.getTranId(), amount, acct.getCurrBal());
    }
}
