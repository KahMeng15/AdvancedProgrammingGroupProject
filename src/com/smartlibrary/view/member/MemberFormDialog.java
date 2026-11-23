package com.smartlibrary.view.member;

import com.smartlibrary.model.Member;
import com.smartlibrary.model.Student;
import com.smartlibrary.util.DummyData;
import com.smartlibrary.view.UiComponents;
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
import java.time.LocalDate;

/**
 * Modal dialog to Register or Edit a Member (Student or Staff).
 * Includes polymorphic field toggling depending on member type.
 * Pure JavaFX implementation.
 * 
 * Assigned to: Sarah (Member Module Lead)
 */
public class MemberFormDialog extends Stage {
    public MemberFormDialog(Window owner) {
        this(owner, null);
    }

    public MemberFormDialog(Window owner, Member existing) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle(existing == null ? "Register member" : "Edit member");

        TextField name = new TextField(existing == null ? "" : existing.getName());
        TextField memberId = new TextField(existing == null ? "" : existing.getUserId());
        TextField email = new TextField(existing == null ? "" : existing.getEmail());
        TextField contact = new TextField(existing == null ? "" : existing.getContactNumber());
        ComboBox<String> type = new ComboBox<>();
        type.getItems().add("Student");
        type.setValue("Student");
        TextField identity = new TextField(existing == null ? "" : memberIdentity(existing));
        identity.setPromptText("Student ID");

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.getStyleClass().add("dialog-form");
        addField(fields, 0, "Full name *", name);
        addField(fields, 1, "User ID *", memberId);
        addField(fields, 2, "Member type", type);
        addField(fields, 3, "Student ID *", identity);
        addField(fields, 4, "Email *", email);
        addField(fields, 5, "Contact number", contact);

        Label feedback = new Label();
        Button save = UiComponents.actionButton(existing == null ? "Register Member" : "Save Changes");
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("secondary-button");
        cancel.setOnAction(event -> close());
        save.setOnAction(event -> {
            if (name.getText().isBlank() || memberId.getText().isBlank()
                    || identity.getText().isBlank() || email.getText().isBlank()) {
                feedback.setText("Complete all required fields.");
                return;
            }
            LocalDate start = existing == null ? LocalDate.now() : existing.getMembershipStartDate();
            Student student = new Student(memberId.getText().trim(), name.getText().trim(),
                    email.getText().trim(), contact.getText().trim(),
                    memberId.getText().trim().toLowerCase(), "demo",
                    start, null, identity.getText().trim());
            if (existing != null && !existing.getUserId().equals(student.getUserId())) {
                DummyData.removeMember(existing.getUserId());
            }
            DummyData.addMember(student);
            close();
        });
        VBox content = new VBox(16, fields, feedback, UiComponents.dialogActions(save, cancel));
        content.getStyleClass().add("dialog-content");
        content.setPadding(new Insets(22));
        setScene(new Scene(content, 480, 390));
        UiComponents.applyStylesheet(getScene());
        setMinWidth(480);
        setMinHeight(390);
    }

    private void addField(GridPane grid, int row, String labelText, javafx.scene.control.Control field) {
        Label label = new Label(labelText);
        field.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(field, Priority.ALWAYS);
        grid.addRow(row, label, field);
    }

    private String memberIdentity(Member member) {
        if (member instanceof Student) return ((Student) member).getStudentId();
        return "";
    }
}
