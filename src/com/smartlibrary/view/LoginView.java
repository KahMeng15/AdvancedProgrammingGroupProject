package com.smartlibrary.view;

import com.smartlibrary.dao.MemberDAO;
import com.smartlibrary.model.Person;
import com.smartlibrary.util.SessionContext;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Pure JavaFX Login View.
 * Provides login interface for both Librarians and Members.
 * Authentication is performed against the USERS table via MemberDAO,
 * which auto-detects the user's role (Librarian, Student, or Staff).
 * 
 * Components:
 * - Username / UserID field
 * - Password field
 * - Login button & status label
 * 
 * Assigned to: Sarah (Member & Login Module)
 */
public class LoginView extends VBox {
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label feedback = new Label();
    private final MemberDAO memberDAO = new MemberDAO();

    public LoginView() {
        getStyleClass().add("login-screen");
        setAlignment(Pos.CENTER);
        setSpacing(12);
        setPadding(new Insets(36));

        Label title = new Label("Smart Library");
        Label subtitle = new Label("Library Management System");

        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(300);
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(300);

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);
        loginButton.setMaxWidth(300);
        loginButton.setOnAction(event -> login());
        passwordField.setOnAction(event -> login());

        Button signUpButton = new Button("Sign Up");
        signUpButton.setMaxWidth(300);
        signUpButton.getStyleClass().add("secondary-button");
        signUpButton.setOnAction(event -> {
            SignUpDialog dialog = new SignUpDialog(getScene().getWindow());
            dialog.showAndWait();
            usernameField.clear();
            passwordField.clear();
            // Only show confirmation when an account was actually created
            if (dialog.isRegistrationSuccess()) {
                feedback.setText("Account created! You can now sign in.");
            } else {
                feedback.setText("");
            }
        });

        // "———— Don't have an account? ————" divider above the Sign Up button
        Region dividerLine = new Region();
        dividerLine.getStyleClass().add("divider-line");
        HBox.setHgrow(dividerLine, Priority.ALWAYS);
        Region dividerLine2 = new Region();
        dividerLine2.getStyleClass().add("divider-line");
        HBox.setHgrow(dividerLine2, Priority.ALWAYS);
        Label orLabel = new Label("Don't have an account?");
        orLabel.getStyleClass().add("divider-label");
        HBox orDivider = new HBox(10, dividerLine, orLabel, dividerLine2);
        orDivider.setAlignment(Pos.CENTER);
        orDivider.setMaxWidth(300);

        feedback.setWrapText(true);
        feedback.setMaxWidth(300);

        getChildren().addAll(title, subtitle, usernameField, passwordField,
                loginButton, orDivider, signUpButton, feedback);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            setFeedbackError("Please enter your username and password.");
            return;
        }

        feedback.setText("Signing in...");
        feedback.setStyle("");

        Person user;
        try {
            user = memberDAO.authenticate(username, password).orElse(null);
        } catch (Exception e) {
            setFeedbackError("Internal error: could not reach the library database. "
                    + "Please check your connection and try again.");
            return;
        }

        if (user == null) {
            setFeedbackError("Invalid username or password.");
            passwordField.clear();
            return;
        }

        SessionContext.setCurrentUser(user);
        feedback.setText("");
        feedback.setStyle("");

        Stage stage = (Stage) getScene().getWindow();
        stage.setTitle("Smart Library - Dashboard (" + user.getName() + ")");
        Scene scene = new Scene(new MainLayout(), 1100, 700);
        UiComponents.applyStylesheet(scene);
        stage.setScene(scene);
    }

    private void setFeedbackError(String message) {
        feedback.setText(message);
        feedback.setStyle("-fx-text-fill: #b42318;");
    }
}
