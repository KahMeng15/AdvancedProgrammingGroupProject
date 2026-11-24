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
    public OverdueFinesView() {
        this(true);
    }

    public OverdueFinesView(boolean librarian) {
        setPadding(new Insets(28));
        setSpacing(14);
        String title = librarian ? "Overdue & Fines" : "My Fines";
        String subtitle = librarian
                ? "Review overdue loans and outstanding payments"
                : "View your overdue loans and outstanding payments";
        getChildren().add(UiComponents.pageHeading(title, subtitle));
        HBox cards = new HBox(10,
                UiComponents.card(librarian ? "Overdue Loans" : "My Overdue Loans",
                        DummyData.overdueBooks(), ""),
                UiComponents.card("Outstanding Fines", DummyData.outstandingFines(), ""));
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
            DummyData.overdueLoans().forEach(item -> source.add(new Row(item)));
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
