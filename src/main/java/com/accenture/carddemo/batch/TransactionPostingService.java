package com.accenture.carddemo.batch;

import com.accenture.carddemo.domain.Account;
import com.accenture.carddemo.domain.CardXref;
import com.accenture.carddemo.domain.Transaction;
import com.accenture.carddemo.repository.AccountRepository;
import com.accenture.carddemo.repository.CardXrefRepository;
import com.accenture.carddemo.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Daily transaction posting, re-implementing COBOL batch CBTRN02C.
 *
 * <p>Posts every unposted transaction (proc_ts is NULL) to its account: the
 * amount is added to the current balance and to the current-cycle debit/credit
 * buckets, then proc_ts is stamped so the record is not posted twice.</p>
 */
@Service
public class TransactionPostingService {

    private static final Logger log = LoggerFactory.getLogger(TransactionPostingService.class);

    private final TransactionRepository transactionRepository;
    private final CardXrefRepository cardXrefRepository;
    private final AccountRepository accountRepository;

    public TransactionPostingService(TransactionRepository transactionRepository,
                                     CardXrefRepository cardXrefRepository,
                                     AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.cardXrefRepository = cardXrefRepository;
        this.accountRepository = accountRepository;
    }

    public record Summary(int posted, int rejected) {
    }

    @Transactional
    public Summary run() {
        List<Transaction> unposted = transactionRepository.findAll().stream()
                .filter(t -> t.getProcTs() == null)
                .toList();

        int posted = 0;
        int rejected = 0;

        for (Transaction t : unposted) {
            CardXref xref = cardXrefRepository.findById(t.getCardNum()).orElse(null);
            if (xref == null) {
                log.warn("CBTRN02C: no xref for card {}, rejecting tran {}", t.getCardNum(), t.getTranId());
                rejected++;
                continue;
            }
            Account acct = accountRepository.findById(xref.getAcctId()).orElse(null);
            if (acct == null) {
                log.warn("CBTRN02C: account {} not found, rejecting tran {}", xref.getAcctId(), t.getTranId());
                rejected++;
                continue;
            }

            BigDecimal amt = t.getAmount();
            acct.setCurrBal(acct.getCurrBal().add(amt));
            if (amt.signum() >= 0) {
                acct.setCurrCycDebit(acct.getCurrCycDebit().add(amt));
            } else {
                acct.setCurrCycCredit(acct.getCurrCycCredit().add(amt.abs()));
            }
            accountRepository.save(acct);

            t.setProcTs(Instant.now());
            transactionRepository.save(t);
            posted++;
        }

        log.info("CBTRN02C: posted={}, rejected={}", posted, rejected);
        return new Summary(posted, rejected);
    }
}
