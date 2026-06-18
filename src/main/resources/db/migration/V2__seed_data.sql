-- Demo seed data for CardDemo Cloud.
-- Login users (passwords are BCrypt-hashed):
--   ADMIN001 / Admin123   (type A = admin)
--   USER0001 / User1234   (type U = regular user)

INSERT INTO sec_user (user_id, first_name, last_name, password_hash, user_type) VALUES
('ADMIN001', 'Admin', 'User', '$2b$10$y42ucOGf2akfa5q5X61Q6Ob.riKyArfUL61pWtP9qRZkeTVvWZ9J6', 'A'),
('USER0001', 'Regular', 'User', '$2b$10$4psb3QleqaCkoTWNS46aV.IQNv4VqnF0iXKHVBByrvpaRiVb.tTD2', 'U');

-- Customers
INSERT INTO customer (cust_id, first_name, last_name, addr_line_1, addr_state_cd, addr_country_cd, addr_zip, phone_num_1, ssn, dob, fico_credit_score, pri_card_hold_ind) VALUES
(100000001, 'Taro',  'Yamada', '1-1 Minato',     'TK', 'JPN', '1050001', '0312345678', '111223333', DATE '1980-04-01', 720, 'Y'),
(100000002, 'Hanako','Suzuki', '2-2 Naka',       'KN', 'JPN', '2310001', '0455551212', '222334444', DATE '1975-09-15', 690, 'Y'),
(100000003, 'Ichiro','Tanaka', '3-3 Chuo',       'OS', 'JPN', '5400001', '0666667777', '333445555', DATE '1990-12-20', 760, 'Y');

-- Accounts (note group_id drives the interest disclosure lookup)
INSERT INTO account (acct_id, active_status, curr_bal, credit_limit, cash_credit_limit, open_date, expiration_date, curr_cyc_credit, curr_cyc_debit, addr_zip, group_id) VALUES
(10000000011, 'Y', 1500.00, 50000.00, 10000.00, DATE '2020-01-15', DATE '2028-01-31', 0.00, 0.00, '1050001', 'GOLD'),
(10000000012, 'Y', 2000.00, 30000.00,  5000.00, DATE '2019-06-01', DATE '2027-06-30', 0.00, 0.00, '2310001', 'DEFAULT'),
(10000000013, 'Y', 3000.00, 80000.00, 20000.00, DATE '2021-03-10', DATE '2029-03-31', 0.00, 0.00, '5400001', 'GOLD');

-- Cards
INSERT INTO card (card_num, acct_id, cvv_cd, embossed_name, expiration_date, active_status) VALUES
('4111111111110011', 10000000011, '123', 'TARO YAMADA',   DATE '2028-01-31', 'Y'),
('4111111111110012', 10000000012, '456', 'HANAKO SUZUKI', DATE '2027-06-30', 'Y'),
('4111111111110013', 10000000013, '789', 'ICHIRO TANAKA', DATE '2029-03-31', 'Y');

-- Cross reference
INSERT INTO card_xref (card_num, cust_id, acct_id) VALUES
('4111111111110011', 100000001, 10000000011),
('4111111111110012', 100000002, 10000000012),
('4111111111110013', 100000003, 10000000013);

-- Transaction type / category reference
INSERT INTO tran_type (type_cd, type_desc) VALUES
('01', 'Purchase / Interest'),
('02', 'Payment'),
('PY', 'Bill Payment');

INSERT INTO tran_category (type_cd, cat_cd, cat_desc) VALUES
('01', 1, 'Retail Purchase'),
('01', 2, 'Cash Advance'),
('01', 5, 'Interest'),
('PY', 1, 'Online Payment');

-- Interest disclosure groups (annual % rate)
INSERT INTO disclosure_group (acct_group_id, tran_type_cd, tran_cat_cd, int_rate) VALUES
('GOLD',    '01', 1, 12.00),
('GOLD',    '01', 2, 15.00),
('DEFAULT', '01', 1, 19.99),
('DEFAULT', '01', 2, 22.00);

-- Per-category balances = input to interest calc (CBACT04C).
-- Expected monthly interest (balance * rate / 1200, HALF_UP 2dp):
--   acct 11 (GOLD):    1000*12/1200=10.00 + 500*15/1200=6.25  => 16.25
--   acct 12 (DEFAULT): 2000*19.99/1200                        => 33.32
--   acct 13 (GOLD):    3000*12/1200                           => 30.00  <-- last account
INSERT INTO tran_category_balance (acct_id, type_cd, cat_cd, balance) VALUES
(10000000011, '01', 1, 1000.00),
(10000000011, '01', 2,  500.00),
(10000000012, '01', 1, 2000.00),
(10000000013, '01', 1, 3000.00);

-- A couple of existing (already posted) transactions
INSERT INTO transaction (tran_id, type_cd, cat_cd, source, description, amount, merchant_id, merchant_name, merchant_city, card_num, orig_ts, proc_ts) VALUES
('0000000000000001', '01', 1, 'POS', 'GROCERY STORE',    120.50, 900000001, 'FRESH MART',  'Tokyo',    '4111111111110011', TIMESTAMP '2026-06-01 10:00:00', TIMESTAMP '2026-06-01 23:00:00'),
('0000000000000002', '01', 1, 'POS', 'ELECTRONICS SHOP', 350.00, 900000002, 'TECH WORLD',  'Yokohama', '4111111111110012', TIMESTAMP '2026-06-02 14:30:00', TIMESTAMP '2026-06-02 23:00:00');

-- One unposted transaction to demonstrate the posting batch (CBTRN02C)
INSERT INTO transaction (tran_id, type_cd, cat_cd, source, description, amount, merchant_id, merchant_name, merchant_city, card_num, orig_ts, proc_ts) VALUES
('0000000000000003', '01', 1, 'POS', 'RESTAURANT',        80.00, 900000003, 'SUSHI BAR',   'Osaka',    '4111111111110013', TIMESTAMP '2026-06-17 19:00:00', NULL);
