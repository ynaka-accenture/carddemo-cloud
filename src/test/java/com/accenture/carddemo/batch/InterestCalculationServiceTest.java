package com.accenture.carddemo.batch;

import com.accenture.carddemo.domain.Account;
import com.accenture.carddemo.domain.CardXref;
import com.accenture.carddemo.domain.DisclosureGroup;
import com.accenture.carddemo.domain.Transaction;
import com.accenture.carddemo.domain.TransactionCategoryBalance;
import com.accenture.carddemo.domain.TransactionCategoryBalance.TranCatBalId;
import com.accenture.carddemo.repository.AccountRepository;
import com.accenture.carddemo.repository.CardXrefRepository;
import com.accenture.carddemo.repository.DisclosureGroupRepository;
import com.accenture.carddemo.repository.TransactionCategoryBalanceRepository;
import com.accenture.carddemo.repository.TransactionRepository;
import com.accenture.carddemo.service.SequenceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Verifies CBACT04C interest calculation, with explicit focus on the control-break
 * defect found during Claude Fable 5 evaluation: the LAST account must be posted.
 */
@ExtendWith(MockitoExtension.class)
class InterestCalculationServiceTest {

    @Mock TransactionCategoryBalanceRepository tcatBalRepository;
    @Mock DisclosureGroupRepository disclosureGroupRepository;
    @Mock AccountRepository accountRepository;
    @Mock CardXrefRepository cardXrefRepository;
    @Mock TransactionRepository transactionRepository;
    @Mock SequenceService sequenceService;

    @InjectMocks InterestCalculationService service;

    private Account acct(long id, String group, String bal) {
        return Account.builder()
                .acctId(id).activeStatus("Y").groupId(group)
                .currBal(new BigDecimal(bal))
                .creditLimit(BigDecimal.ZERO).cashCreditLimit(BigDecimal.ZERO)
                .currCycCredit(BigDecimal.ZERO).currCycDebit(BigDecimal.ZERO)
                .build();
    }

    private TransactionCategoryBalance tcb(long acctId, String type, int cat, String bal) {
        return TransactionCategoryBalance.builder()
                .id(TranCatBalId.builder().acctId(acctId).typeCd(type).catCd(cat).build())
                .balance(new BigDecimal(bal))
                .build();
    }

    @BeforeEach
    void setup() {
        // 3 accounts; acct 13 is the LAST one (its interest was dropped by the COBOL bug).
        Map<Long, Account> accounts = Map.of(
                10000000011L, acct(10000000011L, "GOLD", "1500.00"),
                10000000012L, acct(10000000012L, "DEFAULT", "2000.00"),
                10000000013L, acct(10000000013L, "GOLD", "3000.00"));

        when(tcatBalRepository.findAll()).thenReturn(List.of(
                tcb(10000000011L, "01", 1, "1000.00"),
                tcb(10000000011L, "01", 2, "500.00"),
                tcb(10000000012L, "01", 1, "2000.00"),
                tcb(10000000013L, "01", 1, "3000.00")));

        lenient().when(accountRepository.findById(any()))
                .thenAnswer(inv -> Optional.ofNullable(accounts.get(inv.getArgument(0))));

        // Disclosure rates
        Map<String, String> rates = Map.of(
                "GOLD|01|1", "12.00",
                "GOLD|01|2", "15.00",
                "DEFAULT|01|1", "19.99");
        lenient().when(disclosureGroupRepository.findById(any())).thenAnswer(inv -> {
            DisclosureGroup.DisclosureGroupId id = inv.getArgument(0);
            String key = id.getAcctGroupId() + "|" + id.getTranTypeCd() + "|" + id.getTranCatCd();
            String r = rates.get(key);
            return r == null ? Optional.empty()
                    : Optional.of(DisclosureGroup.builder().id(id).interestRate(new BigDecimal(r)).build());
        });

        lenient().when(cardXrefRepository.findFirstByAcctId(any()))
                .thenAnswer(inv -> Optional.of(CardXref.builder()
                        .cardNum("4111111111110000").custId(1L).acctId(inv.getArgument(0)).build()));

        AtomicInteger seq = new AtomicInteger(1);
        lenient().when(sequenceService.nextTransactionId())
                .thenAnswer(inv -> String.format("%016d", seq.getAndIncrement()));
    }

    @Test
    void postsInterestForEveryAccountIncludingTheLast() {
        InterestCalculationService.Summary summary = service.run();

        ArgumentCaptor<Transaction> txnCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository, times(3)).save(txnCaptor.capture());

        List<Transaction> posted = txnCaptor.getAllValues();

        // Every account got exactly one interest transaction.
        assertThat(summary.accountsProcessed()).isEqualTo(3);
        assertThat(summary.interestTransactionsPosted()).isEqualTo(3);

        // acct 11 GOLD: 1000*12/1200 + 500*15/1200 = 10.00 + 6.25 = 16.25
        assertThat(amountFor(posted, 10000000011L)).isEqualByComparingTo("16.25");
        // acct 12 DEFAULT: 2000*19.99/1200 = 33.32 (HALF_UP)
        assertThat(amountFor(posted, 10000000012L)).isEqualByComparingTo("33.32");
        // acct 13 GOLD (LAST): 3000*12/1200 = 30.00  <-- the bug used to drop this
        assertThat(amountFor(posted, 10000000013L)).isEqualByComparingTo("30.00");

        // Grand total includes the final account.
        assertThat(summary.totalInterest()).isEqualByComparingTo("79.57");
    }

    private BigDecimal amountFor(List<Transaction> posted, long acctId) {
        return posted.stream()
                .filter(t -> t.getDescription().contains(String.valueOf(acctId)))
                .map(Transaction::getAmount)
                .findFirst()
                .orElseThrow(() -> new AssertionError("No interest transaction for account " + acctId));
    }
}
