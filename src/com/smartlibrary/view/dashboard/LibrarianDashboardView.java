package com.smartlibrary.view.dashboard;

import com.smartlibrary.view.UiBackgroundLoader;
import com.smartlibrary.view.UiComponents;
import com.smartlibrary.view.MainLayout;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LibrarianDashboardView extends VBox {
    public LibrarianDashboardView() {
        setPadding(new Insets(28));
        setSpacing(18);
        getChildren().add(UiComponents.pageHeading("Dashboard", "Overview of today's library activity"));

        javafx.scene.layout.VBox booksCard = UiComponents.card("Total Books", "…", "");
        javafx.scene.layout.VBox loansCard = UiComponents.card("Active Loans", "…", "");
        javafx.scene.layout.VBox overdueCard = UiComponents.card("Overdue Books", "…", "");
        javafx.scene.layout.VBox membersCard = UiComponents.card("Members", "…", "");
        HBox cards = new HBox(14, booksCard, loansCard, overdueCard, membersCard);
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

        TableView<DashboardStats.LoanActivityRow> activity = new TableView<>();
        activity.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        activity.setPlaceholder(new Label("Loading recent activity…"));
        UiComponents.limitTableRows(activity, 4);
        activity.getColumns().add(activityColumn("Activity", "activity"));
        activity.getColumns().add(activityColumn("User / Book", "subject"));
        activity.getColumns().add(activityColumn("Date / Time", "dateTime"));
        activity.getColumns().add(activityColumn("Status", "status"));
        getChildren().addAll(cards, quickActions, activityTitle, activity);

        UiBackgroundLoader.load(() -> DashboardStats.loadLibrarianStats(), stats -> {
            if (stats == null) {
                ((Label) booksCard.getChildren().get(1)).setText("—");
                ((Label) loansCard.getChildren().get(1)).setText("—");
                ((Label) overdueCard.getChildren().get(1)).setText("—");
                ((Label) membersCard.getChildren().get(1)).setText("—");
                Label loadError = new Label("Could not load activity from the database.");
                loadError.setStyle("-fx-text-fill: #b42318;");
                activity.setPlaceholder(loadError);
                return;
            }
            ((Label) booksCard.getChildren().get(1)).setText(String.valueOf(stats.totalBooks));
            ((Label) loansCard.getChildren().get(1)).setText(String.valueOf(stats.activeLoans));
            ((Label) overdueCard.getChildren().get(1)).setText(String.valueOf(stats.overdueLoans));
            ((Label) membersCard.getChildren().get(1)).setText(String.valueOf(stats.members));
            for (DashboardStats.LoanActivityRow row : stats.activity) {
                activity.getItems().add(row);
            }
            if (stats.activity.isEmpty()) {
                activity.setPlaceholder(new Label("No recent activity."));
            }
        });
    }

    private TableColumn<DashboardStats.LoanActivityRow, String> activityColumn(String title, String property) {
        TableColumn<DashboardStats.LoanActivityRow, String> column = new TableColumn<>(title);
        if ("Activity".equals(title) || "User / Book".equals(title)) {
            column.setPrefWidth(220);
        }
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }
}
