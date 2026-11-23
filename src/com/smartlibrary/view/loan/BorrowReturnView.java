package com.smartlibrary.view.loan;

import com.smartlibrary.util.DummyData;
import com.smartlibrary.view.UiComponents;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.collections.ObservableList;

public class BorrowReturnView extends VBox {
    private Runnable refreshLoans = () -> {};
    private Runnable applyLoanFilter = () -> {};
    public BorrowReturnView() {
        this(true);
    }

    public BorrowReturnView(boolean librarian) {
        setPadding(new Insets(28));
        setSpacing(14);

        getChildren().add(UiComponents.pageHeading(
                "Borrow & Return", "Manage active, overdue, and returned loan records"));

        TextField search = new TextField();
        search.setPromptText("Search by member ID, name, or book title");
        HBox.setHgrow(search, Priority.ALWAYS);

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All statuses", "Active", "Overdue", "Returned");
        statusFilter.setValue("All statuses");

        Button borrowButton = UiComponents.actionButton(librarian ? "Borrow Book" : "Request Borrow");
        borrowButton.setOnAction(event -> showBorrowDialog(librarian));

        HBox filters = new HBox(10, search, statusFilter, borrowButton);
        filters.getStyleClass().add("filter-bar");

        TableView<DummyData.LoanRecord> table = createTable();
        ObservableList<DummyData.LoanRecord> source =
                FXCollections.observableArrayList(DummyData.loanRecords());
        FilteredList<DummyData.LoanRecord> filtered = new FilteredList<>(source, record -> true);
        table.setItems(filtered);
        UiComponents.setTableRows(table, 6);

        Label count = new Label("Showing 3 loan records");
        count.getStyleClass().add("muted");
        Runnable applyFilter = () -> {
            String query = search.getText().trim().toLowerCase();
            String status = statusFilter.getValue();
            filtered.setPredicate(record -> {
                boolean matchesText = query.isEmpty()
                        || record.getLoanId().toLowerCase().contains(query)
                        || record.getMemberName().toLowerCase().contains(query)
                        || record.getBookTitle().toLowerCase().contains(query);
                boolean matchesStatus = "All statuses".equals(status)
                        || record.getStatus().equals(status);
                return matchesText && matchesStatus;
            });
            count.setText("Showing " + filtered.size() + " "
                    + (filtered.size() == 1 ? "loan record" : "loan records"));
        };
        applyLoanFilter = applyFilter;
        refreshLoans = () -> {
            source.setAll(DummyData.loanRecords());
            applyLoanFilter.run();
        };
        applyFilter.run();
        search.textProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());
        statusFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());

        Button viewDetails = new Button("View Details");
        Button returnBook = new Button(librarian ? "Return Book" : "Request Return");
        viewDetails.setOnAction(event -> {
            DummyData.LoanRecord selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) showLoanDetails(selected);
        });
        returnBook.setOnAction(event -> {
            DummyData.LoanRecord selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) showReturnDialog(selected, librarian);
        });
        HBox actions = new HBox(8, viewDetails, returnBook);
        actions.getStyleClass().add("table-actions");

        HBox pagination = new HBox(10, count);
        pagination.getStyleClass().add("pagination");
        pagination.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        HBox tableFooter = new HBox(10, actions, UiComponents.spacer(), pagination);
        tableFooter.getStyleClass().add("table-footer");
        tableFooter.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        getChildren().addAll(filters, table, tableFooter);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private TableView<DummyData.LoanRecord> createTable() {
        TableView<DummyData.LoanRecord> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(
                column("Loan ID", "loanId", 90),
                column("Member Name", "memberName", 170),
                column("Book Title", "bookTitle", 180),
                column("Borrow Date", "borrowDate", 110),
                column("Due Date", "dueDate", 110),
                column("Return Date", "returnDate", 110),
                column("Status", "status", 100));
        return table;
    }

    private TableColumn<DummyData.LoanRecord, String> column(
            String title, String property, double width) {
        TableColumn<DummyData.LoanRecord, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(property));
        return column;
    }

    private void showBorrowDialog(boolean librarian) {
        javafx.stage.Window owner = getScene() == null ? null : getScene().getWindow();
        new BorrowFormDialog(owner, librarian).showAndWait();
        refreshLoans.run();
    }

    private void showLoanDetails(DummyData.LoanRecord record) {
        javafx.stage.Window owner = getScene() == null ? null : getScene().getWindow();
        new LoanDetailDialog(owner, record).showAndWait();
    }

    private void showReturnDialog(DummyData.LoanRecord record, boolean librarian) {
        javafx.stage.Window owner = getScene() == null ? null : getScene().getWindow();
        new ReturnFormDialog(owner, record, librarian).showAndWait();
        refreshLoans.run();
    }
}
