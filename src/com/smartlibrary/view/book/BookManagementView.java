package com.smartlibrary.view.book;

import com.smartlibrary.dao.BookDAO;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.enums.BookStatus;
import com.smartlibrary.service.BookSearch;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;
import javafx.util.StringConverter;

/** Catalog shared by the librarian and member screens. */
public class BookManagementView extends VBox implements AutoCloseable {
    private final BookDAO dao;
    private final boolean librarian;
    private final ObservableList<Book> books = FXCollections.observableArrayList();
    private final FilteredList<Book> filtered = new FilteredList<>(books);
    private final TableView<Book> table = new TableView<>();
    private final TextField search = new TextField();
    private final ComboBox<String> category = new ComboBox<>();
    private final ComboBox<BookStatus> availability = new ComboBox<>();
    private final Label feedback = new Label();
    private final SimpleBooleanProperty busy = new SimpleBooleanProperty();
    private final ExecutorService databaseWorker = Executors.newSingleThreadExecutor(work -> {
        Thread thread = new Thread(work, "book-catalog-jdbc");
        thread.setDaemon(true);
        return thread;
    });
    private boolean closed;

    public BookManagementView(boolean librarian) {
        this(new BookDAO(), librarian);
    }

    public BookManagementView(BookDAO dao, boolean librarian) {
        this.dao = dao;
        this.librarian = librarian;
        setSpacing(12);
        setPadding(new Insets(18));

        Label heading = new Label(librarian ? "Book Management" : "Book Catalog");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        search.setPromptText("Search by title, author or ISBN");
        search.setAccessibleText("Search books by title, author or ISBN");
        HBox.setHgrow(search, Priority.ALWAYS);
        category.setPromptText("All categories");
        category.setAccessibleText("Category");
        availability.setPromptText("All availability");
        availability.setAccessibleText("Availability");
        availability.getItems().addAll(BookStatus.values());
        availability.setConverter(new StringConverter<BookStatus>() {
            @Override
            public String toString(BookStatus status) {
                return status == null ? "" : switch (status) {
                    case AVAILABLE -> "Available";
                    case BORROWED -> "Borrowed";
                    case RESERVED -> "Reserved";
                    case LOST -> "Lost";
                };
            }

            @Override
            public BookStatus fromString(String text) { return BookStatus.valueOf(text); }
        });
        search.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        category.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        availability.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());

        Button clear = new Button("Clear filters");
        clear.setOnAction(event -> {
            search.clear();
            category.setValue(null);
            availability.setValue(null);
        });
        HBox filters = new HBox(8, search, category, availability, clear);
        setUpTable();

        Button refresh = new Button("Refresh");
        refresh.disableProperty().bind(busy);
        refresh.setOnAction(event -> refresh());
        Button details = new Button("View details");
        details.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        details.setOnAction(event -> showDetails(selectedBook()));
        HBox actions = new HBox(8, refresh, details);
        if (librarian) {
            Button add = new Button("Add book");
            Button edit = new Button("Edit book");
            Button delete = new Button("Delete book");
            add.disableProperty().bind(busy);
            edit.disableProperty().bind(busy.or(table.getSelectionModel().selectedItemProperty().isNull()));
            delete.disableProperty().bind(Bindings.createBooleanBinding(
                    () -> busy.get() || !canDelete(selectedBook()),
                    busy, table.getSelectionModel().selectedItemProperty()));
            add.setOnAction(event -> openForm(null));
            edit.setOnAction(event -> openForm(selectedBook()));
            delete.setOnAction(event -> deleteSelected());
            actions.getChildren().addAll(add, edit, delete);
        }

        Label count = new Label();
        count.textProperty().bind(Bindings.size(filtered).asString("%d matching copies"));
        feedback.setWrapText(true);
        getChildren().addAll(heading, filters, table, actions, count, feedback);
        VBox.setVgrow(table, Priority.ALWAYS);
        refresh();
    }

    private void setUpTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(List.of(
                column("Asset number", Book::getAssetNumber, 110),
                column("Title", Book::getTitle, 185),
                column("Author", Book::getAuthor, 145),
                column("ISBN", Book::getIsbn, 120),
                column("Category", Book::getCategory, 110),
                column("Status", book -> availability.getConverter().toString(book.getStatus()), 95)));
        SortedList<Book> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
        table.setPlaceholder(new Label("No matching books."));
        table.setRowFactory(view -> {
            TableRow<Book> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) { showDetails(row.getItem()); }
            });
            return row;
        });
    }

    private TableColumn<Book, String> column(String name, Function<Book, String> value, int width) {
        TableColumn<Book, String> column = new TableColumn<>(name);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }

    private void applyFilters() {
        String query = search.getText();
        String selectedCategory = category.getValue();
        BookStatus selectedStatus = availability.getValue();
        filtered.setPredicate(book -> BookSearch.matches(book, query, selectedCategory, selectedStatus));
    }

    public void refresh() {
        refresh("Catalog loaded.");
    }

    private void refresh(String successMessage) {
        if (busy.get() || closed) { return; }
        feedback.setText("Loading catalog…");
        runDatabase(dao::findAll, rows -> {
            String previous = category.getValue();
            books.setAll(rows);
            List<String> categories = rows.stream().map(Book::getCategory).distinct().sorted().toList();
            category.getItems().setAll(categories);
            category.setValue(categories.contains(previous) ? previous : null);
            feedback.setText(successMessage);
        }, error -> feedback.setText("Could not load books. " + errorMessage(error)));
    }

    private Book selectedBook() { return table.getSelectionModel().getSelectedItem(); }

    private Window owner() { return getScene().getWindow(); }

    private void showDetails(Book book) {
        if (book != null) { new BookDetailDialog(owner(), book).show(); }
    }

    private void openForm(Book existing) {
        if (!librarian || busy.get()) { return; }
        BookFormDialog form = new BookFormDialog(owner(), existing, (dialog, book) -> save(dialog, book, existing));
        form.show();
    }

    private void save(BookFormDialog form, Book book, Book existing) {
        // Keep the form open so a failed save leaves the entered values available.
        form.showProgress();
        runDatabase(() -> existing == null ? dao.insert(book) : dao.update(book, existing.getStatus()),
                changed -> {
                    if (changed) {
                        form.close();
                        refresh(existing == null ? "Book added." : "Book updated.");
                    } else {
                        form.showError("This book changed or was removed. Cancel, refresh and try again.");
                    }
                }, error -> form.showError(errorMessage(error)));
    }

    private boolean canDelete(Book book) {
        return book != null && (book.getStatus() == BookStatus.AVAILABLE || book.getStatus() == BookStatus.LOST);
    }

    private void deleteSelected() {
        Book book = selectedBook();
        if (!librarian || busy.get() || !canDelete(book)) { return; }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete “" + book.getTitle() + "” (" + book.getAssetNumber() + ")?",
                ButtonType.CANCEL, ButtonType.OK);
        confirmation.initOwner(owner());
        confirmation.setHeaderText("Delete this physical copy?");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) { return; }
        feedback.setText("Deleting book…");
        runDatabase(() -> dao.delete(book.getAssetNumber()),
                changed -> refresh(changed ? "Book deleted." : "Book could not be deleted. It may have changed."),
                error -> feedback.setText(errorMessage(error)));
    }

    private String errorMessage(Throwable error) {
        if (error instanceof SQLException sql) {
            return switch (sql.getErrorCode()) {
                case 1 -> "That asset number is already in use.";
                case 942, 904 -> "Check the Oracle BOOKS table and column names.";
                case 2292 -> "This copy has loan records and cannot be deleted.";
                case 0 -> sql.getSQLState() != null
                        ? "Check the JDBC driver and Oracle connection settings."
                        : sql.getMessage();
                default -> "Oracle operation failed (error " + sql.getErrorCode() + "). Check the database settings.";
            };
        }
        return "An unexpected error occurred. Try refreshing the catalog.";
    }

    private <T> void runDatabase(Callable<T> operation, Consumer<T> success, Consumer<Throwable> failure) {
        if (busy.get() || closed) { return; }
        busy.set(true);
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception { return operation.call(); }
        };
        task.setOnSucceeded(event -> {
            busy.set(false);
            if (!closed) { success.accept(task.getValue()); }
        });
        task.setOnFailed(event -> {
            busy.set(false);
            if (!closed) { failure.accept(task.getException()); }
        });
        databaseWorker.execute(task);
    }

    @Override
    public void close() {
        closed = true;
        databaseWorker.shutdown();
    }
}
