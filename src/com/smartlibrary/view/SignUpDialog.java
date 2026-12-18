package com.smartlibrary.view;

import com.smartlibrary.dao.MemberDAO;
import com.smartlibrary.model.Member;
import com.smartlibrary.model.Staff;
import com.smartlibrary.model.Student;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.time.LocalDate;

/**
 * Self-registration dialog allowing a new Student or Staff member
 * to create their own library account from the Login screen.
 * The account is activated immediately after successful registration.
 */
public class SignUpDialog extends Stage {

    private final MemberDAO dao = new MemberDAO();

    // Set to true only when the account insert succeeds
    private boolean registrationSuccess = false;

    public boolean isRegistrationSuccess() {
        return registrationSuccess;
    }

    public SignUpDialog(Window owner) {

        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Sign Up - Smart Library");

        TextField name = new TextField();
        TextField email = new TextField();
        TextField contact = new TextField();
        TextField identity = new TextField();
        identity.setPromptText("e.g. STU001 / STF001");

        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Student", "Staff");
        type.setValue("Student");

        Label identityLabel = new Label("Student ID *");

        PasswordField password = new PasswordField();
        password.setPromptText("Choose a password (min 4 characters)");

        PasswordField confirm = new PasswordField();
        confirm.setPromptText("Re-enter your password");

        Label feedback = new Label();
        feedback.setWrapText(true);

        // Live duplicate-ID status under the identity field (red when taken)
        Label identityStatus = new Label();
        identityStatus.setWrapText(true);
        identityStatus.getStyleClass().add("identity-status");

        Button signUp = UiComponents.actionButton("Create Account");

        // Re-check the ID against the database as the user types
        Runnable checkIdentity = () -> {

            String id = identity.getText().trim();

            if (id.isEmpty()) {
                identityStatus.setText("");
                signUp.setDisable(false);
                return;
            }

            boolean exists = dao.findById(id).isPresent()
                    || dao.findByStudentId(id).isPresent()
                    || dao.findByStaffId(id).isPresent();

            if (exists) {
                identityStatus.setText("This ID is already registered — please use another.");
                identityStatus.setStyle("-fx-text-fill: #b42318;");
                signUp.setDisable(true);
            } else {
                identityStatus.setText("");
                identityStatus.setStyle("");
                signUp.setDisable(false);
            }
        };

        identity.textProperty().addListener(
                (obs, oldVal, newVal) -> checkIdentity.run());
        type.setOnAction(event -> {
            identityLabel.setText(
                    "Staff".equals(type.getValue()) ? "Staff ID *" : "Student ID *");
            checkIdentity.run();
        });

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.getStyleClass().add("dialog-form");

        addField(fields, 0, "Full Name *", name);
        addField(fields, 1, "Member Type", type);

        // ID field with its status message in the same cell so the
        // grid rows stay aligned whether or not a warning is shown
        VBox identityBox = new VBox(3, identity, identityStatus);
        identityStatus.managedProperty().bind(
                identityStatus.textProperty().isNotEmpty());
        GridPane.setHgrow(identityBox, Priority.ALWAYS);
        fields.addRow(2, identityLabel, identityBox);

        addField(fields, 3, "Email *", email);
        addField(fields, 4, "Contact Number", contact);
        addField(fields, 5, "Password *", password);
        addField(fields, 6, "Confirm Password *", confirm);

        Button cancel = new Button("Back to Login");
        cancel.getStyleClass().add("secondary-button");
        cancel.setOnAction(event -> close());

        signUp.setOnAction(event -> {

            feedback.setText("");

            // Basic validation
            if (name.getText().isBlank()
                    || identity.getText().isBlank()
                    || email.getText().isBlank()
                    || password.getText().isEmpty()) {
                feedback.setText("Complete all required fields.");
                return;
            }

            if (password.getText().length() < 4) {
                feedback.setText("Password must be at least 4 characters.");
                return;
            }

            if (!password.getText().equals(confirm.getText())) {
                feedback.setText("Passwords do not match.");
                return;
            }

            String identityId = identity.getText().trim();
            String userId = identityId;
            String username = identityId;

            Member member;

            if ("Staff".equals(type.getValue())) {
                member = new Staff(userId, name.getText().trim(),
                        email.getText().trim(), contact.getText().trim(),
                        username, password.getText(), LocalDate.now(), null, identityId);
            } else {
                member = new Student(userId, name.getText().trim(),
                        email.getText().trim(), contact.getText().trim(),
                        username, password.getText(), LocalDate.now(), null, identityId);
            }

            try {
                boolean success = dao.insert(member);

                if (success) {
                    registrationSuccess = true;
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.initOwner(this);
                    alert.setTitle("Account Created");
                    alert.setHeaderText("Welcome to Smart Library!");
                    alert.setContentText("Your login ID is: " + identityId
                            + "\nYou can now sign in with your password.");
                    alert.showAndWait();
                    close();
                } else {
                    feedback.setText("Unable to create account. "
                            + "That ID may already be registered.");
                }
            } catch (Exception ex) {
                feedback.setText("An error occurred: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        VBox content = new VBox(16, fields, feedback,
                UiComponents.dialogActions(signUp, cancel));
        content.getStyleClass().add("dialog-content");
        content.setPadding(new Insets(22));

        setScene(new Scene(content, 540, 520));
        UiComponents.applyStylesheet(getScene());
        setMinWidth(540);
        setResizable(false);
    }

    private void addField(GridPane grid, int row, String labelText, javafx.scene.Node field) {
        Label label = new Label(labelText);
        if (field instanceof javafx.scene.control.Control) {
            ((javafx.scene.control.Control) field).setMaxWidth(Double.MAX_VALUE);
        }
        GridPane.setHgrow(field, Priority.ALWAYS);
        grid.addRow(row, label, field);
    }
}
