package com.smartlibrary.view.loan;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import com.smartlibrary.dao.BookDAO;
import com.smartlibrary.dao.MemberDAO;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.Member;
import com.smartlibrary.model.Person;
import com.smartlibrary.service.LoanService;
import com.smartlibrary.util.AppConstants;
import com.smartlibrary.util.SessionContext;
import com.smartlibrary.view.UiComponents;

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
        TextField memberSearch = null;
        if (librarian) {
            javafx.collections.ObservableList<String> memberOptions
                    = javafx.collections.FXCollections.observableArrayList();
            for (Member member : memberDAO.findAll()) {
                membersById.put(member.getUserId(), member);
                memberOptions.add(member.getUserId() + " — " + member.getName());
            }
            memberSelector.setItems(memberOptions);
            memberSelector.setPromptText("Select member");
            memberSearch = new TextField();
            memberSearch.setPromptText("Search member by ID or name");
            memberSearch.textProperty().addListener((obs, old, query) -> {
                String q = query.trim().toLowerCase();
                if (q.isEmpty()) {
                    memberSelector.setItems(memberOptions);
                } else {
                    javafx.collections.ObservableList<String> matches
                            = javafx.collections.FXCollections.observableArrayList();
                    for (String option : memberOptions) {
                        if (option.toLowerCase().contains(q)) {
                            matches.add(option);
                        }
                    }
                    memberSelector.setItems(matches);
                }
                memberSelector.setValue(null);
                memberSelector.hide();
            });
            memberSearch.focusedProperty().addListener((obs, was, is) -> {
                if (is && !memberSelector.getItems().isEmpty()) {
                    memberSelector.show();
                }
            });
        }

        Book presetBook = null;
        if (presetAssetNumber != null) {
            presetBook = bookDAO.findById(presetAssetNumber).orElse(null);
        }
        final Book selectedBook = presetBook;
        ComboBox<String> bookSelector = new ComboBox<>();
        TextField bookSearch = null;
        if (librarian && selectedBook == null) {
            javafx.collections.ObservableList<String> bookOptions
                    = javafx.collections.FXCollections.observableArrayList();
            for (Book book : bookDAO.findAll()) {
                if ("AVAILABLE".equals(book.getStatus().name())) {
                    bookOptions.add(book.getAssetNumber() + " — " + book.getTitle());
                }
            }
            bookSelector.setItems(bookOptions);
            bookSelector.setPromptText("Select available book");
            bookSearch = new TextField();
            bookSearch.setPromptText("Search book by title or ID");
            bookSearch.textProperty().addListener((obs, old, query) -> {
                String q = query.trim().toLowerCase();
                if (q.isEmpty()) {
                    bookSelector.setItems(bookOptions);
                } else {
                    javafx.collections.ObservableList<String> matches
                            = javafx.collections.FXCollections.observableArrayList();
                    for (String option : bookOptions) {
                        if (option.toLowerCase().contains(q)) {
                            matches.add(option);
                        }
                    }
                    bookSelector.setItems(matches);
                }
                bookSelector.setValue(null);
                bookSelector.hide();
            });
            bookSearch.focusedProperty().addListener((obs, was, is) -> {
                if (is && !bookSelector.getItems().isEmpty()) {
                    bookSelector.show();
                }
            });
        }

        Person current = SessionContext.getCurrentUser();
        LocalDate due = LocalDate.now().plusDays(
                AppConstants.STANDARD_LOAN_DURATION_DAYS);
        Label start = new Label(LocalDate.now().format(DATE));
        Label dueLabel = new Label(due.format(DATE));

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.getStyleClass().add("dialog-form");
        int memberRow = 0;
        if (librarian) {
            addField(fields, memberRow++, "Member *", memberSearch);
            addField(fields, memberRow++, "", memberSelector);
        } else {
            addField(fields, memberRow++, "Member", new Label(current == null ? "—" : current.getName()));
        }
        if (librarian && selectedBook == null) {
            addField(fields, memberRow++, "Book *", bookSearch);
            addField(fields, memberRow++, "", bookSelector);
        } else if (librarian) {
            addField(fields, memberRow++, "Book",
                    new Label(selectedBook.getTitle()));
        } else {
            addField(fields, memberRow++, "Book",
                    new Label(selectedBook == null ? "—" : selectedBook.getTitle()));
        }
        addField(fields, memberRow++, "Loan start", start);
        addField(fields, memberRow, "Due date (14 days)", dueLabel);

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
                    String loanId = loanService.requestBorrow(member, book.getAssetNumber());
                    loanService.approveBorrow(loanId, member.getUserId());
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

    private void addField(GridPane grid, int row, String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        if (field instanceof Control control) {
            control.setMaxWidth(Double.MAX_VALUE);
        }
        grid.addRow(row, label, field);
    }
}
