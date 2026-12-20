package com.smartlibrary.view.overdue;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import com.smartlibrary.service.FineService;
import com.smartlibrary.service.FineService.FineRecord;
import com.smartlibrary.view.UiComponents;

public class RecordPaymentDialog extends Stage {
    public RecordPaymentDialog(Window owner, FineRecord record, String member) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Record payment");

        String loanId = record.getLoanId();
        double outstanding = Math.max(record.getFine() - record.getPaid(), 0);
        TextField amount = new TextField(String.format("%.2f", outstanding));
        ComboBox<String> method = new ComboBox<>();
        method.getItems().addAll("CASH", "CARD", "ONLINE_BANKING");
        method.setValue("CASH");

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.getStyleClass().add("dialog-form");
        add(fields, 0, "Loan ID", new Label(loanId));
        add(fields, 1, "Member", new Label(member));
        add(fields, 2, "Fine", new Label(String.format("RM%.2f", record.getFine())));
        add(fields, 3, "Already paid", new Label(String.format("RM%.2f", record.getPaid())));
        add(fields, 4, "Outstanding", new Label(String.format("RM%.2f", outstanding)));
        add(fields, 5, "Amount (RM)", amount);
        add(fields, 6, "Payment method", method);

        Label feedback = new Label();
        feedback.setWrapText(true);
        Button save = UiComponents.actionButton("Record Payment");
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("secondary-button");
        cancel.setOnAction(event -> close());
        save.setOnAction(event -> {
            feedback.setText("");
            feedback.setStyle("");

            double value;
            try {
                value = Double.parseDouble(amount.getText().trim());
            } catch (NumberFormatException e) {
                feedback.setText("Enter the amount as a number, e.g. 4.50.");
                feedback.setStyle("-fx-text-fill: #b42318;");
                return;
            }
            if (value <= 0) {
                feedback.setText("Amount must be greater than zero.");
                feedback.setStyle("-fx-text-fill: #b42318;");
                return;
            }
            if (value > outstanding + 0.001) {
                feedback.setText(String.format(
                        "Amount exceeds the outstanding balance of RM%.2f.", outstanding));
                feedback.setStyle("-fx-text-fill: #b42318;");
                return;
            }
            if (value < outstanding - 0.001) {
                feedback.setText(String.format(
                        "Full payment of RM%.2f is required. Enter the outstanding balance.",
                        outstanding));
                feedback.setStyle("-fx-text-fill: #b42318;");
                return;
            }

            FineService fineService = new FineService();
            boolean saved = fineService.recordPayment(loanId, value, method.getValue());
            if (saved) {
                close();
                Alert success = new Alert(Alert.AlertType.INFORMATION,
                        "Payment of RM" + String.format("%.2f", value)
                                + " recorded for loan " + loanId + ".",
                        ButtonType.OK);
                success.initOwner(owner);
                success.setHeaderText("Payment recorded");
                success.showAndWait();
            } else {
                feedback.setText("Could not save the payment — please try again.");
                feedback.setStyle("-fx-text-fill: #b42318;");
            }
        });

        VBox content = new VBox(16, fields, feedback, UiComponents.dialogActions(save, cancel));
        content.getStyleClass().add("dialog-content");
        content.setPadding(new Insets(18));
        Scene scene = new Scene(content, 460, 320);
        UiComponents.applyStylesheet(scene);
        setScene(scene);
        setMinWidth(460);
        setMinHeight(320);
    }

    private void add(GridPane grid, int row, String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        if (field instanceof Control control) {
            control.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(control, Priority.ALWAYS);
        }
        grid.addRow(row, label, field);
    }
}
