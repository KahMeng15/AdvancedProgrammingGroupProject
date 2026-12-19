package com.smartlibrary.view.loan;

import com.smartlibrary.dao.BookDAO;
import com.smartlibrary.dao.MemberDAO;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.Member;
import com.smartlibrary.model.Person;
import com.smartlibrary.service.LoanService;
import com.smartlibrary.util.SessionContext;
import com.smartlibrary.view.UiComponents;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class BorrowFormDialog extends Stage {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public BorrowFormDialog(Window owner, boolean librarian) {
        this(owner, librarian, null);
    }

    public BorrowFormDialog(Window owner, boolean librarian, String presetAssetNumber) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle(librarian ? "Issue loan" : "Borrow request");

        MemberDAO memberDAO = new MemberDAO();
        BookDAO bookDAO = new BookDAO();
        LoanService loanService = new LoanService();

        Map<String, Member> membersById = new HashMap<>();
        ComboBox<String> memberSelector = new ComboBox<>();
        if (librarian) {
            for (Member member : memberDAO.findAll()) {
                membersById.put(member.getUserId(), member);
                memberSelector.getItems().add(member.getUserId() + " — " + member.getName());
            }
            memberSelector.setPromptText("Select member");
        }

        Book presetBook = null;
        if (presetAssetNumber != null) {
            presetBook = bookDAO.findById(presetAssetNumber).orElse(null);
        }
        final Book selectedBook = presetBook;
        ComboBox<String> bookSelector = new ComboBox<>();
        if (librarian && selectedBook == null) {
            for (Book book : bookDAO.findAll()) {
                if ("AVAILABLE".equals(book.getStatus().name())) {
                    bookSelector.getItems().add(book.getAssetNumber() + " — " + book.getTitle());
                }
            }
            bookSelector.setPromptText("Select available book");
        }

        Person current = SessionContext.getCurrentUser();
        LocalDate due = LocalDate.now().plusDays(
                com.smartlibrary.util.AppConstants.STANDARD_LOAN_DURATION_DAYS);
        Label start = new Label(LocalDate.now().format(DATE));
        Label dueLabel = new Label(due.format(DATE));

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.getStyleClass().add("dialog-form");
        if (librarian && selectedBook == null) {
            addField(fields, 0, "Member *", memberSelector);
            addField(fields, 1, "Book *", bookSelector);
        } else if (librarian) {
            addField(fields, 0, "Member *", memberSelector);
            addField(fields, 1, "Book",
                    new Label(selectedBook.getTitle()));
        } else {
            addField(fields, 0, "Member", new Label(current == null ? "—" : current.getName()));
            addField(fields, 1, "Book",
                    new Label(selectedBook == null ? "—" : selectedBook.getTitle()));
        }
        addField(fields, 2, "Loan start", start);
        addField(fields, 3, "Due date (14 days)", dueLabel);

        Label feedback = new Label();
        feedback.setWrapText(true);
        Button confirm = UiComponents.actionButton(
                librarian ? "Confirm Issue" : "Submit Borrow Request");
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("secondary-button");
        cancel.setOnAction(event -> close());
        confirm.setOnAction(event -> {
            feedback.setText("");
            feedback.setStyle("");

            if (librarian) {
                String selected = memberSelector.getValue();
                Member member = selected == null
                        ? null : membersById.get(selected.split(" — ")[0]);
                if (member == null) {
                    feedback.setText("Please select a member.");
                    feedback.setStyle("-fx-text-fill: #b42318;");
                    return;
                }
                Book book = selectedBook;
                if (book == null) {
                    String chosen = bookSelector.getValue();
                    book = chosen == null
                            ? null : bookDAO.findById(chosen.split(" — ")[0]).orElse(null);
                }
                if (book == null) {
                    feedback.setText("Please select an available book.");
                    feedback.setStyle("-fx-text-fill: #b42318;");
                    return;
                }
                try {
                    loanService.requestBorrow(member, book.getAssetNumber());
                    loanService.approveBorrow(nextPendingLoanId(loanService), member.getUserId());
                    close();
                } catch (Exception e) {
                    feedback.setText(e.getMessage());
                    feedback.setStyle("-fx-text-fill: #b42318;");
                }
            } else {
                if (selectedBook == null) {
                    feedback.setText("No book was selected.");
                    feedback.setStyle("-fx-text-fill: #b42318;");
                    return;
                }
                try {
                    loanService.requestBorrow((Member) current, selectedBook.getAssetNumber());
                    close();
                    Alert success = new Alert(Alert.AlertType.INFORMATION,
                            "Your borrow request for “" + selectedBook.getTitle()
                                    + "” was submitted. Check Borrow & Return for its status.",
                            ButtonType.OK);
                    success.initOwner(owner);
                    success.setHeaderText("Request submitted");
                    success.showAndWait();
                } catch (Exception e) {
                    feedback.setText(e.getMessage());
                    feedback.setStyle("-fx-text-fill: #b42318;");
                }
            }
        });

        VBox content = new VBox(16, fields, feedback, UiComponents.dialogActions(confirm, cancel));
        content.getStyleClass().add("dialog-content");
        content.setPadding(new Insets(22));
        setScene(new Scene(content, 480, 320));
        UiComponents.applyStylesheet(getScene());
        setMinWidth(480);
        setMinHeight(320);
    }

    private String nextPendingLoanId(LoanService service) {
        for (com.smartlibrary.model.Loan loan : service.findAllLoans()) {
            if (loan.getStatus() == com.smartlibrary.model.enums.LoanStatus.PENDING) {
                return loan.getLoanId();
            }
        }
        return null;
    }

    private void addField(GridPane grid, int row, String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        if (field instanceof javafx.scene.control.Control control) {
            control.setMaxWidth(Double.MAX_VALUE);
        }
        grid.addRow(row, label, field);
    }
}
