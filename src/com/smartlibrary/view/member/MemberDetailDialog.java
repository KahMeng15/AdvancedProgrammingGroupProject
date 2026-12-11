
package com.smartlibrary.view.member;

import com.smartlibrary.model.Member;
import com.smartlibrary.model.Student;
import com.smartlibrary.model.Staff;
import com.smartlibrary.view.UiComponents;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.ColumnConstraints;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.stage.Window;

/**
 * Individual Record Viewer for a Member profile.
 * Displays:
 * - Personal Information: User ID, Name, User Type,
 *   Student/Staff ID, Email, Contact Number
 * - Membership dates (Start Date, End Date)
 * - Loan quota allowance
 *
 * Assigned to: Sarah (Member Module Lead)
 */
public class MemberDetailDialog extends Stage {

    public MemberDetailDialog(Window owner, Member member) {

        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Member details");

        GridPane details = new GridPane();
        details.setHgap(16);
        details.setVgap(9);
        details.getStyleClass().add("dialog-grid");

        details.getColumnConstraints().addAll(
                new ColumnConstraints(140),
                new ColumnConstraints(250)
        );

        add(details, 0, "User ID", member.getUserId());
        add(details, 1, "Name", member.getName());
        add(details, 2, "Member type", member.getUserType());

        // Display the correct Student or Staff ID
        if (member instanceof Student) {
            add(details, 3, "Student ID",
                    ((Student) member).getStudentId());

        } else if (member instanceof Staff) {
            add(details, 3, "Staff ID",
                    ((Staff) member).getStaffId());
        }

        add(details, 4, "Email", member.getEmail());
        add(details, 5, "Contact number", member.getContactNumber());
        add(details, 6, "Membership start",
                member.getMembershipStartDate());
        add(details, 7, "Membership end",
                member.getMembershipEndDate());
        add(details, 8, "Loan limit",
                member.getLoanLimit() + " books");

        Button close = new Button("Close");
        close.setOnAction(event -> close());

        VBox content = new VBox(
                16,
                details,
                UiComponents.dialogActions(close)
        ) {{
            setPadding(new Insets(18));
        }};

        content.getStyleClass().add("dialog-content");
        close.getStyleClass().add("secondary-button");

        Scene scene = new Scene(content, 440, 390);

        UiComponents.applyStylesheet(scene);

        setScene(scene);
        setMinWidth(440);
        setMinHeight(390);
    }

    private void add(
            GridPane grid,
            int row,
            String name,
            Object value
    ) {
        grid.addRow(
                row,
                new Label(name),
                new Label(value == null ? "—" : value.toString())
        );
    }
}
