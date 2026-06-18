package com.accenture.carddemo.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Transaction record. Source: TRANSACT / copybook CVTRA05Y (TRAN-RECORD).
 */
@Entity
@Table(name = "transaction", indexes = {
        @Index(name = "ix_transaction_card_num", columnList = "card_num")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transaction {

    /** TRAN-ID PIC X(16). */
    @Id
    @Column(name = "tran_id", length = 16)
    private String tranId;

    /** TRAN-TYPE-CD PIC X(02). */
    @Column(name = "type_cd", length = 2)
    private String typeCd;

    /** TRAN-CAT-CD PIC 9(04). */
    @Column(name = "cat_cd")
    private Integer catCd;

    /** TRAN-SOURCE PIC X(10). */
    @Column(name = "source", length = 10)
    private String source;

    /** TRAN-DESC PIC X(100). */
    @Column(name = "description", length = 100)
    private String description;

    /** TRAN-AMT PIC S9(09)V99. */
    @Column(name = "amount", precision = 11, scale = 2, nullable = false)
    private BigDecimal amount;

    /** TRAN-MERCHANT-ID PIC 9(09). */
    @Column(name = "merchant_id")
    private Long merchantId;

    @Column(name = "merchant_name", length = 50)
    private String merchantName;

    @Column(name = "merchant_city", length = 50)
    private String merchantCity;

    @Column(name = "merchant_zip", length = 10)
    private String merchantZip;

    /** TRAN-CARD-NUM PIC X(16). */
    @Column(name = "card_num", length = 16, nullable = false)
    private String cardNum;

    /** TRAN-ORIG-TS PIC X(26). */
    @Column(name = "orig_ts", nullable = false)
    private Instant origTs;

    /** TRAN-PROC-TS PIC X(26). */
    @Column(name = "proc_ts")
    private Instant procTs;
}
