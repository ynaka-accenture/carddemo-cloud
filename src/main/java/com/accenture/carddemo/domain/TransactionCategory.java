package com.accenture.carddemo.domain;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/** Transaction category reference. Source: TRANCATG / copybook CVTRA04Y. */
@Entity
@Table(name = "tran_category")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionCategory {

    @EmbeddedId
    private TranCategoryId id;

    /** TRAN-CAT-TYPE-DESC PIC X(50). */
    @Column(name = "cat_desc", length = 50)
    private String catDesc;

    @Embeddable
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    @EqualsAndHashCode
    public static class TranCategoryId implements Serializable {

        /** TRAN-TYPE-CD PIC X(02). */
        @Column(name = "type_cd", length = 2)
        private String typeCd;

        /** TRAN-CAT-CD PIC 9(04). */
        @Column(name = "cat_cd")
        private Integer catCd;
    }
}
