package com.smartlibrary.view.member;

import com.smartlibrary.dao.MemberDAO;
import com.smartlibrary.model.Member;
import com.smartlibrary.model.Student;
import com.smartlibrary.model.Staff;
import com.smartlibrary.view.UiComponents;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.security.SecureRandom;
import java.time.LocalDate;

public class MemberFormDialog extends Stage {

    private final MemberDAO dao = new MemberDAO();
    private final SecureRandom random = new SecureRandom();

    public MemberFormDialog(Window owner) {
        this(owner, null);
    }

    public MemberFormDialog(Window owner, Member existing) {

        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);

        boolean isNewMember = existing == null;

        setTitle(isNewMember ? "Register Member" : "Edit Member");

        // Member details
        TextField name = new TextField(
                isNewMember ? "" : existing.getName()
        );

        TextField email = new TextField(
                isNewMember ? "" : existing.getEmail()
        );

        TextField contact = new TextField(
                isNewMember ? "" : existing.getContactNumber()
        );

        // Member type
        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Student", "Staff");

        if (existing instanceof Staff) {
            type.setValue("Staff");
        } else {
            type.setValue("Student");
        }

        type.setDisable(!isNewMember);

        // Student ID / Staff ID
        Label identityLabel = new Label();
        TextField identity = new TextField();

        identity.setEditable(false);

        if (existing instanceof Student) {
            identity.setText(
                    ((Student) existing).getStudentId()
            );
        } else if (existing instanceof Staff) {
            identity.setText(
                    ((Staff) existing).getStaffId()
            );
        }

        Label feedback = new Label();

        // Temporary password
        TextField password = new TextField();
        password.setEditable(false);

        Button generatePassword = new Button(
                "Generate New Password"
        );

        if (isNewMember) {
            password.setText(generateTemporaryPassword());
        } else {
            password.setPromptText("Existing password is unchanged");
            password.setDisable(true);
            generatePassword.setDisable(true);
        }

        generatePassword.setOnAction(event ->
                password.setText(generateTemporaryPassword())
        );

        HBox passwordBox = new HBox(
                8,
                password,
                generatePassword
        );

        HBox.setHgrow(password, Priority.ALWAYS);
        password.setMaxWidth(Double.MAX_VALUE);

        // Update identity field according to member type
        Runnable updateIdentityField = () -> {

            String selectedType = type.getValue();

            if ("Staff".equals(selectedType)) {
                identityLabel.setText("Staff ID *");
                identity.setPromptText("Automatically generated");
            } else {
                identityLabel.setText("Student ID *");
                identity.setPromptText("Automatically generated");
            }

            // Generate ID only when registering a new member
            if (isNewMember) {
                try {
                    identity.setText(
                            generateIdentityId(selectedType)
                    );

                    feedback.setText("");

                } catch (Exception ex) {
                    identity.clear();

                    feedback.setText(
                            "Unable to generate ID. Check database connection."
                    );

                    ex.printStackTrace();
                }
            }
        };

        updateIdentityField.run();

        type.setOnAction(event ->
                updateIdentityField.run()
        );

        // Form layout - original styling maintained
        GridPane fields = new GridPane();

        fields.setHgap(16);
        fields.setVgap(10);
        fields.getStyleClass().add("dialog-form");

        addField(fields, 0, "Full Name *", name);
        addField(fields, 1, "Member Type", type);

        fields.addRow(2, identityLabel, identity);

        addField(fields, 3, "Email *", email);
        addField(fields, 4, "Contact Number", contact);

        if (isNewMember) {
            addField(
                    fields,
                    5,
                    "Temporary Password",
                    passwordBox
            );
        }

        // Buttons - original UiComponents styling maintained
        Button save = UiComponents.actionButton(
                isNewMember ? "Register Member" : "Save Changes"
        );

        Button cancel = new Button("Cancel");

        cancel.getStyleClass().add("secondary-button");
        cancel.setOnAction(event -> close());

        // Save member using MemberDAO
        save.setOnAction(event -> {

            if (name.getText().isBlank()
                    || identity.getText().isBlank()
                    || email.getText().isBlank()
                    || (isNewMember && password.getText().isBlank())) {

                feedback.setText(
                        "Complete all required fields."
                );

                return;
            }

            try {
                // Preserve existing membership dates
                LocalDate startDate = isNewMember
                        ? LocalDate.now()
                        : existing.getMembershipStartDate();

                LocalDate endDate = isNewMember
                        ? null
                        : existing.getMembershipEndDate();

                String generatedId = identity.getText().trim();

                // Use generated ID as login ID and username
                String loginUsername = isNewMember
                        ? generatedId
                        : existing.getUsername();

                String passwordHash = isNewMember
                        ? password.getText()
                        : existing.getPasswordHash();

                Member member;

                // Create Student or Staff object
                if ("Staff".equals(type.getValue())) {

                    member = new Staff(
                            isNewMember ? generatedId : existing.getUserId(),
                            name.getText().trim(),
                            email.getText().trim(),
                            contact.getText().trim(),
                            loginUsername,
                            passwordHash,
                            startDate,
                            endDate,
                            isNewMember
                                    ? generatedId
                                    : ((Staff) existing).getStaffId()
                    );

                } else {

                    member = new Student(
                            isNewMember ? generatedId : existing.getUserId(),
                            name.getText().trim(),
                            email.getText().trim(),
                            contact.getText().trim(),
                            loginUsername,
                            passwordHash,
                            startDate,
                            endDate,
                            isNewMember
                                    ? generatedId
                                    : ((Student) existing).getStudentId()
                    );
                }

                boolean success;

                if (isNewMember) {
                    success = dao.insert(member);
                } else {
                    success = dao.update(member);
                }

                if (success) {

                    if (isNewMember) {
                        Alert alert = new Alert(
                                Alert.AlertType.INFORMATION
                        );

                        alert.initOwner(this);
                        alert.setTitle("Registration Successful");
                        alert.setHeaderText("Member registered successfully!");

                        alert.setContentText(
                                "Login ID: " + generatedId
                                        + "\nTemporary Password: " + passwordHash
                                        + "\n\nPlease record these login details."
                        );

                        alert.showAndWait();
                    }

                    close();

                } else {
                    feedback.setText(
                            "Unable to save member. "
                                    + "Check the database or duplicate IDs."
                    );
                }

            } catch (IllegalArgumentException ex) {

                feedback.setText(ex.getMessage());

            } catch (Exception ex) {

                feedback.setText(
                        "An error occurred: " + ex.getMessage()
                );

                ex.printStackTrace();
            }
        });

        // Dialog layout - original styling maintained
        VBox content = new VBox(
                16,
                fields,
                feedback,
                UiComponents.dialogActions(save, cancel)
        );

        content.getStyleClass().add("dialog-content");
        content.setPadding(new Insets(22));

        setScene(new Scene(
                content,
                540,
                isNewMember ? 510 : 480
        ));

        UiComponents.applyStylesheet(getScene());

        setMinWidth(540);
        setResizable(false);
    }

    /**
     * Generates a random 4-digit temporary password.
     */
    private String generateTemporaryPassword() {

        int number = 1000 + random.nextInt(9000);

        return String.valueOf(number);
    }

    /**
     * Generates the next Student ID or Staff ID
     * based on existing database records.
     */
    private String generateIdentityId(String memberType) {

        String prefix = "Staff".equals(memberType)
                ? "STF"
                : "STU";

        int maxNumber = 0;

        for (Member member : dao.findAll()) {

            String currentId = null;

            if ("Student".equals(memberType)
                    && member instanceof Student) {

                currentId = ((Student) member).getStudentId();

            } else if ("Staff".equals(memberType)
                    && member instanceof Staff) {

                currentId = ((Staff) member).getStaffId();
            }

            if (currentId != null
                    && currentId.matches(prefix + "\\d+")) {

                int number = Integer.parseInt(
                        currentId.substring(prefix.length())
                );

                maxNumber = Math.max(maxNumber, number);
            }
        }

        return String.format("%s%03d", prefix, maxNumber + 1);
    }

    // Add a labelled field to the form
    private void addField(
            GridPane grid,
            int row,
            String labelText,
            Node field
    ) {

        Label label = new Label(labelText);

        if (field instanceof javafx.scene.control.Control) {
            ((javafx.scene.control.Control) field)
                    .setMaxWidth(Double.MAX_VALUE);
        }

        GridPane.setHgrow(
                field,
                Priority.ALWAYS
        );

        grid.addRow(row, label, field);
    }
}
