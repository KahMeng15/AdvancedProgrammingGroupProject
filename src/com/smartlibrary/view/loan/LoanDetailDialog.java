package com.smartlibrary.view.loan;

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

import com.smartlibrary.view.UiComponents;

public class LoanDetailDialog extends Stage {
    public LoanDetailDialog(Window owner, LoanRow row) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Loan details");

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(9);
        fields.getStyleClass().add("dialog-grid");
        fields.getColumnConstraints().addAll(
                new ColumnConstraints(140), new ColumnConstraints(250));
        add(fields, 0, "Loan ID", row.getLoanId());
        add(fields, 1, "Member", row.getMemberName());
        add(fields, 2, "Book", row.getBookTitle());
        add(fields, 3, "Request date", row.getBorrowDate());
        add(fields, 4, "Borrow date", row.getLoanStart());
        add(fields, 5, "Due date", row.getDueDate());
        add(fields, 6, "Return date", row.getReturnDate());
        add(fields, 7, "Status", row.getStatus());

        Button close = new Button("Close");
        close.getStyleClass().add("secondary-button");
        close.setOnAction(event -> close());
        VBox content = new VBox(16, fields, UiComponents.dialogActions(close));
        content.getStyleClass().add("dialog-content");
        content.setPadding(new Insets(18));
        setScene(new Scene(content, 440, 430));
        UiComponents.applyStylesheet(getScene());
        setMinWidth(440);
        setMinHeight(430);
    }

    private void add(GridPane grid, int row, String name, String value) {
        grid.addRow(row, new Label(name), new Label(value == null || value.isBlank() ? "—" : value));
    }
}
