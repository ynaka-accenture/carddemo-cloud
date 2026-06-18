package com.accenture.carddemo.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Customer master. Source: CUSTDAT / copybook CVCUS01Y (CUSTOMER-RECORD).
 */
@Entity
@Table(name = "customer")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {

    /** CUST-ID PIC 9(09). */
    @Id
    @Column(name = "cust_id")
    private Long custId;

    @Column(name = "first_name", length = 25)
    private String firstName;

    @Column(name = "middle_name", length = 25)
    private String middleName;

    @Column(name = "last_name", length = 25)
    private String lastName;

    @Column(name = "addr_line_1", length = 50)
    private String addrLine1;

    @Column(name = "addr_line_2", length = 50)
    private String addrLine2;

    @Column(name = "addr_line_3", length = 50)
    private String addrLine3;

    @Column(name = "addr_state_cd", length = 2)
    private String addrStateCd;

    @Column(name = "addr_country_cd", length = 3)
    private String addrCountryCd;

    @Column(name = "addr_zip", length = 10)
    private String addrZip;

    @Column(name = "phone_num_1", length = 15)
    private String phoneNum1;

    @Column(name = "phone_num_2", length = 15)
    private String phoneNum2;

    /** CUST-SSN PIC 9(09). */
    @Column(name = "ssn", length = 9)
    private String ssn;

    @Column(name = "govt_issued_id", length = 20)
    private String govtIssuedId;

    /** CUST-DOB-YYYY-MM-DD PIC X(10). */
    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "eft_account_id", length = 10)
    private String eftAccountId;

    /** CUST-PRI-CARD-HOLD-IND PIC X(01). */
    @Column(name = "pri_card_hold_ind", length = 1)
    private String priCardHoldInd;

    /** CUST-FICO-CREDIT-SCORE PIC 9(03). */
    @Column(name = "fico_credit_score")
    private Integer ficoCreditScore;
}
