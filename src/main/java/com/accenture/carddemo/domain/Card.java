package com.accenture.carddemo.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Card master. Source: CARDDAT / copybook CVACT02Y (CARD-RECORD).
 */
@Entity
@Table(name = "card")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Card {

    /** CARD-NUM PIC X(16). */
    @Id
    @Column(name = "card_num", length = 16)
    private String cardNum;

    /** CARD-ACCT-ID PIC 9(11). */
    @Column(name = "acct_id", nullable = false)
    private Long acctId;

    /** CARD-CVV-CD PIC 9(03). */
    @Column(name = "cvv_cd", length = 3)
    private String cvvCd;

    /** CARD-EMBOSSED-NAME PIC X(50). */
    @Column(name = "embossed_name", length = 50)
    private String embossedName;

    /** CARD-EXPIRAION-DATE PIC X(10). */
    @Column(name = "expiration_date")
    private LocalDate expirationDate;

    /** CARD-ACTIVE-STATUS PIC X(01). */
    @Column(name = "active_status", length = 1, nullable = false)
    private String activeStatus;
}
