package com.smartlibrary.view.dashboard;

import com.smartlibrary.view.UiComponents;
import com.smartlibrary.util.DummyData;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Member Portal Dashboard View.
 * Displays member's current active loans, due dates, outstanding fines, and search shortcut.
 * Pure JavaFX implementation.
 * 
 * Assigned to: Qaiyyum (Dashboard Lead)
 */
public class MemberDashboardView extends VBox {
    public MemberDashboardView() {
        setPadding(new Insets(28));
        setSpacing(18);
        getChildren().add(UiComponents.pageHeading("My Dashboard", "Welcome back to Smart Library"));
        getChildren().add(new HBox(14,
                UiComponents.card("Active Loans", "2", ""),
                UiComponents.card("Due Soon", "1", ""),
                UiComponents.card("Outstanding Fine", DummyData.memberOutstandingFines(), "")));
        HBox cards = (HBox) getChildren().get(getChildren().size() - 1);
        for (javafx.scene.Node card : cards.getChildren()) {
            HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS);
        }
        Label heading = new Label("Current Loans");
        heading.getStyleClass().add("section-title");
        TableView<LoanRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(column("Book", "book"), column("Due Date", "due"),
                column("Status", "status"));
        DummyData.memberLoans().forEach(item -> table.getItems().add(new LoanRow(item)));
        for (int i = table.getItems().size(); i < 5; i++) {
            table.getItems().add(new LoanRow(new DummyData.LoanPreview("", "", "")));
        }
        UiComponents.limitTableRows(table, 5);
        getChildren().addAll(heading, table);
    }

    public static final class LoanRow {
        private final String book, due, status;
        public LoanRow(DummyData.LoanPreview item) {
            this.book = item.getBook();
            this.due = item.getDueDate();
            this.status = item.getStatus();
        }
        public String getBook() { return book; }
        public String getDue() { return due; }
        public String getStatus() { return status; }
    }

    private TableColumn<LoanRow, String> column(String title, String property) {
        TableColumn<LoanRow, String> column = new TableColumn<>(title);
        if ("Book".equals(title)) column.setPrefWidth(240);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }
}
