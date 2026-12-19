Presentation Slide Requirements Use this 8-slide template for your final presentation. No.	Slide	What to include 1	Title Slide	•	Project Title •	Group Members (Names & IDs) 2	Problem & Objective	•	What problem are you solving? •	Main objectives of your system 3	System Overview	•	Short description of your system •	Target users 4	Main Features (Screenshot or List)	•	List 3–5 main features 5	Advanced Concepts Used	•	State the advanced concept(s) used (e.g., thread, socket, file I/O) •	Short explanation (1–2 lines only) 6	Demo Flow	•	Include 2–4 screenshots or simple workflow diagram 7	Conclusion	•	Summary of what your system can do •	Suggestions for improvement 8	Q&A	•	Thank you! •	Questions are welcome. 6.  Smart Library Management System JavaFX + OOP + Database A desktop system to manage borrowing, returns, and user records. REQUIRED FEATURES •	Book catalog (add/update/remove books) •	Borrowing and return tracking •	Late return alerts with fines calculation •	Search and filter books by author/title	ADVANCED CONCEPTS (COMPULSORY) •	JDBC (Oracle DB) for data persistence •	Multithreading for overdue book checks •	Observer pattern for notifications Smart Library Management System: Team Discussion Sheet What we're building A JavaFX desktop app for a library. A librarian manages books and members, records borrowing and returns, and the system automatically flags overdue books and calculates fines. All data is stored in an Oracle database. Users: Librarian/Admin (full access) and Member (search books, view and create own loans and fines) Main features (CRUD and more) Feature What it does Book catalog (CRUD) Add, view, update, delete books (title, author, category, ISBN, asset number) Member management (CRUD) Register, edit, remove members (Student or Staff) Borrow & return Pick member + book, set due date (14 days). Return frees the copy Late alerts + fines Late return = days late × RM0.50. Overdue books trigger alerts (Email) Search & filter Live search by title/author, filter by category/availability Dashboard Cards for total books, active loans, overdue count, plus alert panel (Recent activities) Compulsory advanced concepts (must show in slide 5) JDBC (Oracle): all data saved via DAO classes (BookDAO, MemberDAO, LoanDAO) Multithreading: background thread checks for overdue loans every X hours without freezing the UI (ScheduledExecutorService + Platform.runLater()) Observer pattern: when overdue is detected, it notifies listeners (dashboard alert, notification list, popup) OOP design Person (abstract) → Member (→ Student, Staff), Librarian: inheritance and polymorphism (different loan limits per type) Book, Loan, FineCalculator Observer: OverdueChecker (subject) → NotificationObservers Database tables BOOKS, MEMBERS, LOANS (FKs to books and members), NOTIFICATIONS (optional) Person UserID Name User Type (Librarian, Student, Public) Student ID or Staff ID Email address Contact Number Membership start date Membership end date Books Title Author ISBN Category Publisher Date of publication Asset Number Rack Number Shelf Number Date Added Status Loans Loan ID Asset Number Date Created Date Loan Start Date Loan End Date Returned TransactionID UserID FK StaffID FK Transaction Table TransactionID Amount Payment Method Screens Login → Dashboard → Book Management / Member Management → Borrow/Return → Overdue & Fines Role split (6 people) Person Role Responsibility 1 KM Database lead Oracle tables, DatabaseConnection, all DAO classes (JDBC) 6 Qaiyyum Threading + Observer Overdue checker thread, observer notifications, Overdue & Fines screen 2 ChengYe Book module Book model, Book CRUD screen, search and filter 3 Sarah Member module Person/Member/Student/Staff classes, Member CRUD screen, Login screen 4 Izhan Borrow/Return + fines Loan class, FineCalculator, Borrow/Return screen 6 Qaiyyum Dashboard + docs + UI Mockup Dashboard UI, navigation, charts, slides, screenshots, final testing

## User flow context

### Student flow
1. Login as **Student**.
2. View current loans and outstanding fine on the dashboard.
3. Search books and check availability.
4. Submit a borrow request from **My Loans**.
5. Track active, overdue, and returned loans.
6. Submit a return request.
7. View fine amount and payment status in **My Fines**.
8. Payment is handled only by the librarian.

### Librarian flow
1. Login as **Librarian**.
2. Manage books and student members.
3. Confirm or reject borrow requests.
4. Confirm returned books.
5. View overdue loans and calculated fines.
6. Record fine payments.
7. Run or schedule overdue checks.

### Main concept
- **Borrow & Return:** Handles loans and verifies borrow/return actions.
- **Overdue & Fines:** Displays overdue records and records payments.
- **My Loans:** Student loan records.
- **My Fines:** Student view-only fine records.

Project Presentation Assessment (20%)

Your presentation will be assessed by a demonstrator and a lecturer. Each criterion is scored on a scale of 1 (Poor) to 5 (Excellent).

Demonstrator (10%)

Criteria	Weight
System Functionality	6%
Code Readability	4%
Lecturer (10%)

Criteria	Weight
System Introduction & Design	2.5%
Appropriate Solution Choice	2.5%
Use of Technical Terms	1.5%
Content Relevance	1.5%
Presentation Delivery	1%
Time Management	0.5%
Language & Pronunciation	0.5%
Make sure your system works well, your code is clean and readable, and your presentation is clear, relevant and on time.