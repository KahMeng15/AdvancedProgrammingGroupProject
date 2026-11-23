package com.smartlibrary.view;

import com.smartlibrary.model.Librarian;
import com.smartlibrary.model.Student;
import com.smartlibrary.model.Person;
import com.smartlibrary.util.SessionContext;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * Pure JavaFX Login View.
 * Provides login interface for both Librarians and Members.
 * 
 * Components:
 * - Username / UserID field
 * - Password field
 * - Role selector / auto-detection
 * - Login button & status label
 * 
 * Assigned to: Sarah (Member & Login Module)
 */
public class LoginView extends VBox {
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final ComboBox<String> roleBox = new ComboBox<>();
    private final Label feedback = new Label();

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
        roleBox.getItems().addAll("Librarian", "Student");
        roleBox.setValue("Student");
        roleBox.setMaxWidth(300);

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);
        loginButton.setMaxWidth(300);
        loginButton.setOnAction(event -> login());
        passwordField.setOnAction(event -> login());

        feedback.setWrapText(true);
        feedback.setMaxWidth(300);

        getChildren().addAll(title, subtitle, usernameField, passwordField, roleBox,
                loginButton, feedback);
    }

    private void login() {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) username = "Demo User";

        Person user = createDemoUser(username, roleBox.getValue());
        SessionContext.setCurrentUser(user);
        Stage stage = (Stage) getScene().getWindow();
        stage.setTitle("Smart Library - Dashboard");
        Scene scene = new Scene(new MainLayout(), 1100, 700);
        UiComponents.applyStylesheet(scene);
        stage.setScene(scene);
    }

    private Person createDemoUser(String username, String role) {
        LocalDate today = LocalDate.now();
        if ("Student".equals(role)) {
            return new Student("DEMO-STUDENT", username, "student@example.com", "",
                    username, "demo", today, null, "STU001");
        }
        return new Librarian("DEMO-LIBRARIAN", username, "librarian@example.com", "",
                username, "demo", "LIB001");
    }
}
