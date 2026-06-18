package com.accenture.carddemo.dto;

import com.accenture.carddemo.domain.Transaction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;

/** DTOs for transaction list/view/add (COTRN00C / COTRN01C / COTRN02C). */
public final class TransactionDtos {

    private TransactionDtos() {}

    public record TransactionView(
            String tranId,
            String typeCd,
            Integer catCd,
            String source,
            String description,
            BigDecimal amount,
            Long merchantId,
            String merchantName,
            String merchantCity,
            String merchantZip,
            String cardNum,
            Instant origTs,
            Instant procTs) {

        public static TransactionView from(Transaction t) {
            return new TransactionView(t.getTranId(), t.getTypeCd(), t.getCatCd(),
                    t.getSource(), t.getDescription(), t.getAmount(), t.getMerchantId(),
                    t.getMerchantName(), t.getMerchantCity(), t.getMerchantZip(),
                    t.getCardNum(), t.getOrigTs(), t.getProcTs());
        }
    }

    public record TransactionAddRequest(
            @NotBlank String cardNum,
            @NotBlank String typeCd,
            @NotNull Integer catCd,
            String source,
            String description,
            @NotNull @Positive BigDecimal amount,
            Long merchantId,
            String merchantName,
            String merchantCity,
            String merchantZip) {
    }
}
