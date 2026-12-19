package com.smartlibrary.view.book;

import com.smartlibrary.dao.BookDAO;
import com.smartlibrary.view.UiComponents;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.enums.BookStatus;
import javafx.geometry.Insets;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.List;

public class BookManagementView extends VBox {
    private static final String ALL_CATEGORIES = "All Categories";
    private static final String ALL_AVAILABILITY = "All Availability";

    private final BookDAO bookDAO = new BookDAO();

    private final TableView<BookRow> table = new TableView<>();
    private final ObservableList<BookRow> source = FXCollections.observableArrayList();
    private final FilteredList<BookRow> filtered = new FilteredList<>(source, row -> true);
    private final ComboBox<String> category = new ComboBox<>();
    private final ComboBox<String> availability = new ComboBox<>();
    private final Label paginationText = new Label();
    private final Label feedback = new Label();
    private List<Book> cachedBooks = new ArrayList<>();

    public BookManagementView(boolean librarian) {
        setPadding(new Insets(28));
        setSpacing(14);
        getChildren().add(UiComponents.pageHeading(
                librarian ? "Book Management" : "Book Catalog",
                librarian ? "Manage the library book collection" : "Search books available in the library"));

        TextField search = new TextField();
        search.setPromptText("Search by title, author or ISBN");
        HBox.setHgrow(search, Priority.ALWAYS);
        category.getItems().add(ALL_CATEGORIES);
        category.setValue(ALL_CATEGORIES);
        category.setPromptText("Category");

        availability.getItems().add(ALL_AVAILABILITY);
        availability.setValue(ALL_AVAILABILITY);
        availability.setPromptText("Availability");
        HBox filters = new HBox(8, search, category, availability);
        filters.getStyleClass().add("filter-bar");
        getChildren().add(filters);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setItems(filtered);
        table.getColumns().add(column("Asset Number", "asset"));
        table.getColumns().add(column("Title", "title"));
        table.getColumns().add(column("Author", "author"));
        table.getColumns().add(column("Category", "category"));
        table.getColumns().add(column("Status", "status"));
        UiComponents.setTableRows(table, 10);
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && table.getSelectionModel().getSelectedItem() != null) {
                showDetails(table.getSelectionModel().getSelectedItem().getBook());
            }
        });
        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().add(table);

        refreshBooks();

        Runnable applyFilter = () -> {
            String query = search.getText().trim().toLowerCase();
            String categoryValue = category.getValue();
            String availabilityValue = availability.getValue();
            filtered.setPredicate(row -> {
                boolean matchesText = query.isEmpty()
                        || row.getTitle().toLowerCase().contains(query)
                        || row.getAuthor().toLowerCase().contains(query)
                        || row.getIsbn().toLowerCase().contains(query)
                        || row.getAsset().toLowerCase().contains(query);
                boolean matchesCategory = ALL_CATEGORIES.equals(categoryValue)
                        || row.getCategory().equalsIgnoreCase(categoryValue);
                boolean matchesAvailability = ALL_AVAILABILITY.equals(availabilityValue)
                        || row.getStatus().equalsIgnoreCase(availabilityValue);
                return matchesText && matchesCategory && matchesAvailability;
            });
            paginationText.setText("Showing " + filtered.size() + " "
                    + (filtered.size() == 1 ? "book" : "books"));
        };
        search.textProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());
        category.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());
        availability.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());
        applyFilter.run();

        Button view = new Button("View Details");
        view.setOnAction(event -> {
            BookRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) showDetails(selected.getBook());
        });
        Button add = UiComponents.actionButton("Add Book");
        Button edit = new Button("Edit Book");
        Button delete = new Button("Delete Book");
        feedback.getStyleClass().add("muted");
        add.setOnAction(event -> openBookForm(null));
        edit.setOnAction(event -> {
            BookRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) openBookForm(selected.getBook());
        });
        delete.setOnAction(event -> deleteSelected());
        HBox actions = new HBox(8);
        actions.getStyleClass().add("table-actions");
        if (librarian) {
            Button issueLoan = UiComponents.actionButton("Issue Loan");
            issueLoan.setOnAction(event -> issueSelectedLoan());
            actions.getChildren().addAll(add, view, edit, delete, issueLoan);
        } else {
            Button requestBorrow = UiComponents.actionButton("Request Borrow");
            requestBorrow.setOnAction(event -> requestSelectedBorrow());
            actions.getChildren().addAll(view, requestBorrow);
        }
        HBox pagination = new HBox(10, paginationText);
        pagination.getStyleClass().add("pagination");
        HBox tableFooter = new HBox(10, actions, UiComponents.spacer(), pagination);
        tableFooter.getStyleClass().add("table-footer");
        tableFooter.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        getChildren().addAll(tableFooter, feedback);
    }

    private TableColumn<BookRow, String> column(String title, String property) {
        TableColumn<BookRow, String> column = new TableColumn<>(title);
        if ("Title".equals(title)) column.setPrefWidth(220);
        if ("Author".equals(title)) column.setPrefWidth(180);
        if ("Asset Number".equals(title)) column.setPrefWidth(120);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }

    private void refreshBooks() {
        feedback.setText("");
        try {
            cachedBooks = bookDAO.findAll();
        } catch (Exception e) {
            cachedBooks = new ArrayList<>();
            setFeedbackError("Could not load books from the database.");
        }

        source.clear();
        cachedBooks.forEach(book -> source.add(new BookRow(book)));

        // rebuild category choices from the current books so new categories show up
        String previousCategory = category.getValue();
        category.getItems().clear();
        category.getItems().add(ALL_CATEGORIES);
        for (Book book : cachedBooks) {
            String c = book.getCategory();
            if (c != null && !c.isBlank() && !category.getItems().contains(c)) {
                category.getItems().add(c);
            }
        }
        category.setValue(category.getItems().contains(previousCategory)
                ? previousCategory : ALL_CATEGORIES);
    }

    private Book selectedBook() {
        BookRow selected = table.getSelectionModel().getSelectedItem();
        return selected == null ? null : selected.getBook();
    }

    private Window owner() {
        return getScene() == null ? null : getScene().getWindow();
    }

    private boolean canDelete(Book book) {
        return book != null && (book.getStatus() == BookStatus.AVAILABLE || book.getStatus() == BookStatus.LOST);
    }

    private void deleteSelected() {
        Book book = selectedBook();
        if (book == null) {
            setFeedbackError("Select a book to delete first.");
            return;
        }
        // a borrowed copy must be returned before it can be deleted
        if (!canDelete(book)) {
            setFeedbackError("Only available or lost copies can be deleted. "
                    + "Borrowed books must be returned first.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete “" + book.getTitle() + "” (" + book.getAssetNumber() + ")?",
                ButtonType.CANCEL, ButtonType.OK);
        confirmation.initOwner(owner());
        confirmation.setHeaderText("Delete this physical copy?");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            if (bookDAO.delete(book.getAssetNumber())) {
                feedback.setText("Deleted “" + book.getTitle() + "”.");
                refreshBooks();
            } else {
                setFeedbackError("Delete failed — the book may have been removed already.");
                refreshBooks();
            }
        } catch (Exception e) {
            setFeedbackError("Could not reach the database. Please try again.");
        }
    }

    private void showDetails(Book book) {
        new BookDetailDialog(owner(), book).showAndWait();
    }

    private void requestSelectedBorrow() {
        BookRow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setFeedbackError("Select a book to request first.");
            return;
        }
        if (!"AVAILABLE".equals(selected.getStatus())) {
            setFeedbackError("“" + selected.getTitle() + "” is not available right now.");
            return;
        }
        new com.smartlibrary.view.loan.BorrowFormDialog(
                owner(), false, selected.getAsset()).showAndWait();
    }

    private void issueSelectedLoan() {
        BookRow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setFeedbackError("Select a book to issue first.");
            return;
        }
        if (!"AVAILABLE".equals(selected.getStatus())) {
            setFeedbackError("“" + selected.getTitle() + "” is not available right now.");
            return;
        }
        new com.smartlibrary.view.loan.BorrowFormDialog(
                owner(), true, selected.getAsset()).showAndWait();
        refreshBooks();
    }

    private void openBookForm(Book existing) {
        BookFormDialog dialog = new BookFormDialog(owner(), existing, (form, book) -> {
            try {
                boolean success = existing == null
                        ? bookDAO.insert(book)
                        : bookDAO.update(book);
                if (success) {
                    feedback.setText((existing == null ? "Added" : "Updated") + " "
                            + book.getTitle() + ".");
                    refreshBooks();
                    form.close();
                } else {
                    form.showError(existing == null
                            ? "Could not save the book — the asset number may already exist."
                            : "Could not save the book — it may have been changed by someone else.");
                    refreshBooks();
                }
            } catch (Exception e) {
                form.showError("Could not reach the database. Please try again.");
            }
        });
        dialog.showAndWait();
    }

    private void setFeedbackError(String message) {
        feedback.setText(message);
        feedback.setStyle("-fx-text-fill: #b42318;");
    }

    public static final class BookRow {
        private final Book book;
        private final String asset, title, author, isbn, category, status;
        public BookRow(Book book) {
            this.book = book;
            this.asset = book.getAssetNumber();
            this.title = book.getTitle();
            this.author = book.getAuthor();
            this.isbn = book.getIsbn();
            this.category = book.getCategory();
            this.status = book.getStatus().name();
        }
        public Book getBook() { return book; }
        public String getAsset() { return asset; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public String getIsbn() { return isbn; }
        public String getCategory() { return category; }
        public String getStatus() { return status; }
    }
}
