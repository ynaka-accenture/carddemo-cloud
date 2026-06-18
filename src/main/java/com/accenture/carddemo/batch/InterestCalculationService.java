package com.accenture.carddemo.batch;

import com.accenture.carddemo.domain.Account;
import com.accenture.carddemo.domain.DisclosureGroup;
import com.accenture.carddemo.domain.Transaction;
import com.accenture.carddemo.domain.TransactionCategoryBalance;
import com.accenture.carddemo.repository.AccountRepository;
import com.accenture.carddemo.repository.CardXrefRepository;
import com.accenture.carddemo.repository.DisclosureGroupRepository;
import com.accenture.carddemo.repository.TransactionCategoryBalanceRepository;
import com.accenture.carddemo.repository.TransactionRepository;
import com.accenture.carddemo.service.SequenceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/**
 * Interest calculation, re-implementing COBOL batch CBACT04C.
 *
 * <p><b>Algorithm (per original CBACT04C):</b> read TCATBAL ordered by account,
 * and for each transaction-category balance look up the annual rate from the
 * disclosure group (account group + tran type + tran category, falling back to
 * the {@code DEFAULT} group). Monthly interest for a category is
 * {@code balance * rate / 1200}. Accumulate per account; on an <em>account
 * control break</em> post one interest transaction and add the total interest
 * to the account balance.</p>
 *
 * <p><b>Defect fixed here (Claude Fable 5 finding):</b> the original CBACT04C
 * control-break logic placed the final-group posting inside an ELSE branch that
 * was unreachable at end-of-file, so the <em>last account</em>'s accumulated
 * interest was never posted. This implementation flushes the final account
 * explicitly after the read loop ends (see {@code flushAccount} call after the
 * loop), guaranteeing every account is posted exactly once.</p>
 */
@Service
public class InterestCalculationService {

    private static final Logger log = LoggerFactory.getLogger(InterestCalculationService.class);

    private static final BigDecimal MONTHS_BASIS = new BigDecimal("1200");
    private static final String DEFAULT_GROUP = "DEFAULT";
    private static final String INTEREST_TYPE_CD = "01";
    private static final int INTEREST_CAT_CD = 5;

    private final TransactionCategoryBalanceRepository tcatBalRepository;
    private final DisclosureGroupRepository disclosureGroupRepository;
    private final AccountRepository accountRepository;
    private final CardXrefRepository cardXrefRepository;
    private final TransactionRepository transactionRepository;
    private final SequenceService sequenceService;

    public InterestCalculationService(TransactionCategoryBalanceRepository tcatBalRepository,
                                      DisclosureGroupRepository disclosureGroupRepository,
                                      AccountRepository accountRepository,
                                      CardXrefRepository cardXrefRepository,
                                      TransactionRepository transactionRepository,
                                      SequenceService sequenceService) {
        this.tcatBalRepository = tcatBalRepository;
        this.disclosureGroupRepository = disclosureGroupRepository;
        this.accountRepository = accountRepository;
        this.cardXrefRepository = cardXrefRepository;
        this.transactionRepository = transactionRepository;
        this.sequenceService = sequenceService;
    }

    public record Summary(int accountsProcessed, int interestTransactionsPosted, BigDecimal totalInterest) {
    }

    @Transactional
    public Summary run() {
        // TCATBAL ordered by account, then type, then category (control key = acctId).
        List<TransactionCategoryBalance> balances = tcatBalRepository.findAll().stream()
                .sorted(Comparator
                        .comparing((TransactionCategoryBalance b) -> b.getId().getAcctId())
                        .thenComparing(b -> b.getId().getTypeCd())
                        .thenComparing(b -> b.getId().getCatCd()))
                .toList();

        int accountsProcessed = 0;
        int posted = 0;
        BigDecimal grandTotal = BigDecimal.ZERO;

        Long currentAcctId = null;
        BigDecimal acctInterest = BigDecimal.ZERO;

        for (TransactionCategoryBalance b : balances) {
            Long acctId = b.getId().getAcctId();

            // ---- Account control break ----
            if (currentAcctId != null && !currentAcctId.equals(acctId)) {
                if (flushAccount(currentAcctId, acctInterest)) {
                    posted++;
                    grandTotal = grandTotal.add(acctInterest);
                }
                accountsProcessed++;
                acctInterest = BigDecimal.ZERO;
            }
            currentAcctId = acctId;

            acctInterest = acctInterest.add(categoryInterest(acctId, b));
        }

        // ---- FINAL group flush (the CBACT04C defect fix) ----
        // Without this, the last account's interest is never posted.
        if (currentAcctId != null) {
            if (flushAccount(currentAcctId, acctInterest)) {
                posted++;
                grandTotal = grandTotal.add(acctInterest);
            }
            accountsProcessed++;
        }

        log.info("CBACT04C: accounts={}, interestTxns={}, totalInterest={}",
                accountsProcessed, posted, grandTotal);
        return new Summary(accountsProcessed, posted, grandTotal);
    }

    /** Monthly interest for one category balance, rounded to 2 dp (banker's-equivalent HALF_UP). */
    private BigDecimal categoryInterest(Long acctId, TransactionCategoryBalance b) {
        Account acct = accountRepository.findById(acctId).orElse(null);
        String groupId = (acct != null && acct.getGroupId() != null && !acct.getGroupId().isBlank())
                ? acct.getGroupId() : DEFAULT_GROUP;

        BigDecimal rate = lookupRate(groupId, b.getId().getTypeCd(), b.getId().getCatCd());
        if (rate.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return b.getBalance().multiply(rate)
                .divide(MONTHS_BASIS, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal lookupRate(String groupId, String typeCd, Integer catCd) {
        BigDecimal rate = findRate(groupId, typeCd, catCd);
        if (rate == null) {
            rate = findRate(DEFAULT_GROUP, typeCd, catCd);   // fall back to DEFAULT disclosure group
        }
        return rate != null ? rate : BigDecimal.ZERO;
    }

    private BigDecimal findRate(String groupId, String typeCd, Integer catCd) {
        var id = DisclosureGroup.DisclosureGroupId.builder()
                .acctGroupId(groupId).tranTypeCd(typeCd).tranCatCd(catCd).build();
        return disclosureGroupRepository.findById(id)
                .map(DisclosureGroup::getInterestRate)
                .orElse(null);
    }

    /** Posts one interest transaction and updates the account balance. Returns true if posted. */
    private boolean flushAccount(Long acctId, BigDecimal totalInterest) {
        if (totalInterest == null || totalInterest.signum() == 0) {
            return false;
        }
        Account acct = accountRepository.findById(acctId).orElse(null);
        if (acct == null) {
            log.warn("CBACT04C: account {} not found, skipping interest posting", acctId);
            return false;
        }

        String cardNum = cardXrefRepository.findFirstByAcctId(acctId)
                .map(x -> x.getCardNum()).orElse("0000000000000000");

        Transaction t = Transaction.builder()
                .tranId(sequenceService.nextTransactionId())
                .typeCd(INTEREST_TYPE_CD)
                .catCd(INTEREST_CAT_CD)
                .source("SYSTEM")
                .description("Int. for a/c " + acctId)
                .amount(totalInterest)
                .merchantId(0L)
                .merchantName("INTEREST CALCULATION")
                .cardNum(cardNum)
                .origTs(Instant.now())
                .procTs(Instant.now())
                .build();
        transactionRepository.save(t);

        acct.setCurrBal(acct.getCurrBal().add(totalInterest));
        accountRepository.save(acct);
        return true;
    }
}
