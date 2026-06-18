package com.accenture.carddemo.domain;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Per-category accumulated balance. Source: TCATBAL / copybook CVTRA01Y
 * (TRAN-CAT-BAL-RECORD). This is the sequential input to interest calc (CBACT04C).
 */
@Entity
@Table(name = "tran_category_balance")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionCategoryBalance {

    @EmbeddedId
    private TranCatBalId id;

    /** TRAN-CAT-BAL PIC S9(09)V99. */
    @Column(name = "balance", precision = 11, scale = 2, nullable = false)
    private BigDecimal balance;

    @Embeddable
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    @EqualsAndHashCode
    public static class TranCatBalId implements Serializable {

        /** TRANCAT-ACCT-ID PIC 9(11). */
        @Column(name = "acct_id")
        private Long acctId;

        /** TRANCAT-TYPE-CD PIC X(02). */
        @Column(name = "type_cd", length = 2)
        private String typeCd;

        /** TRANCAT-CD PIC 9(04). */
        @Column(name = "cat_cd")
        private Integer catCd;
    }
}
