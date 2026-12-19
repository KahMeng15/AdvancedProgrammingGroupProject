package com.smartlibrary.view;

import com.smartlibrary.dao.MemberDAO;
import com.smartlibrary.model.Member;
import com.smartlibrary.model.Staff;
import com.smartlibrary.model.Student;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
import javafx.util.Duration;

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

    // Form controls shared between the constructor and checkIdentity()
    private final TextField name = new TextField();
    private final TextField email = new TextField();
    private final TextField contact = new TextField();
    private final TextField identity = new TextField();
    private final ComboBox<String> type = new ComboBox<>();
    private final PasswordField password = new PasswordField();
    private final PasswordField confirm = new PasswordField();
    private final Label feedback = new Label();
    private final Label identityStatus = new Label();
    private final Button signUp = UiComponents.actionButton("Create Account");

    public boolean isRegistrationSuccess() {
        return registrationSuccess;
    }

    public SignUpDialog(Window owner) {

        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Sign Up - Smart Library");

        identity.setPromptText("Student: ST001 · Staff: STF001");

        type.getItems().addAll("Student", "Staff");
        type.setValue("Student");

        Label identityLabel = new Label("Student ID *");

        password.setPromptText("Choose a password (min 4 characters)");
        confirm.setPromptText("Re-enter your password");

        feedback.setWrapText(true);

        // Duplicate-ID status shown under the identity field (red when taken)
        identityStatus.setWrapText(true);
        identityStatus.getStyleClass().add("identity-status");

        // Check the ID against the database after the user stops typing.
        // A short pause (javafx Timeline) keeps the form responsive; each
        // check is one lightweight query instead of one per keystroke.
        Timeline checkDelay = new Timeline(new KeyFrame(Duration.millis(350),
                event -> checkIdentity()));

        Runnable scheduleIdentityCheck = () -> {
            checkDelay.stop();
            checkDelay.playFromStart();
        };

        // Auto-format the ID: uppercase it and keep the required letter
        // prefix (ST for students, STF for staff) so users can't omit it
        identity.textProperty().addListener((obs, oldVal, newVal) -> {
            String prefix = "Staff".equals(type.getValue()) ? "STF" : "ST";
            String fixed = newVal.toUpperCase();
            if (!fixed.startsWith(prefix)) {
                // Strip any partial/incorrect prefix, then force the correct one
                String digits = fixed.replaceFirst("^STF?|^ST", "")
                        .replaceAll("[^0-9]", "");
                fixed = prefix + digits;
            }
            if (!fixed.equals(newVal)) {
                identity.setText(fixed);
            }
        });

        identity.textProperty().addListener(
                (obs, oldVal, newVal) -> scheduleIdentityCheck.run());
        type.setOnAction(event -> {
            identityLabel.setText(
                    "Staff".equals(type.getValue()) ? "Staff ID *" : "Student ID *");
            scheduleIdentityCheck.run();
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
            feedback.setStyle("");

            // Basic validation with inline red feedback
            if (name.getText().isBlank()
                    || identity.getText().isBlank()
                    || email.getText().isBlank()
                    || password.getText().isEmpty()) {
                setFeedbackError("Please fill in all required fields.");
                return;
            }

            // The field listener forces the correct letter prefix; this is
            // just a safety net in case the text was set programmatically
            boolean isStaff = "Staff".equals(type.getValue());
            String requiredPrefix = isStaff ? "STF" : "ST";
            String id = identity.getText().trim().toUpperCase();
            if (!id.startsWith(requiredPrefix) || id.length() <= requiredPrefix.length()) {
                setFeedbackError((isStaff ? "Staff" : "Student")
                        + " ID must start with '" + requiredPrefix
                        + "' followed by a number, e.g. " + requiredPrefix + "001.");
                return;
            }

            // Digits after the prefix are still required
            String digitsAfterPrefix = id.substring(requiredPrefix.length());
            if (!digitsAfterPrefix.matches("\\d+")) {
                setFeedbackError("Use digits after '" + requiredPrefix
                        + "', e.g. " + requiredPrefix + "001.");
                return;
            }

            // Email must contain @ with text on both sides, and a dot in the domain
            String emailText = email.getText().trim();
            int at = emailText.indexOf('@');
            boolean emailValid = at > 0
                    && emailText.indexOf('.', at) > at + 1
                    && !emailText.endsWith(".");
            if (!emailValid) {
                setFeedbackError("Please enter a valid email address, e.g. name@example.com.");
                return;
            }

            if (password.getText().length() < 4) {
                setFeedbackError("Password must be at least 4 characters.");
                return;
            }

            if (!password.getText().equals(confirm.getText())) {
                setFeedbackError("Passwords do not match.");
                return;
            }

            String identityId = id;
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
                    setFeedbackError("Unable to create account. "
                            + "That ID may already be registered.");
                    checkIdentity();
                }
            } catch (Exception ex) {
                setFeedbackError("Could not reach the database. Please try again.");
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

    /**
     * Shows a red warning and disables Sign Up when the typed ID
     * is already registered. Runs one database query.
     */
    private void checkIdentity() {
        String id = identity.getText().trim();

        if (id.isEmpty()) {
            identityStatus.setText("");
            signUp.setDisable(false);
            return;
        }

        // The prefix is force-formatted by the field listener, so only the
        // database duplicate check is needed here
        try {
            boolean exists = dao.identityExists(id);
            if (exists) {
                identityStatus.setText("This ID is already registered — please use another.");
                identityStatus.setStyle("-fx-text-fill: #b42318;");
                signUp.setDisable(true);
            } else {
                identityStatus.setText("This ID is available.");
                identityStatus.setStyle("-fx-text-fill: #2e7d32;");
                signUp.setDisable(false);
            }
        } catch (Exception ex) {
            // Database unreachable: don't block the form, submit re-checks anyway
            identityStatus.setText("Could not verify ID right now.");
            identityStatus.setStyle("-fx-text-fill: #b42318;");
            signUp.setDisable(false);
        }
    }

    /** Shows an error message in red in the form's feedback label. */
    private void setFeedbackError(String message) {
        feedback.setText(message);
        feedback.setStyle("-fx-text-fill: #b42318;");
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
