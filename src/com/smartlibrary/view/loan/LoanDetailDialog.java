package com.smartlibrary.view.loan;

import com.smartlibrary.util.DummyData;
import com.smartlibrary.view.UiComponents;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Individual Record Viewer for a Loan Transaction.
 * Displays:
 * - Loan ID, Status (Active, Returned, Overdue)
 * - Book details (Asset Number, Title, ISBN, Rack/Shelf)
 * - Borrower details (UserID, Name, Member Type, Email, Phone)
 * - Issuing Staff details (StaffID)
 * - Timeline: Date Created, Loan Start Date, Due Date, Date Returned
 * - Late status and fine calculation details (if any)
 * Pure JavaFX implementation.
 * 
 * Assigned to: Izhan (Borrow/Return Lead)
 */
public class LoanDetailDialog extends Stage {
    public LoanDetailDialog(Window owner, DummyData.LoanRecord record) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Loan details");

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(9);
        fields.getStyleClass().add("dialog-grid");
        fields.getColumnConstraints().addAll(
                new ColumnConstraints(140), new ColumnConstraints(250));
        add(fields, 0, "Loan ID", record.getLoanId());
        add(fields, 1, "Member", record.getMemberName());
        add(fields, 2, "Book", record.getBookTitle());
        add(fields, 3, "Borrow date", record.getBorrowDate());
        add(fields, 4, "Due date", record.getDueDate());
        add(fields, 5, "Return date", record.getReturnDate());
        add(fields, 6, "Status", record.getStatus());

        Button close = new Button("Close");
        close.getStyleClass().add("secondary-button");
        close.setOnAction(event -> close());
        VBox content = new VBox(16, fields, UiComponents.dialogActions(close));
        content.getStyleClass().add("dialog-content");
        content.setPadding(new Insets(18));
        setScene(new Scene(content, 440, 390));
        UiComponents.applyStylesheet(getScene());
        setMinWidth(440);
        setMinHeight(390);
    }

    private void add(GridPane grid, int row, String name, String value) {
        grid.addRow(row, new Label(name), new Label(value == null || value.isBlank() ? "—" : value));
    }
}
