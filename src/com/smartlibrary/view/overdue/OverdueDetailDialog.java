package com.smartlibrary.view.overdue;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.stage.Window;
import com.smartlibrary.view.UiComponents;

/**
 * Individual Record Viewer for an Overdue Loan & Fine Record.
 * Displays:
 * - Specific overdue item details (Asset Number, Title, ISBN)
 * - Borrower information (Name, Email, Contact) for sending email reminders
 * - Days Overdue breakdown
 * - Fine computation (Days late × RM 0.50)
 * - Settlement options (Pay Fine button, Waive Fine, Log Email Reminder)
 * Pure JavaFX implementation.
 * 
 * Assigned to: Qaiyyum (Observer + Overdue Screen Lead)
 */
public class OverdueDetailDialog extends Stage {
    public OverdueDetailDialog(Window owner, String loanId, String member, String book,
                               String daysLate, String fine, String paymentStatus) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Overdue loan details");

        GridPane details = new GridPane();
        details.setHgap(16);
        details.setVgap(9);
        details.getStyleClass().add("dialog-grid");
        details.getColumnConstraints().addAll(
                new javafx.scene.layout.ColumnConstraints(140),
                new javafx.scene.layout.ColumnConstraints(250));
        add(details, 0, "Loan ID", loanId);
        add(details, 1, "Member", member);
        add(details, 2, "Book", book);
        add(details, 3, "Days late", daysLate);
        add(details, 4, "Fine", fine);
        add(details, 5, "Payment status", paymentStatus);

        Button close = new Button("Close");
        close.setOnAction(event -> close());
        VBox content = new VBox(16, details, UiComponents.dialogActions(close));
        content.setPadding(new Insets(18));
        content.getStyleClass().add("dialog-content");
        close.getStyleClass().add("secondary-button");
        Scene scene = new Scene(content, 440, 390);
        UiComponents.applyStylesheet(scene);
        setScene(scene);
        setMinWidth(440);
        setMinHeight(390);
    }

    private void add(GridPane grid, int row, String name, String value) {
        grid.addRow(row, new Label(name), new Label(value));
    }
}
