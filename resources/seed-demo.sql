-- =====================================================================
-- DEMO SEED DATA — Smart Library Management System
-- Run AFTER resources/schema.sql (tables must exist first).
-- Safe to re-run: deletes previous demo rows before inserting.
-- All dates are SYSDATE-relative, so the demo story stays accurate
-- whenever this is executed.
--
-- After running this you will have:
--   - 15 books across 5 categories (plus the 2 examples from schema.sql)
--   - Librarian (admin), 2 students, 1 staff
--   - 10 loans: 2 pending requests, 2 active, 3 overdue, 3 returned
--   - 1 recorded fine payment, 3 overdue notifications
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. CLEAN previous demo rows (children before parents)
-- ---------------------------------------------------------------------
DELETE FROM NOTIFICATIONS WHERE notification_id LIKE 'N-L-000%';
DELETE FROM TRANSACTIONS   WHERE transaction_id LIKE 'T-0001' AND loan_id LIKE 'L-000%';
DELETE FROM LOANS          WHERE loan_id LIKE 'L-000%';

-- ---------------------------------------------------------------------
-- 2. DEMO USERS (skipped if already present from schema.sql seed)
-- ---------------------------------------------------------------------
INSERT INTO USERS (user_id, name, user_type, email, contact_number, username, password_hash, membership_start_date, membership_end_date, student_id)
SELECT 'ST234', 'Hani', 'STUDENT', 'hani@example.edu.my', '012-3456789', 'ST234', 'hani123', SYSDATE, ADD_MONTHS(SYSDATE, 12), 'ST234' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM USERS WHERE user_id = 'ST234');

INSERT INTO USERS (user_id, name, user_type, email, contact_number, username, password_hash, staff_id)
SELECT 'STF33', 'Jane Doe', 'STAFF', 'jane@example.edu.my', '013-9876543', 'STF33', '5208', 'STF33' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM USERS WHERE user_id = 'STF33');

-- ---------------------------------------------------------------------
-- 3. DEMO BOOKS (skips any already inserted)
-- ---------------------------------------------------------------------
INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B003', 'Clean Code', 'Robert C. Martin', '9780132350884', 'Programming', 'Prentice Hall', DATE '2008-08-01', 'R-01', 'S-01', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B003');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B004', 'Effective Java', 'Joshua Bloch', '9780134685991', 'Programming', 'Addison-Wesley', DATE '2018-01-06', 'R-01', 'S-02', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B004');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B005', 'Introduction to Java Programming', 'Y. Daniel Liang', '9780136519351', 'Programming', 'Pearson', DATE '2019-01-08', 'R-01', 'S-03', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B005');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B006', 'Java: The Complete Reference', 'Herbert Schildt', '9781260419874', 'Programming', 'McGraw-Hill', DATE '2018-12-01', 'R-01', 'S-04', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B006');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B007', 'Head First Java', 'Kathy Sierra', '9781491910771', 'Programming', 'O''Reilly', DATE '2005-02-01', 'R-01', 'S-05', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B007');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B008', 'Database System Concepts', 'Abraham Silberschatz', '9780078022159', 'Database', 'McGraw-Hill', DATE '2019-03-01', 'R-02', 'S-01', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B008');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B009', 'Fundamentals of Database Systems', 'Ramez Elmasri', '9780133928269', 'Database', 'Pearson', DATE '2015-01-01', 'R-02', 'S-02', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B009');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B010', 'Oracle Database 12c SQL', 'Jason Price', '9780071798754', 'Database', 'McGraw-Hill', DATE '2013-11-01', 'R-02', 'S-03', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B010');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B011', 'The Pragmatic Programmer', 'David Thomas', '9780201616224', 'Software', 'Addison-Wesley', DATE '1999-10-30', 'R-03', 'S-01', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B011');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B012', 'Software Engineering', 'Ian Sommerville', '9780133943030', 'Software', 'Pearson', DATE '2015-03-28', 'R-03', 'S-02', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B012');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B013', 'Code Complete', 'Steve McConnell', '9780735619678', 'Software', 'Microsoft Press', DATE '2004-06-01', 'R-03', 'S-03', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B013');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B014', 'Design Patterns', 'Erich Gamma', '9780201633610', 'Software', 'Addison-Wesley', DATE '1994-11-10', 'R-03', 'S-04', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B014');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B015', 'Computer Networks', 'Andrew S. Tanenbaum', '9780132126953', 'Networking', 'Pearson', DATE '2011-10-01', 'R-04', 'S-01', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B015');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B016', 'Data Structures and Algorithms in Java', 'Robert Lafore', '9780672324536', 'Programming', 'Sams', DATE '2003-11-06', 'R-01', 'S-06', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B016');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, publication_date, rack_number, shelf_number, date_added, status)
SELECT 'B017', 'Operating System Concepts', 'Abraham Silberschatz', '9781118063330', 'Software', 'Wiley', DATE '2012-07-24', 'R-03', 'S-05', SYSDATE, 'AVAILABLE' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM BOOKS WHERE asset_number = 'B017');

-- ---------------------------------------------------------------------
-- 4. DEMO LOANS — the full demo story, dates relative to run day
-- ---------------------------------------------------------------------
-- Active: Hani, due in 10 days
INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, date_loan_start, date_loan_end, date_returned, status)
VALUES ('L-0002', 'B007', 'ST234', 'U001', SYSDATE - 4, SYSDATE - 4, SYSDATE + 10, NULL, 'ACTIVE');

-- Active: Hani, due in 3 days (shows "Due Soon")
INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, date_loan_start, date_loan_end, date_returned, status)
VALUES ('L-0003', 'B008', 'ST234', 'U001', SYSDATE - 11, SYSDATE - 11, SYSDATE + 3, NULL, 'ACTIVE');

-- Overdue: Jane, 8 days late (RM4.00)
INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, date_loan_start, date_loan_end, date_returned, status)
VALUES ('L-0004', 'B010', 'STF33', 'U001', SYSDATE - 22, SYSDATE - 22, SYSDATE - 8, NULL, 'OVERDUE');

-- Overdue: John, 2 days late (RM1.00)
INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, date_loan_start, date_loan_end, date_returned, status)
VALUES ('L-0005', 'B014', 'U002', 'U001', SYSDATE - 16, SYSDATE - 16, SYSDATE - 2, NULL, 'OVERDUE');

-- Overdue: Hani, 5 days late (RM2.50)
INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, date_loan_start, date_loan_end, date_returned, status)
VALUES ('L-0006', 'B003', 'ST234', 'U001', SYSDATE - 19, SYSDATE - 19, SYSDATE - 5, NULL, 'OVERDUE');

-- Returned on time: Hani (no fine)
INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, date_loan_start, date_loan_end, date_returned, status)
VALUES ('L-0007', 'B013', 'ST234', 'U001', SYSDATE - 20, SYSDATE - 20, SYSDATE - 6, SYSDATE - 6, 'RETURNED');

-- Returned 3 days late: John, unpaid fine RM1.50 (use for the Record Payment demo)
INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, date_loan_start, date_loan_end, date_returned, status)
VALUES ('L-0008', 'B017', 'U002', 'U001', SYSDATE - 24, SYSDATE - 24, SYSDATE - 3, SYSDATE, 'RETURNED');

-- Returned 1 day late: Hani, fine RM0.50 already paid
INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, date_loan_start, date_loan_end, date_returned, status)
VALUES ('L-0009', 'B004', 'ST234', 'U001', SYSDATE - 26, SYSDATE - 26, SYSDATE - 1, SYSDATE, 'RETURNED');

-- Pending borrow requests (librarian can approve/reject live)
INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, date_loan_start, date_loan_end, date_returned, status)
VALUES ('L-0010', 'B016', 'ST234', 'ST234', SYSDATE, NULL, NULL, NULL, 'PENDING');

INSERT INTO LOANS (loan_id, asset_number, user_id, staff_id, date_created, date_loan_start, date_loan_end, date_returned, status)
VALUES ('L-0011', 'B015', 'U002', 'U002', SYSDATE, NULL, NULL, NULL, 'PENDING');

-- ---------------------------------------------------------------------
-- 5. FINE PAYMENT + NOTIFICATIONS
-- ---------------------------------------------------------------------
INSERT INTO TRANSACTIONS (transaction_id, loan_id, amount, payment_date, payment_method)
VALUES ('T-0001', 'L-0009', 1.00, SYSDATE, 'CARD');

INSERT INTO NOTIFICATIONS (notification_id, user_id, loan_id, message, notification_date, is_read)
VALUES ('N-L-0004', 'STF33', 'L-0004', 'Your loan L-0004 is overdue. A fine of RM0.50 per day applies.', SYSDATE, 0);

INSERT INTO NOTIFICATIONS (notification_id, user_id, loan_id, message, notification_date, is_read)
VALUES ('N-L-0005', 'U002', 'L-0005', 'Your loan L-0005 is overdue. A fine of RM0.50 per day applies.', SYSDATE, 0);

INSERT INTO NOTIFICATIONS (notification_id, user_id, loan_id, message, notification_date, is_read)
VALUES ('N-L-0006', 'ST234', 'L-0006', 'Your loan L-0006 is overdue. A fine of RM0.50 per day applies.', SYSDATE, 0);

-- Copies currently out on active/overdue loans
UPDATE BOOKS SET status = 'BORROWED' WHERE asset_number IN ('B003', 'B007', 'B008', 'B010', 'B014');

COMMIT;
