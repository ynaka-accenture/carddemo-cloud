package com.accenture.carddemo.domain;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Interest disclosure group. Source: DISCGRP / copybook CVTRA02Y (DIS-GROUP-RECORD).
 *
 * <p>Maps (account group id, transaction type, transaction category) to an
 * annual interest rate. Used by the interest-calculation batch (CBACT04C).</p>
 */
@Entity
@Table(name = "disclosure_group")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DisclosureGroup {

    @EmbeddedId
    private DisclosureGroupId id;

    /** DIS-INT-RATE PIC S9(04)V99. Annual percentage rate, e.g. 19.99. */
    @Column(name = "int_rate", precision = 6, scale = 2, nullable = false)
    private BigDecimal interestRate;

    @Embeddable
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    @EqualsAndHashCode
    public static class DisclosureGroupId implements Serializable {

        /** DIS-ACCT-GROUP-ID PIC X(10). */
        @Column(name = "acct_group_id", length = 10)
        private String acctGroupId;

        /** DIS-TRAN-TYPE-CD PIC X(02). */
        @Column(name = "tran_type_cd", length = 2)
        private String tranTypeCd;

        /** DIS-TRAN-CAT-CD PIC 9(04). */
        @Column(name = "tran_cat_cd")
        private Integer tranCatCd;
    }
}
