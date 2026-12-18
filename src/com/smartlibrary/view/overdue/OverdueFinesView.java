package com.smartlibrary.view.overdue;

import com.smartlibrary.view.UiComponents;
import com.smartlibrary.util.DummyData;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.ObservableList;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;

/**
 * Overdue & Fines Management View.
 * Displays list of all overdue books, days overdue, fine amounts (days × RM0.50),
 * and fine payment settlement actions.
 * Pure JavaFX implementation.
 * 
 * Assigned to: Qaiyyum (Threading + Observer + Overdue Screen Lead)
 */
public class OverdueFinesView extends VBox {
    private Runnable refreshOverdues = () -> {};
    private Runnable applyOverdueFilter = () -> {};

    // Members only see their own overdue loans; librarians see everyone
    private final boolean librarian;
    private final String currentUserId;
    private final String currentUserName;

    public OverdueFinesView() {
        this(true);
    }

    public OverdueFinesView(boolean librarian) {
        this.librarian = librarian;
        com.smartlibrary.model.Person user = com.smartlibrary.util.SessionContext.getCurrentUser();
        this.currentUserId = user == null ? "" : user.getUserId();
        this.currentUserName = user == null ? "" : user.getName();

        setPadding(new Insets(28));
        setSpacing(14);
        String title = librarian ? "Overdue & Fines" : "My Fines";
        String subtitle = librarian
                ? "Review overdue loans and outstanding payments"
                : "View your overdue loans and outstanding payments";
        getChildren().add(UiComponents.pageHeading(title, subtitle));
        javafx.scene.layout.VBox overdueCard = UiComponents.card(
                librarian ? "Overdue Loans" : "My Overdue Loans",
                "0", "");
        javafx.scene.layout.VBox finesCard = UiComponents.card(
                "Outstanding Fines", "RM0.00", "");
        // Grab the value labels so the cards can be updated with real counts
        javafx.scene.control.Label overdueValue =
                (javafx.scene.control.Label) overdueCard.getChildren().get(1);
        javafx.scene.control.Label finesValue =
                (javafx.scene.control.Label) finesCard.getChildren().get(1);
        HBox cards = new HBox(10, overdueCard, finesCard);
        for (javafx.scene.Node card : cards.getChildren()) {
            if (card instanceof javafx.scene.layout.Region) {
                HBox.setHgrow(card, Priority.ALWAYS);
            }
        }
        getChildren().add(cards);
        TextField search = new TextField();
        search.setPromptText("Search by loan ID, member or book");
        HBox.setHgrow(search, Priority.ALWAYS);
        ComboBox<String> paymentFilter = new ComboBox<>();
        paymentFilter.getItems().addAll("All payments", "Unpaid", "Paid");
        paymentFilter.setValue("All payments");
        HBox filters = new HBox(10, search, paymentFilter);
        filters.getStyleClass().add("filter-bar");
        getChildren().add(filters);
        TableView<Row> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(column("Loan ID", "loan"), column("Member", "member"),
                column("Book", "book"), column("Days Late", "days"), column("Fine", "fine"),
                column("Payment", "payment"));
        Label paginationText = new Label("Showing 0 overdue loans");
        ObservableList<Row> source = FXCollections.observableArrayList();
        FilteredList<Row> filtered = new FilteredList<>(source, row -> true);
        table.setItems(filtered);
        refreshOverdues = () -> {
            source.clear();
            for (DummyData.Overdue item : DummyData.overdueLoans()) {
                // Members: only show rows belonging to the logged-in user.
                // DummyData rows carry only the member name, so match on it
                // until this screen is wired to the database (user IDs).
                if (!librarian && !currentUserName.equals(item.getMember())) {
                    continue;
                }
                source.add(new Row(item));
            }

            // Update stat cards from the actual rows shown
            overdueValue.setText(String.valueOf(source.size()));

            double total = 0.0;
            for (Row row : source) {
                // Fines only count while unpaid
                if (!"Paid".equalsIgnoreCase(row.getPayment())) {
                    total += parseFine(row.getFine());
                }
            }
            finesValue.setText(String.format("RM%.2f", total));
        };
        refreshOverdues.run();
        applyOverdueFilter = () -> {
            String query = search.getText().trim().toLowerCase();
            String payment = paymentFilter.getValue();
            filtered.setPredicate(row -> {
                boolean matchesText = query.isEmpty()
                        || row.getLoan().toLowerCase().contains(query)
                        || row.getMember().toLowerCase().contains(query)
                        || row.getBook().toLowerCase().contains(query);
                boolean matchesPayment = "All payments".equals(payment)
                        || row.getPayment().equalsIgnoreCase(payment);
                return matchesText && matchesPayment;
            });
            paginationText.setText("Showing " + filtered.size() + " "
                    + (filtered.size() == 1 ? "overdue loan" : "overdue loans"));
        };
        applyOverdueFilter.run();
        search.textProperty().addListener((observable, oldValue, newValue) ->
                applyOverdueFilter.run());
        paymentFilter.valueProperty().addListener((observable, oldValue, newValue) ->
                applyOverdueFilter.run());
        UiComponents.setTableRows(table, 6);
        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().add(table);
        Button details = new Button("View Details");
        details.setOnAction(event -> {
            Row selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            Window owner = getScene() == null ? null : getScene().getWindow();
            new OverdueDetailDialog(owner, selected.getLoan(), selected.getMember(),
                    selected.getBook(), selected.getDays(), selected.getFine(),
                    selected.getPayment()).showAndWait();
        });
        HBox actions = new HBox(8, details);
        if (librarian) {
            Button recordPayment = UiComponents.actionButton("Record Payment");
            recordPayment.setOnAction(event -> {
                Row selected = table.getSelectionModel().getSelectedItem();
                if (selected == null) return;
                Window owner = getScene() == null ? null : getScene().getWindow();
                new RecordPaymentDialog(owner, selected.getLoan(), selected.getMember(),
                        selected.getFine()).showAndWait();
                refreshOverdues.run();
                applyOverdueFilter.run();
            });
            actions.getChildren().add(recordPayment);
        }
        actions.getStyleClass().add("table-actions");
        HBox pagination = new HBox(10, paginationText);
        pagination.getStyleClass().add("pagination");
        HBox tableFooter = new HBox(10, actions, UiComponents.spacer(), pagination);
        tableFooter.getStyleClass().add("table-footer");
        tableFooter.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        getChildren().add(tableFooter);
    }

    private TableColumn<Row, String> column(String title, String property) {
        TableColumn<Row, String> column = new TableColumn<>(title);
        if ("Member".equals(title) || "Book".equals(title)) column.setPrefWidth(190);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }

    // Parses a fine string like "RM4.00" into 4.0
    private double parseFine(String fine) {
        try {
            return Double.parseDouble(fine.replace("RM", "").trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public static final class Row {
        private final String loan, member, book, days, fine, payment;
        public Row(DummyData.Overdue item) {
            this.loan = item.getLoanId();
            this.member = item.getMember();
            this.book = item.getBook();
            this.days = item.getDaysLate();
            this.fine = item.getFine();
            this.payment = item.getPaymentStatus();
        }
        public String getLoan() { return loan; }
        public String getMember() { return member; }
        public String getBook() { return book; }
        public String getDays() { return days; }
        public String getFine() { return fine; }
        public String getPayment() { return payment; }
    }
}
