package com.smartlibrary.view.overdue;

import com.smartlibrary.view.UiComponents;
import com.smartlibrary.util.DummyData;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public class RecordPaymentDialog extends Stage {
    public RecordPaymentDialog(Window owner, String loanId, String member, String fine) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Record payment");

        TextField amount = new TextField(fine);
        ComboBox<String> method = new ComboBox<>();
        method.getItems().addAll("Cash", "Card", "Online Banking");
        method.setValue("Cash");

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.getStyleClass().add("dialog-form");
        add(fields, 0, "Loan ID", new Label(loanId));
        add(fields, 1, "Member", new Label(member));
        add(fields, 2, "Amount", amount);
        add(fields, 3, "Payment method", method);

        Button save = UiComponents.actionButton("Record Payment");
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("secondary-button");
        cancel.setOnAction(event -> close());
        save.setOnAction(event -> {
            if (amount.getText().trim().isEmpty()) return;
            DummyData.recordPayment(loanId);
            close();
        });

        VBox content = new VBox(16, fields, UiComponents.dialogActions(save, cancel));
        content.getStyleClass().add("dialog-content");
        content.setPadding(new Insets(18));
        Scene scene = new Scene(content, 460, 300);
        UiComponents.applyStylesheet(scene);
        setScene(scene);
        setMinWidth(460);
        setMinHeight(300);
    }

    private void add(GridPane grid, int row, String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        if (field instanceof javafx.scene.control.Control control) {
            control.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(control, Priority.ALWAYS);
        }
        grid.addRow(row, label, field);
    }
}
