package com.smartlibrary.view.dashboard;

import com.smartlibrary.util.SessionContext;
import com.smartlibrary.view.UiBackgroundLoader;
import com.smartlibrary.view.UiComponents;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MemberDashboardView extends VBox {
    public MemberDashboardView() {
        setPadding(new Insets(28));
        setSpacing(18);
        getChildren().add(UiComponents.pageHeading("My Dashboard", "Welcome back to Smart Library"));

        javafx.scene.layout.VBox activeCard = UiComponents.card("Active Loans", "…", "");
        javafx.scene.layout.VBox dueCard = UiComponents.card("Due Soon", "…", "");
        javafx.scene.layout.VBox fineCard = UiComponents.card("Outstanding Fine", "…", "");
        HBox cards = new HBox(14, activeCard, dueCard, fineCard);
        for (javafx.scene.Node card : cards.getChildren()) {
            HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS);
        }

        Label heading = new Label("Current Loans");
        heading.getStyleClass().add("section-title");
        TableView<DashboardStats.LoanActivityRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Loading your loans…"));
        table.getColumns().add(loanColumn("Book", "activity"));
        table.getColumns().add(loanColumn("Due Date", "subject"));
        table.getColumns().add(loanColumn("Status", "status"));

        getChildren().addAll(cards, heading, table);

        String userId = SessionContext.getCurrentUser() == null
                ? "" : SessionContext.getCurrentUser().getUserId();

        UiBackgroundLoader.load(() -> DashboardStats.loadMemberStats(userId), stats -> {
            if (stats == null) {
                ((Label) activeCard.getChildren().get(1)).setText("—");
                ((Label) dueCard.getChildren().get(1)).setText("—");
                ((Label) fineCard.getChildren().get(1)).setText("—");
                Label loadError = new Label("Could not load your loans from the database.");
                loadError.setStyle("-fx-text-fill: #b42318;");
                table.setPlaceholder(loadError);
                return;
            }
            ((Label) activeCard.getChildren().get(1)).setText(String.valueOf(stats.activeLoans));
            ((Label) dueCard.getChildren().get(1)).setText(String.valueOf(stats.overdueLoans));
            ((Label) fineCard.getChildren().get(1)).setText(
                    String.format("RM%.2f", stats.unpaidFine));
            for (DashboardStats.LoanActivityRow row : stats.activity) {
                table.getItems().add(row);
            }
            table.setPlaceholder(new Label(stats.activity.isEmpty()
                    ? "You have no current loans."
                    : "Loading…"));
        });
    }

    private TableColumn<DashboardStats.LoanActivityRow, String> loanColumn(String title, String property) {
        TableColumn<DashboardStats.LoanActivityRow, String> column = new TableColumn<>(title);
        if ("Book".equals(title)) column.setPrefWidth(240);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }
}
