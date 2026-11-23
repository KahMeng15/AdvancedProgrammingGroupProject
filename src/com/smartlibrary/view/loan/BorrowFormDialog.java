package com.smartlibrary.view.loan;

import com.smartlibrary.util.DummyData;
import com.smartlibrary.view.UiComponents;
import com.smartlibrary.util.SessionContext;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BorrowFormDialog extends Stage {
    public BorrowFormDialog(Window owner) {
        this(owner, true);
    }

    public BorrowFormDialog(Window owner, boolean librarian) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle(librarian ? "Borrow book" : "Borrow request");

        javafx.scene.Node member;
        ComboBox<String> memberSelector = new ComboBox<>();
        memberSelector.getItems().addAll(DummyData.borrowMembers());
        memberSelector.setPromptText("Select member");
        if (librarian) {
            member = memberSelector;
        } else {
            String name = SessionContext.getCurrentUser() == null
                    ? "Current student" : SessionContext.getCurrentUser().getName();
            member = new Label(name);
        }
        ComboBox<String> book = new ComboBox<>();
        book.getItems().addAll(DummyData.availableBooks());
        book.setEditable(true);
        book.setPromptText("Search available book");
        Label start = new Label(DummyData.loanStartDate());
        Label due = new Label(DummyData.loanDueDate());

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.getStyleClass().add("dialog-form");
        addField(fields, 0, librarian ? "Member *" : "Member", member);
        addField(fields, 1, "Book *", book);
        addField(fields, 2, "Loan start", start);
        addField(fields, 3, "Due date", due);

        Label feedback = new Label();
        Button confirm = UiComponents.actionButton(
                librarian ? "Confirm Borrow" : "Submit Borrow Request");
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("secondary-button");
        cancel.setOnAction(event -> close());
        confirm.setOnAction(event -> {
            if ((librarian && memberSelector.getValue() == null) || book.getValue() == null) {
                feedback.setText("Select a member and available book.");
                return;
            }
            String memberName = librarian
                    ? memberSelector.getValue().replaceAll("\\s*\\(.*\\)$", "")
                    : (SessionContext.getCurrentUser() == null
                            ? "Current student" : SessionContext.getCurrentUser().getName());
            String bookTitle = book.getValue().replaceAll("^.*? - ", "");
            int nextId = DummyData.loanRecords().size() + 45;
            DummyData.LoanRecord record = new DummyData.LoanRecord(
                    "L-" + String.format("%04d", nextId),
                    memberName,
                    bookTitle,
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                    DummyData.loanDueDate(),
                    "-",
                    "Active");
            DummyData.addLoan(record);
            close();
        });
        VBox content = new VBox(16, fields, feedback, UiComponents.dialogActions(confirm, cancel));
        content.getStyleClass().add("dialog-content");
        content.setPadding(new Insets(22));
        setScene(new Scene(content, 460, 300));
        UiComponents.applyStylesheet(getScene());
        setMinWidth(460);
        setMinHeight(300);
    }

    private void addField(GridPane grid, int row, String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        if (field instanceof javafx.scene.control.Control control) {
            control.setMaxWidth(Double.MAX_VALUE);
        }
        grid.addRow(row, label, field);
    }
}
