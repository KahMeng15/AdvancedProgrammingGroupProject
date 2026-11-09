# Book Module ChengYe

Each catalog record represents one physical copy. Its asset number is the primary key and stays the same when the record is edited. Multiple copies can share an ISBN. The catalog also records the publisher, publication date, rack and shelf numbers, date added, and availability status.

- `BookManagementView` uses JavaFX. Librarians can add, view, edit, and delete books. Members can browse the catalog and view book details. Search results update as users type a title, author, or ISBN, and users can combine category and availability filters.
- `BookDAO` reads and writes the `BOOKS` table through JDBC. It binds SQL parameters with `PreparedStatement` and closes connections, statements, and result sets with try-with-resources. The view runs database operations in the background and reloads the catalog after each successful write.
- New copies default to `AVAILABLE`. Librarians can change a copy's status between `AVAILABLE` and `LOST`. The loan module manages `BORROWED` and `RESERVED`, and librarians can still edit those copies' catalog details. Saving checks the original status so an older form cannot overwrite a newer loan status.

## Run Locally

1. Install JDK 17 and the JavaFX 17 SDK for your platform. Obtain `ojdbc11.jar`.
2. Run [database/books.sql](database/books.sql) in an empty Oracle development schema. This is a proposed table definition based on the project skeleton. Before integration, ask KM to confirm the table and column names, types, status values, and connection settings. If the team already has a `BOOKS` table, compare its definition and adapt `BookDAO` as needed.
3. Set `SMART_LIBRARY_DB_URL`, `SMART_LIBRARY_DB_USER`, and `SMART_LIBRARY_DB_PASSWORD`. An example URL is `jdbc:oracle:thin:@//localhost:1521/XEPDB1`. Ask KM for the team's actual host and service name.
4. Compile and launch from the project root. These commands are for macOS and Linux. Windows uses a semicolon as the classpath separator.

```bash
JFX_LIB=/path/to/javafx-sdk-17/lib
OJDBC_JAR=/path/to/ojdbc11.jar
mkdir -p bin
javac -encoding UTF-8 --module-path "$JFX_LIB" --add-modules javafx.controls \
  -d bin $(find src -name '*.java')
java --module-path "$JFX_LIB" --add-modules javafx.controls \
  -cp "bin:$OJDBC_JAR" com.smartlibrary.view.book.BookCatalogApp --librarian
```

The standalone launcher is for development and demos. Omit `--librarian` to open the member view. When wiring the screen into team navigation, get the librarian flag from the authenticated session and pass it to `new BookManagementView(isLibrarian)`. Place the view in the `MainLayout` content area and call `close()` when leaving it. Call `refresh()` to reload availability after a borrow or return.

## Database Integration and Testing

- The original `BookDAO`, `DatabaseConnection`, and `LoanDAO` were placeholders. This module implements the catalog's JDBC operations and connection setup. KM still needs to confirm the team's Oracle service, database account, and final schema.
- Define `LOANS.ASSET_NUMBER` as a foreign key to `BOOKS.ASSET_NUMBER` and use Oracle's default restrictive delete behavior to preserve loan history. The book detail view can show borrowing history once `LoanDAO` provides a lookup by asset number.
- The full project compiled with JDK 17 and JavaFX 17. JDBC checks in H2 Oracle compatibility mode covered reading and writing records, duplicate asset numbers, separate copies with the same ISBN, foreign key protection, and edits made after a status change. JavaFX checks covered adding, viewing, editing, deleting, searching and filtering, and the member view. Testing against the team's Oracle instance is pending.

## Demo Walkthrough

In librarian mode, add two copies with the same ISBN and different asset numbers. Search by author or title and apply category and availability filters. Open a record to view its details, edit its shelf location, and refresh the catalog. Delete a test copy with no loan history. Relaunch in member mode to show the read-only catalog.
