package com.smartlibrary.view.loan;

import com.smartlibrary.util.DummyData;
import com.smartlibrary.view.UiComponents;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public class ReturnFormDialog extends Stage {
    public ReturnFormDialog(Window owner, DummyData.LoanRecord record) {
        this(owner, record, true);
    }

    public ReturnFormDialog(Window owner, DummyData.LoanRecord record, boolean librarian) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle(librarian ? "Return book" : "Return request");

        Label loanId = new Label(record.getLoanId());
        Label member = new Label(record.getMemberName());
        Label book = new Label(record.getBookTitle());
        Label due = new Label(record.getDueDate());
        Label fine = new Label("Overdue fine calculated after return verification");
        if ("Overdue".equals(record.getStatus())) {
            fine.setText("Estimated fine: " + DummyData.returnFine());
        } else {
            fine.setText("Fine: RM0.00 if returned on time");
        }
        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.getStyleClass().add("dialog-form");
        add(fields, 0, "Loan ID", loanId);
        add(fields, 1, "Member", member);
        add(fields, 2, "Book", book);
        add(fields, 3, "Due date", due);
        add(fields, 4, "Fine", fine);

        Label feedback = new Label();
        Button confirm = UiComponents.actionButton(
                librarian ? "Confirm Return" : "Submit Return Request");
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("secondary-button");
        cancel.setOnAction(event -> close());
        confirm.setOnAction(event -> {
            DummyData.returnLoan(record.getLoanId(), "23 Nov 2026");
            close();
        });

        VBox content = new VBox(16, fields, feedback, UiComponents.dialogActions(confirm, cancel));
        content.getStyleClass().add("dialog-content");
        content.setPadding(new Insets(22));
        setScene(new Scene(content, 460, 360));
        UiComponents.applyStylesheet(getScene());
        setMinWidth(460);
        setMinHeight(360);
    }

    private void add(GridPane grid, int row, String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        if (field instanceof javafx.scene.control.Control control) {
            control.setMaxWidth(Double.MAX_VALUE);
        }
        grid.addRow(row, label, field);
    }
}
