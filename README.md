# Smart Library Management System

![App preview](preview.jpg)

A JavaFX desktop application for managing a library's day-to-day operations: book catalog, members, borrowing with approval workflow, overdue tracking, and fine payments — backed by an Oracle database.

> Group project for Advanced Programming (Java OOP + JavaFX + JDBC).

## Demo Video

[![Watch the demo](https://img.youtube.com/vi/gc8DGX-DWQc/maxresdefault.jpg)](https://youtu.be/gc8DGX-DWQc)

## Features

- **Book catalog** — add, edit, delete and search books with live filtering by category and availability
- **Member management** — register students and staff, edit profiles, remove members
- **Borrow workflow** — students submit borrow requests; librarians approve or reject; 14-day loans
- **Returns** — librarians confirm returns at the counter; books become available again
- **Overdue & fines** — automatic overdue detection, RM0.50/day fines, payment recording
- **Dashboards** — live stats for librarians, personal loans and fines for members
- **Notifications** — overdue alerts per user, unread badge in the header

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 21+ |
| UI | JavaFX 23 (programmatic, no FXML) |
| Icons | Ikonli 12.3.1 (FontAwesome 5) |
| Database | Oracle Database (XE / FREEPDB1) |
| Driver | Oracle JDBC (`ojdbc11`) |
| Build | Plain `javac` via `run.bat` / `run.sh` — no Maven/Gradle |

## Getting Started

### Prerequisites

1. JDK 21 or newer
2. Oracle Database reachable (local XE/FREEPDB1 or remote)
3. The jars in `lib/` (JavaFX, Ikonli, ojdbc11)

### Setup

1. Clone the repository.
2. Copy `resources/db.properties.example` to `resources/db.properties` and fill in your database URL, username and password:

   ```properties
   db.url=jdbc:oracle:thin:@//localhost:1521/FREEPDB1
   db.username=your_user
   db.password=your_password
   ```

3. Initialise the schema once (tables + seed data):

   ```
   resources/schema.sql
   ```

4. Run the app:

   - Windows: double-click `run.bat` (or `cmd /c run.bat`)
   - Linux/macOS: `./run.sh`

The script compiles all sources into `bin/`, copies resources, and launches `com.smartlibrary.App`.

## Demo Accounts

| Username | Role |
|---|---|
| `admin` | Librarian |
| `TP012345` | Student |
| `STF33` | Staff |

(Passwords are set in `resources/schema.sql` seed data — see the project team for demo values.)

## Project Structure

```
src/com/smartlibrary/
├── App.java              # JavaFX entry point
├── model/                # Person, Member, Student, Staff, Librarian, Book, Loan, ...
│   └── enums/            # UserType, BookStatus, LoanStatus, PaymentMethod
├── dao/                  # BaseDAO interface + one DAO per table (JDBC)
├── service/              # Business rules: LoanService, FineService, FineCalculator,
│   │                     # OverdueCheckerService (background thread)
├── observer/             # Observer pattern for overdue alerts
├── util/                 # DatabaseConnection (singleton), PasswordHasher, SessionContext
└── view/                 # JavaFX screens (book, member, loan, overdue, dashboard)
```

## Architecture in One Line

JavaFX views → service layer (business rules) → DAO layer (JDBC PreparedStatements) → Oracle database.

## Team

| Module | Owner |
|---|---|
| Database & DAO layer | KM |
| Threading, Observer, Overdue & Fines screen | Qaiyyum |
| Book module | ChengYe |
| Member module & login | Sarah |
| Borrow/Return & fines logic | Izhan |

---

*Developed as a group assignment for the Advanced Programming course. Not intended for production use.*
