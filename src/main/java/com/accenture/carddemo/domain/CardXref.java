package com.accenture.carddemo.domain;

import jakarta.persistence.*;
import lombok.*;

/**
 * Card / Account / Customer cross-reference. Source: CCXREF / copybook CVACT03Y.
 */
@Entity
@Table(name = "card_xref")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CardXref {

    /** XREF-CARD-NUM PIC X(16). */
    @Id
    @Column(name = "card_num", length = 16)
    private String cardNum;

    /** XREF-CUST-ID PIC 9(09). */
    @Column(name = "cust_id", nullable = false)
    private Long custId;

    /** XREF-ACCT-ID PIC 9(11). */
    @Column(name = "acct_id", nullable = false)
    private Long acctId;
}
