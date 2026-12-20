package com.smartlibrary.view.loan;

import java.util.HashMap;
import java.util.Map;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import com.smartlibrary.dao.BookDAO;
import com.smartlibrary.dao.MemberDAO;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.Loan;
import com.smartlibrary.model.Member;
import com.smartlibrary.model.Person;
import com.smartlibrary.service.LoanService;
import com.smartlibrary.util.SessionContext;
import com.smartlibrary.view.UiComponents;

public class BorrowReturnView extends VBox {
    private static final String ALL_STATUSES = "All statuses";

    private final LoanService loanService = new LoanService();
    private final MemberDAO memberDAO = new MemberDAO();
    private final BookDAO bookDAO = new BookDAO();
    private final boolean librarian;
    private final String currentUserId;

    private final ObservableList<LoanRow> source = FXCollections.observableArrayList();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final Label count = new Label();
    private final Label feedback = new Label();

    public BorrowReturnView(boolean librarian) {
        this.librarian = librarian;
        Person current = SessionContext.getCurrentUser();
        this.currentUserId = current == null ? "" : current.getUserId();

        setPadding(new Insets(28));
        setSpacing(14);

        getChildren().add(UiComponents.pageHeading(
                "Borrow & Return",
                librarian
                        ? "Approve borrow requests, confirm returns, and view all loan records"
                        : "Your borrow requests, current loans, and return requests"));

        TextField search = new TextField();
        search.setPromptText(librarian
                ? "Search by loan ID, member, or book title"
                : "Search by loan ID or book title");
        HBox.setHgrow(search, Priority.ALWAYS);

        statusFilter.getItems().addAll(ALL_STATUSES, "Pending", "Active", "Overdue", "Returned");
        statusFilter.setValue(librarian ? "Pending" : ALL_STATUSES);

        Button borrowButton = null;
        if (librarian) {
            borrowButton = UiComponents.actionButton("Issue Loan");
            borrowButton.setOnAction(event -> showBorrowDialog());
        }

        HBox filters = librarian
                ? new HBox(10, search, statusFilter, borrowButton)
                : new HBox(10, search, statusFilter);
        filters.getStyleClass().add("filter-bar");

        TableView<LoanRow> table = createTable();
        FilteredList<LoanRow> filtered =
                new FilteredList<>(source, row -> true);
        table.setItems(filtered);
        UiComponents.setTableRows(table, 6);

        Runnable reload = () -> source.setAll(loadRows());
        Runnable applyFilter = () -> {
            String query = search.getText().trim().toLowerCase();
            String status = statusFilter.getValue();
            filtered.setPredicate(row -> {
                boolean matchesText = query.isEmpty()
                        || row.getLoanId().toLowerCase().contains(query)
                        || row.getMemberName().toLowerCase().contains(query)
                        || row.getBookTitle().toLowerCase().contains(query);
                boolean matchesStatus = ALL_STATUSES.equals(status)
                        || row.getStatus().equalsIgnoreCase(status);
                return matchesText && matchesStatus;
            });
            count.setText("Showing " + filtered.size() + " "
                    + (filtered.size() == 1 ? "loan record" : "loan records"));
        };

        reload.run();
        applyFilter.run();
        search.textProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());
        statusFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());

        Button viewDetails = new Button("View Details");
        viewDetails.setOnAction(event -> {
            LoanRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) new LoanDetailDialog(getScene().getWindow(), selected).showAndWait();
        });

        Button refresh = new Button("Refresh");
        refresh.setOnAction(event -> {
            reload.run();
            applyFilter.run();
        });

        HBox actions = new HBox(8, viewDetails, refresh);
        actions.getStyleClass().add("table-actions");

        // librarian actions act on the selected row only
        if (librarian) {
            Button approve = new Button("Approve Request");
            Button reject = new Button("Reject Request");
            Button confirmReturn = new Button("Confirm Return");
            Runnable afterMutation = () -> {
                reload.run();
                applyFilter.run();
            };
            approve.setOnAction(event -> approveSelected(table, afterMutation));
            reject.setOnAction(event -> rejectSelected(table, afterMutation));
            confirmReturn.setOnAction(event -> confirmReturnSelected(table, afterMutation));
            actions.getChildren().addAll(approve, reject, confirmReturn);
        }

        feedback.getStyleClass().add("muted");
        HBox pagination = new HBox(10, count);
        pagination.getStyleClass().add("pagination");
        pagination.setAlignment(Pos.CENTER_LEFT);

        HBox tableFooter = new HBox(10, actions, UiComponents.spacer(), pagination);
        tableFooter.getStyleClass().add("table-footer");
        tableFooter.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(filters, table, tableFooter, feedback);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private TableView<LoanRow> createTable() {
        TableView<LoanRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().add(column("Loan ID", "loanId", 90));
        if (librarian) {
            table.getColumns().add(column("Member Name", "memberName", 170));
        }
        table.getColumns().add(column("Book Title", "bookTitle", 180));
        table.getColumns().add(column("Request Date", "borrowDate", 110));
        table.getColumns().add(column("Borrow Date", "loanStart", 110));
        table.getColumns().add(column("Due Date", "dueDate", 110));
        table.getColumns().add(column("Return Date", "returnDate", 110));
        table.getColumns().add(column("Status", "status", 100));
        return table;
    }

    private TableColumn<LoanRow, String> column(String title, String property, double width) {
        TableColumn<LoanRow, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }

    private java.util.List<LoanRow> loadRows() {
        Map<String, String> memberNames = new HashMap<>();
        for (Member member : memberDAO.findAll()) {
            memberNames.put(member.getUserId(), member.getName());
        }
        Map<String, String> bookTitles = new HashMap<>();
        for (Book book : bookDAO.findAll()) {
            bookTitles.put(book.getAssetNumber(), book.getTitle());
        }

        // members only see their own loans
        java.util.List<Loan> loans = librarian
                ? loanService.findAllLoans()
                : loanService.findLoansByUser(currentUserId);

        java.util.List<LoanRow> rows = new java.util.ArrayList<>();
        for (Loan loan : loans) {
            String memberName = memberNames.getOrDefault(loan.getUserId(), loan.getUserId());
            String bookTitle = bookTitles.getOrDefault(loan.getAssetNumber(), loan.getAssetNumber());
            rows.add(new LoanRow(loan, memberName, bookTitle));
        }
        return rows;
    }

    private LoanRow selectedRow(TableView<LoanRow> table) {
        return table.getSelectionModel().getSelectedItem();
    }

    private void approveSelected(TableView<LoanRow> table, Runnable refresh) {
        LoanRow row = selectedRow(table);
        if (row == null) {
            setFeedbackError("Select a pending request to approve.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Approve " + row.getMemberName() + "'s borrow request for “"
                        + row.getBookTitle() + "”?",
                ButtonType.CANCEL, ButtonType.OK);
        confirmation.initOwner(getScene().getWindow());
        confirmation.setHeaderText("Approve borrow request " + row.getLoanId() + "?");
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    loanService.approveBorrow(row.getLoanId(), currentUserId);
                    feedback.setText("Approved " + row.getLoanId()
                            + " — due in 14 days. The book is now marked as borrowed.");
                    feedback.setStyle("");
                    refresh.run();
                } catch (Exception e) {
                    setFeedbackError(e.getMessage());
                }
            }
        });
    }

    private void rejectSelected(TableView<LoanRow> table, Runnable refresh) {
        LoanRow row = selectedRow(table);
        if (row == null) {
            setFeedbackError("Select a pending request to reject.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Reject " + row.getMemberName() + "'s borrow request for “"
                        + row.getBookTitle() + "”?",
                ButtonType.CANCEL, ButtonType.OK);
        confirmation.initOwner(getScene().getWindow());
        confirmation.setHeaderText("Reject borrow request " + row.getLoanId() + "?");
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    loanService.rejectBorrow(row.getLoanId());
                    feedback.setText("Rejected " + row.getLoanId()
                            + " — the request was removed for the member.");
                    feedback.setStyle("");
                    refresh.run();
                } catch (Exception e) {
                    setFeedbackError(e.getMessage());
                }
            }
        });
    }

    private void confirmReturnSelected(TableView<LoanRow> table, Runnable refresh) {
        LoanRow row = selectedRow(table);
        if (row == null) {
            setFeedbackError("Select an active or overdue loan to confirm its return.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Confirm the return of “" + row.getBookTitle() + "” from "
                        + row.getMemberName() + "?",
                ButtonType.CANCEL, ButtonType.OK);
        confirmation.initOwner(getScene().getWindow());
        confirmation.setHeaderText("Confirm return " + row.getLoanId() + "?");
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    loanService.confirmReturn(row.getLoanId(), java.time.LocalDate.now());
                    feedback.setText("Return confirmed for " + row.getLoanId()
                            + ". The book is available again.");
                    feedback.setStyle("");
                    refresh.run();
                } catch (Exception e) {
                    setFeedbackError(e.getMessage());
                }
            }
        });
    }

    private void showBorrowDialog() {
        new BorrowFormDialog(getScene().getWindow(), librarian).showAndWait();
    }

    private void setFeedbackError(String message) {
        feedback.setText(message);
        feedback.setStyle("-fx-text-fill: #b42318;");
    }
}
