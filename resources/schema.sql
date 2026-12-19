-- --------------------------------------------------------------------
-- 1. DROP EXISTING TABLES (For testing)
-- --------------------------------------------------------------------
BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE NOTIFICATIONS CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE TRANSACTIONS CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE LOANS CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE BOOKS CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE USERS CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/

-- --------------------------------------------------------------------
-- 2. CREATE TABLES
-- --------------------------------------------------------------------

-- Table: USERS (Inheritance hierarchy: Person -> Member / Student / Staff / Librarian)
CREATE TABLE USERS (
    user_id                VARCHAR2(50) PRIMARY KEY,
    name                   VARCHAR2(100) NOT NULL,
    user_type              VARCHAR2(20) NOT NULL,
    email                  VARCHAR2(100) UNIQUE NOT NULL,
    contact_number         VARCHAR2(20),
    username               VARCHAR2(50) UNIQUE,
    password_hash          VARCHAR2(255),
    membership_start_date  DATE,
    membership_end_date    DATE,
    student_id             VARCHAR2(50),
    staff_id               VARCHAR2(50),
    CONSTRAINT chk_user_type CHECK (user_type IN ('LIBRARIAN', 'STUDENT', 'STAFF', 'PUBLIC'))
);

-- Table: BOOKS
CREATE TABLE BOOKS (
    asset_number      VARCHAR2(50) PRIMARY KEY,
    title             VARCHAR2(200) NOT NULL,
    author            VARCHAR2(100) NOT NULL,
    isbn              VARCHAR2(20) NOT NULL,
    category          VARCHAR2(50),
    publisher         VARCHAR2(100),
    publication_date  DATE,
    rack_number       VARCHAR2(20),
    shelf_number      VARCHAR2(20),
    date_added        DATE DEFAULT SYSDATE,
    status            VARCHAR2(20) DEFAULT 'AVAILABLE',
    CONSTRAINT chk_book_status CHECK (status IN ('AVAILABLE', 'BORROWED', 'RESERVED', 'LOST'))
);

-- Table: LOANS
CREATE TABLE LOANS (
    loan_id           VARCHAR2(50) PRIMARY KEY,
    asset_number      VARCHAR2(50) NOT NULL,
    user_id           VARCHAR2(50) NOT NULL,
    staff_id          VARCHAR2(50) NOT NULL,
    date_created      DATE DEFAULT SYSDATE,
    date_loan_start   DATE NOT NULL,
    date_loan_end     DATE NOT NULL,
    date_returned     DATE,
    status            VARCHAR2(20) DEFAULT 'ACTIVE',
    CONSTRAINT fk_loan_book    FOREIGN KEY (asset_number) REFERENCES BOOKS(asset_number),
    CONSTRAINT fk_loan_user    FOREIGN KEY (user_id) REFERENCES USERS(user_id),
    CONSTRAINT fk_loan_staff   FOREIGN KEY (staff_id) REFERENCES USERS(user_id),
    CONSTRAINT chk_loan_status CHECK (status IN ('ACTIVE', 'RETURNED', 'OVERDUE'))
);

-- Table: TRANSACTIONS (Late Fine Payments)
CREATE TABLE TRANSACTIONS (
    transaction_id  VARCHAR2(50) PRIMARY KEY,
    loan_id         VARCHAR2(50) NOT NULL,
    amount          NUMBER(8, 2) NOT NULL,
    payment_date    DATE DEFAULT SYSDATE,
    payment_method  VARCHAR2(20) NOT NULL,
    CONSTRAINT fk_tx_loan   FOREIGN KEY (loan_id) REFERENCES LOANS(loan_id),
    CONSTRAINT chk_pay_mode CHECK (payment_method IN ('CASH', 'ONLINE_BANKING', 'CARD'))
);

-- Table: NOTIFICATIONS
CREATE TABLE NOTIFICATIONS (
    notification_id    VARCHAR2(50) PRIMARY KEY,
    user_id            VARCHAR2(50) NOT NULL,
    loan_id            VARCHAR2(50),
    message            VARCHAR2(500) NOT NULL,
    notification_date  DATE DEFAULT SYSDATE,
    is_read            NUMBER(1) DEFAULT 0,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES USERS(user_id),
    CONSTRAINT fk_notif_loan FOREIGN KEY (loan_id) REFERENCES LOANS(loan_id)
);

-- --------------------------------------------------------------------
-- 3. INITIAL SEED DATA (For Immediate Testing)
-- --------------------------------------------------------------------

-- Default Librarian / Admin (Username: admin, Password: password123)
INSERT INTO USERS (user_id, name, user_type, email, contact_number, username, password_hash, staff_id)
VALUES ('U001', 'Admin Librarian', 'LIBRARIAN', 'admin@example.edu.my', '012-3456789', 'admin', 'password123', 'LIB001');

-- Sample Student Member
INSERT INTO USERS (user_id, name, user_type, email, contact_number, username, password_hash, membership_start_date, membership_end_date, student_id)
VALUES ('U002', 'John Doe', 'STUDENT', 'johndoe@example.edu.my', '013-456789', 'TP012345', 'password123', SYSDATE, ADD_MONTHS(SYSDATE, 12), 'TP012345');

-- Sample Books
INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, rack_number, shelf_number, status)
VALUES ('B001', 'Example Book', 'Jane Doe', '123456789', 'Computer Science', 'My Publishing Sdn. Bhd.', 'R-01', 'S-03', 'AVAILABLE');

INSERT INTO BOOKS (asset_number, title, author, isbn, category, publisher, rack_number, shelf_number, status)
VALUES ('B002', 'Example Book 2', 'Mark Doe', '987654321', 'Computer Science', 'Alt Publishing International', 'R-01', 'S-04', 'AVAILABLE');

COMMIT;