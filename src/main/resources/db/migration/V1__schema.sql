-- CardDemo Cloud schema. Derived from AWS CardDemo VSAM files / COBOL copybooks.

-- Transaction id generator (replaces sequential VSAM key assignment).
CREATE SEQUENCE tran_id_seq START WITH 1000000000000001 INCREMENT BY 1;

-- USRSEC / CSUSR01Y
CREATE TABLE sec_user (
    user_id        VARCHAR(8)   PRIMARY KEY,
    first_name     VARCHAR(20),
    last_name      VARCHAR(20),
    password_hash  VARCHAR(100) NOT NULL,
    user_type      VARCHAR(1)   NOT NULL
);

-- CUSTDAT / CVCUS01Y
CREATE TABLE customer (
    cust_id          BIGINT PRIMARY KEY,
    first_name       VARCHAR(25),
    middle_name      VARCHAR(25),
    last_name        VARCHAR(25),
    addr_line_1      VARCHAR(50),
    addr_line_2      VARCHAR(50),
    addr_line_3      VARCHAR(50),
    addr_state_cd    VARCHAR(2),
    addr_country_cd  VARCHAR(3),
    addr_zip         VARCHAR(10),
    phone_num_1      VARCHAR(15),
    phone_num_2      VARCHAR(15),
    ssn              VARCHAR(9),
    govt_issued_id   VARCHAR(20),
    dob              DATE,
    eft_account_id   VARCHAR(10),
    pri_card_hold_ind VARCHAR(1),
    fico_credit_score INTEGER
);

-- ACCTDAT / CVACT01Y
CREATE TABLE account (
    acct_id           BIGINT PRIMARY KEY,
    active_status     VARCHAR(1)     NOT NULL,
    curr_bal          NUMERIC(12,2)  NOT NULL,
    credit_limit      NUMERIC(12,2)  NOT NULL,
    cash_credit_limit NUMERIC(12,2)  NOT NULL,
    open_date         DATE,
    expiration_date   DATE,
    reissue_date      DATE,
    curr_cyc_credit   NUMERIC(12,2)  NOT NULL,
    curr_cyc_debit    NUMERIC(12,2)  NOT NULL,
    addr_zip          VARCHAR(10),
    group_id          VARCHAR(10)
);

-- CARDDAT / CVACT02Y
CREATE TABLE card (
    card_num        VARCHAR(16) PRIMARY KEY,
    acct_id         BIGINT      NOT NULL REFERENCES account(acct_id),
    cvv_cd          VARCHAR(3),
    embossed_name   VARCHAR(50),
    expiration_date DATE,
    active_status   VARCHAR(1)  NOT NULL
);

-- CCXREF / CVACT03Y
CREATE TABLE card_xref (
    card_num VARCHAR(16) PRIMARY KEY,
    cust_id  BIGINT NOT NULL REFERENCES customer(cust_id),
    acct_id  BIGINT NOT NULL REFERENCES account(acct_id)
);

-- TRANSACT / CVTRA05Y
CREATE TABLE transaction (
    tran_id       VARCHAR(16) PRIMARY KEY,
    type_cd       VARCHAR(2),
    cat_cd        INTEGER,
    source        VARCHAR(10),
    description   VARCHAR(100),
    amount        NUMERIC(11,2) NOT NULL,
    merchant_id   BIGINT,
    merchant_name VARCHAR(50),
    merchant_city VARCHAR(50),
    merchant_zip  VARCHAR(10),
    card_num      VARCHAR(16) NOT NULL,
    orig_ts       TIMESTAMP   NOT NULL,
    proc_ts       TIMESTAMP
);
CREATE INDEX ix_transaction_card_num ON transaction(card_num);
CREATE INDEX ix_transaction_proc_ts ON transaction(proc_ts);

-- TRANTYPE / CVTRA03Y
CREATE TABLE tran_type (
    type_cd   VARCHAR(2) PRIMARY KEY,
    type_desc VARCHAR(50)
);

-- TRANCATG / CVTRA04Y
CREATE TABLE tran_category (
    type_cd  VARCHAR(2)  NOT NULL,
    cat_cd   INTEGER     NOT NULL,
    cat_desc VARCHAR(50),
    PRIMARY KEY (type_cd, cat_cd)
);

-- DISCGRP / CVTRA02Y
CREATE TABLE disclosure_group (
    acct_group_id VARCHAR(10) NOT NULL,
    tran_type_cd  VARCHAR(2)  NOT NULL,
    tran_cat_cd   INTEGER     NOT NULL,
    int_rate      NUMERIC(6,2) NOT NULL,
    PRIMARY KEY (acct_group_id, tran_type_cd, tran_cat_cd)
);

-- TCATBAL / CVTRA01Y
CREATE TABLE tran_category_balance (
    acct_id BIGINT      NOT NULL,
    type_cd VARCHAR(2)  NOT NULL,
    cat_cd  INTEGER     NOT NULL,
    balance NUMERIC(11,2) NOT NULL,
    PRIMARY KEY (acct_id, type_cd, cat_cd)
);
