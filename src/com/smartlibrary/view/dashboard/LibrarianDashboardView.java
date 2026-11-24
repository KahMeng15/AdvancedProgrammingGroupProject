package com.smartlibrary.view.dashboard;

import com.smartlibrary.view.UiComponents;
import com.smartlibrary.util.DummyData;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import com.smartlibrary.view.MainLayout;
import com.smartlibrary.view.book.BookManagementView;
import com.smartlibrary.view.loan.BorrowReturnView;
import com.smartlibrary.view.member.MemberManagementView;

/**
 * Librarian/Admin Dashboard View.
 * Displays metric cards (total books, active loans, overdue count) and recent alerts.
 * Pure JavaFX implementation.
 * 
 * Assigned to: Qaiyyum (Dashboard Lead)
 */
public class LibrarianDashboardView extends VBox {
    public LibrarianDashboardView() {
        setPadding(new Insets(28));
        setSpacing(18);
        getChildren().add(UiComponents.pageHeading("Dashboard", "Overview of today's library activity"));

        HBox cards = new HBox(14,
                UiComponents.card("Total Books", DummyData.totalBooks(), ""),
                UiComponents.card("Active Loans", DummyData.activeLoans(), ""),
                UiComponents.card("Overdue Books", DummyData.overdueBooks(), ""),
                UiComponents.card("Members", DummyData.totalMembers(), ""));
        for (javafx.scene.Node card : cards.getChildren()) {
            HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS);
        }

        Button addBook = UiComponents.actionButton("＋ Add Book");
        Button registerMember = new Button("＋ Register Member");
        Button borrowReturn = new Button("↔ Borrow / Return");
        addBook.setOnAction(event -> {
            if (getScene() != null && getScene().getRoot() instanceof MainLayout layout) {
                layout.showBooks();
            }
        });
        registerMember.setOnAction(event -> {
            if (getScene() != null && getScene().getRoot() instanceof MainLayout layout) {
                layout.showMembers();
            }
        });
        borrowReturn.setOnAction(event -> {
            if (getScene() != null && getScene().getRoot() instanceof MainLayout layout) {
                layout.showLoans();
            }
        });
        HBox quickActions = new HBox(10, addBook, registerMember, borrowReturn);
        quickActions.getStyleClass().add("quick-actions");

        Label activityTitle = new Label("Recent Activity");
        activityTitle.getStyleClass().add("section-title");

        TableView<ActivityRow> activity = new TableView<>();
        activity.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        activity.setPlaceholder(new Label("No recent activity."));
        UiComponents.limitTableRows(activity, 4);
        activity.getColumns().addAll(
                activityColumn("Activity", "activity"),
                activityColumn("User / Book", "subject"),
                activityColumn("Date / Time", "dateTime"),
                activityColumn("Status", "status"));
        DummyData.activities().forEach(item -> activity.getItems().add(new ActivityRow(item)));

        getChildren().addAll(cards, quickActions, activityTitle, activity);
    }

    private TableColumn<ActivityRow, String> activityColumn(String title, String property) {
        TableColumn<ActivityRow, String> column = new TableColumn<>(title);
        if ("Activity".equals(title) || "User / Book".equals(title)) {
            column.setPrefWidth(220);
        }
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }

    public static final class ActivityRow {
        private final String activity;
        private final String subject;
        private final String dateTime;
        private final String status;

        public ActivityRow(DummyData.Activity item) {
            this.activity = item.getAction();
            this.subject = item.getSubject();
            this.dateTime = item.getDateTime();
            this.status = item.getStatus();
        }

        public String getActivity() { return activity; }
        public String getSubject() { return subject; }
        public String getDateTime() { return dateTime; }
        public String getStatus() { return status; }
    }
}
