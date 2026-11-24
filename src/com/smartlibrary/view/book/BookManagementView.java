package com.smartlibrary.view.book;

import com.smartlibrary.view.UiComponents;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.enums.BookStatus;
import com.smartlibrary.util.DummyData;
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

public class BookManagementView extends VBox implements AutoCloseable {
    private TableView<BookRow> currentTable;
    private Runnable refreshBooks = () -> {};
    private Runnable applyBookFilter = () -> {};

    public BookManagementView(boolean librarian) {
        setPadding(new Insets(28));
        setSpacing(14);
        getChildren().add(UiComponents.pageHeading(
                librarian ? "Book Management" : "Book Catalog",
                librarian ? "Manage the library book collection" : "Search books available in the library"));

        TextField search = new TextField();
        search.setPromptText("Search by title, author or ISBN");
        HBox.setHgrow(search, Priority.ALWAYS);
        ComboBox<String> category = new ComboBox<>();
        category.getItems().addAll("All Categories", "Programming", "Software", "Database");
        category.setValue("All Categories");
        category.setPromptText("Category");

        ComboBox<String> availability = new ComboBox<>();
        availability.getItems().addAll("All Availability", "Available", "Borrowed", "Lost");
        availability.setValue("All Availability");
        availability.setPromptText("Availability");
        HBox filters = new HBox(8, search, category, availability);
        filters.getStyleClass().add("filter-bar");
        getChildren().add(filters);

        TableView<BookRow> table = new TableView<>();
        currentTable = table;
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(column("Asset Number", "asset"), column("Title", "title"),
                column("Author", "author"), column("Category", "category"),
                column("Status", "status"));
        UiComponents.setTableRows(table, 10);
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && table.getSelectionModel().getSelectedItem() != null) {
                showDetails(table.getSelectionModel().getSelectedItem().getBook());
            }
        });
        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().add(table);

        Label paginationText = new Label("Showing 4 books");
        ObservableList<BookRow> source = FXCollections.observableArrayList();
        FilteredList<BookRow> filtered = new FilteredList<>(source, row -> true);
        table.setItems(filtered);
        Runnable refresh = () -> {
            source.clear();
            DummyData.books().forEach(book -> source.add(new BookRow(book)));
        };
        refreshBooks = refresh;
        refresh.run();
        Runnable applyFilter = () -> {
            String query = search.getText().trim().toLowerCase();
            String categoryValue = category.getValue();
            String availabilityValue = availability.getValue();
            filtered.setPredicate(row -> {
                boolean matchesText = query.isEmpty()
                        || row.getTitle().toLowerCase().contains(query)
                        || row.getAuthor().toLowerCase().contains(query)
                        || row.getBook().getIsbn().toLowerCase().contains(query)
                        || row.getAsset().toLowerCase().contains(query);
                boolean matchesCategory = "All Categories".equals(categoryValue)
                        || row.getCategory().equalsIgnoreCase(categoryValue);
                boolean matchesAvailability = "All Availability".equals(availabilityValue)
                        || row.getStatus().equalsIgnoreCase(availabilityValue);
                return matchesText && matchesCategory && matchesAvailability;
            });
            paginationText.setText("Showing " + filtered.size() + " "
                    + (filtered.size() == 1 ? "book" : "books"));
        };
        applyBookFilter = applyFilter;
        applyFilter.run();
        search.textProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());
        category.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());
        availability.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());

        Button view = new Button("View Details");
        view.setOnAction(event -> {
            BookRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) showDetails(selected.getBook());
        });
        Button add = UiComponents.actionButton("Add Book");
        Button edit = new Button("Edit Book");
        Button delete = new Button("Delete Book");
        Label feedback = new Label();
        feedback.getStyleClass().add("muted");
        add.setOnAction(event -> openBookForm(null, feedback));
        edit.setOnAction(event -> {
            BookRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) openBookForm(selected.getBook(), feedback);
        });
        delete.setOnAction(event -> deleteSelected());
        HBox actions = new HBox(8);
        actions.getStyleClass().add("table-actions");
        if (librarian) {
            actions.getChildren().addAll(add, view, edit, delete);
        } else {
            actions.getChildren().add(view);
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

    private Book selectedBook() {
        BookRow selected = currentTable == null ? null : currentTable.getSelectionModel().getSelectedItem();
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
        if (!canDelete(book)) {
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
        DummyData.removeBook(book.getAssetNumber());
        refreshBooks.run();
        applyBookFilter.run();
    }

    @Override public void close() {
    }

    private void showDetails(Book book) {
        Window owner = getScene() == null ? null : getScene().getWindow();
        new BookDetailDialog(owner, book).showAndWait();
    }

    private void openBookForm(Book existing, Label feedback) {
        Window owner = getScene() == null ? null : getScene().getWindow();
        BookFormDialog dialog = new BookFormDialog(owner, existing, (form, book) -> {
            DummyData.addBook(book);
            refreshBooks.run();
            applyBookFilter.run();
            feedback.setText((existing == null ? "Added" : "Updated") + " "
                    + book.getTitle() + " in the sample catalog.");
            form.close();
        });
        dialog.showAndWait();
    }

    public static final class BookRow {
        private final Book book;
        private final String asset, title, author, category, status;
        public BookRow(Book book) {
            this.book = book;
            this.asset = book.getAssetNumber();
            this.title = book.getTitle();
            this.author = book.getAuthor();
            this.category = book.getCategory();
            this.status = book.getStatus().name();
        }
        public Book getBook() { return book; }
        public String getAsset() { return asset; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public String getCategory() { return category; }
        public String getStatus() { return status; }
    }
}
