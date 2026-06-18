package com.accenture.carddemo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** DTOs for bill payment (COBIL00C equivalent). */
public final class BillPaymentDtos {

    private BillPaymentDtos() {}

    public record BillPaymentRequest(
            @NotNull @Positive BigDecimal amount) {
    }

    public record BillPaymentResult(
            Long acctId,
            String tranId,
            BigDecimal amountPaid,
            BigDecimal newBalance) {
    }
}
