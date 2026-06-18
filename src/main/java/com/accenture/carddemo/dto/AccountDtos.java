package com.accenture.carddemo.dto;

import com.accenture.carddemo.domain.Account;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/** DTOs for account view/update (COACTVWC / COACTUPC equivalents). */
public final class AccountDtos {

    private AccountDtos() {}

    public record AccountView(
            Long acctId,
            String activeStatus,
            BigDecimal currBal,
            BigDecimal creditLimit,
            BigDecimal cashCreditLimit,
            LocalDate openDate,
            LocalDate expirationDate,
            LocalDate reissueDate,
            BigDecimal currCycCredit,
            BigDecimal currCycDebit,
            String addrZip,
            String groupId) {

        public static AccountView from(Account a) {
            return new AccountView(a.getAcctId(), a.getActiveStatus(), a.getCurrBal(),
                    a.getCreditLimit(), a.getCashCreditLimit(), a.getOpenDate(),
                    a.getExpirationDate(), a.getReissueDate(), a.getCurrCycCredit(),
                    a.getCurrCycDebit(), a.getAddrZip(), a.getGroupId());
        }
    }

    /** Editable fields only (mirrors COACTUPC update screen). */
    public record AccountUpdateRequest(
            @NotNull String activeStatus,
            @NotNull BigDecimal creditLimit,
            @NotNull BigDecimal cashCreditLimit,
            LocalDate expirationDate,
            LocalDate reissueDate,
            String addrZip,
            String groupId) {
    }
}
