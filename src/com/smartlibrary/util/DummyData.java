package com.smartlibrary.util;

import com.smartlibrary.model.Book;
import com.smartlibrary.model.Member;
import com.smartlibrary.model.Student;
import com.smartlibrary.model.enums.BookStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Temporary frontend data. Replace these methods with DAO calls later.
 */
public final class DummyData {
    private DummyData() {}

    public static String totalBooks() { return "1,248"; }
    public static String activeLoans() { return "86"; }
    public static String overdueBooks() { return "12"; }
    public static String totalMembers() { return "342"; }
    public static String outstandingFines() { return "RM42.50"; }
    public static String memberOutstandingFines() { return "RM4.00"; }

    private static final List<Book> BOOKS = new ArrayList<>(List.of(
            book("BK-001", "Clean Code", "Robert C. Martin", "Programming", BookStatus.AVAILABLE),
            book("BK-002", "Java Basics", "Herbert Schildt", "Programming", BookStatus.BORROWED),
            book("BK-003", "The Pragmatic Programmer", "David Thomas", "Software", BookStatus.AVAILABLE),
            book("BK-004", "Database Systems", "Ramez Elmasri", "Database", BookStatus.AVAILABLE)
    ));

    private static final List<Member> MEMBERS = new ArrayList<>(List.of(
            student("STU-001", "Sample Student", "student@example.com", "STU001"),
            student("STU-002", "Another Student", "student2@example.com", "STU002")
    ));

    private static final List<Overdue> OVERDUES = new ArrayList<>(List.of(
            new Overdue("L-0042", "Sample Student", "Clean Code", "8", "RM4.00", "Unpaid"),
            new Overdue("L-0045", "Sample Staff", "Java Basics", "3", "RM1.50", "Unpaid"),
            new Overdue("L-0047", "Another Student", "Database Systems", "2", "RM1.00", "Paid")
    ));

    private static final List<LoanRecord> LOANS = new ArrayList<>(List.of(
            new LoanRecord("L-0042", "Sample Student", "Clean Code",
                    "04 Nov 2026", "18 Nov 2026", "-", "Active"),
            new LoanRecord("L-0043", "Sample Staff", "Java Basics",
                    "01 Nov 2026", "15 Nov 2026", "-", "Overdue"),
            new LoanRecord("L-0044", "Another Student", "Database Systems",
                    "20 Oct 2026", "03 Nov 2026", "08 Nov 2026", "Returned")
    ));

    public static List<Book> books() {
        return new ArrayList<>(BOOKS);
    }

    public static List<Member> members() {
        return new ArrayList<>(MEMBERS);
    }

    public static List<Activity> activities() {
        return List.of(
                new Activity("Book borrowed", "Sample Member - Clean Code", "Today, 10:30 AM", "Completed"),
                new Activity("Member registered", "Sample Member", "Today, 09:45 AM", "Completed"),
                new Activity("Loan overdue", "Sample Member - Java Basics", "Yesterday, 04:20 PM", "Alert"),
                new Activity("Fine payment recorded", "Sample Member - RM4.00", "Yesterday, 02:10 PM", "Completed")
        );
    }

    public static List<Overdue> overdueLoans() {
        return new ArrayList<>(OVERDUES);
    }

    public static List<String> borrowMembers() {
        return List.of("Sample Student (STU-001)", "Another Student (STU-002)");
    }

    public static List<String> availableBooks() {
        return List.of("BK-001 - Clean Code", "BK-003 - The Pragmatic Programmer");
    }

    public static List<LoanPreview> memberLoans() {
        return List.of(
                new LoanPreview("Clean Code", "23 Nov 2026", "Active"),
                new LoanPreview("Java Basics", "14 Nov 2026", "Due soon")
        );
    }

    public static String loanStartDate() { return "11 Nov 2026"; }
    public static String loanDueDate() { return "25 Nov 2026"; }
    public static String returnBook() { return "Clean Code"; }
    public static String returnMember() { return "Sample Student"; }
    public static String returnDueDate() { return "03 Nov 2026"; }
    public static String returnDaysLate() { return "8"; }
    public static String returnFine() { return "RM4.00"; }

    public static List<LoanRecord> loanRecords() {
        return new ArrayList<>(LOANS);
    }

    public static void addBook(Book book) {
        BOOKS.removeIf(item -> item.getAssetNumber().equals(book.getAssetNumber()));
        BOOKS.add(book);
    }

    public static void removeBook(String assetNumber) {
        BOOKS.removeIf(item -> item.getAssetNumber().equals(assetNumber));
    }

    public static void addMember(Member member) {
        MEMBERS.removeIf(item -> item.getUserId().equals(member.getUserId()));
        MEMBERS.add(member);
    }

    public static void removeMember(String userId) {
        MEMBERS.removeIf(item -> item.getUserId().equals(userId));
    }

    public static void addLoan(LoanRecord record) {
        LOANS.add(0, record);
    }

    public static void returnLoan(String loanId, String returnDate) {
        LoanRecord record = LOANS.stream()
                .filter(item -> item.getLoanId().equals(loanId))
                .findFirst()
                .orElse(null);
        if (record != null) record.markReturned(returnDate);
    }

    public static void recordPayment(String loanId) {
        OVERDUES.stream()
                .filter(item -> item.getLoanId().equals(loanId))
                .findFirst()
                .ifPresent(item -> item.setPaymentStatus("Paid"));
    }

    private static Book book(String asset, String title, String author,
                             String category, BookStatus status) {
        return new Book(asset, title, author, "9780000000000", category,
                "Sample Publisher", LocalDate.of(2020, 1, 1), "Rack A", "Shelf 1",
                LocalDate.now(), status);
    }

    private static Student student(String id, String name, String email, String studentId) {
        return new Student(id, name, email, "012-0000000", id.toLowerCase(),
                "demo", LocalDate.now(), null, studentId);
    }

    public static final class Activity {
        private final String action, subject, dateTime, status;

        public Activity(String action, String subject, String dateTime, String status) {
            this.action = action;
            this.subject = subject;
            this.dateTime = dateTime;
            this.status = status;
        }

        public String getAction() { return action; }
        public String getSubject() { return subject; }
        public String getDateTime() { return dateTime; }
        public String getStatus() { return status; }
    }

    public static final class Overdue {
        private final String loanId, member, book, daysLate, fine;
        private String paymentStatus;

        public Overdue(String loanId, String member, String book, String daysLate,
                       String fine, String paymentStatus) {
            this.loanId = loanId;
            this.member = member;
            this.book = book;
            this.daysLate = daysLate;
            this.fine = fine;
            this.paymentStatus = paymentStatus;
        }

        public String getLoanId() { return loanId; }
        public String getMember() { return member; }
        public String getBook() { return book; }
        public String getDaysLate() { return daysLate; }
        public String getFine() { return fine; }
        public String getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    }

    public static final class LoanPreview {
        private final String book, dueDate, status;

        public LoanPreview(String book, String dueDate, String status) {
            this.book = book;
            this.dueDate = dueDate;
            this.status = status;
        }

        public String getBook() { return book; }
        public String getDueDate() { return dueDate; }
        public String getStatus() { return status; }
    }

    public static final class LoanRecord {
        private final String loanId, memberName, bookTitle, borrowDate, dueDate;
        private String returnDate, status;

        public LoanRecord(String loanId, String memberName, String bookTitle,
                          String borrowDate, String dueDate, String returnDate, String status) {
            this.loanId = loanId;
            this.memberName = memberName;
            this.bookTitle = bookTitle;
            this.borrowDate = borrowDate;
            this.dueDate = dueDate;
            this.returnDate = returnDate;
            this.status = status;
        }

        public String getLoanId() { return loanId; }
        public String getMemberName() { return memberName; }
        public String getBookTitle() { return bookTitle; }
        public String getBorrowDate() { return borrowDate; }
        public String getDueDate() { return dueDate; }
        public String getReturnDate() { return returnDate; }
        public String getStatus() { return status; }
        public void markReturned(String date) {
            this.returnDate = date;
            this.status = "Returned";
        }
    }
}
