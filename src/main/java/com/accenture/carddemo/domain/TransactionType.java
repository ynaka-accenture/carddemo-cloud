package com.accenture.carddemo.domain;

import jakarta.persistence.*;
import lombok.*;

/** Transaction type reference. Source: TRANTYPE / copybook CVTRA03Y. */
@Entity
@Table(name = "tran_type")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionType {

    /** TRAN-TYPE PIC X(02). */
    @Id
    @Column(name = "type_cd", length = 2)
    private String typeCd;

    /** TRAN-TYPE-DESC PIC X(50). */
    @Column(name = "type_desc", length = 50)
    private String typeDesc;
}
