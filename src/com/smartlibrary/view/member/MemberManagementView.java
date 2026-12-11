
package com.smartlibrary.view.member;

import com.smartlibrary.dao.MemberDAO;
import com.smartlibrary.model.Member;
import com.smartlibrary.view.UiComponents;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.List;

public class MemberManagementView extends VBox {

    // Connect to MemberDAO
    private final MemberDAO dao = new MemberDAO();

    public MemberManagementView() {

        setPadding(new Insets(28));
        setSpacing(14);

        getChildren().add(
                UiComponents.pageHeading(
                        "Member Management",
                        "Register and manage library members"
                )
        );

        // Search field
        TextField search = new TextField();
        search.setPromptText(
                "Search by name, user ID or student/staff ID"
        );
        HBox.setHgrow(search, Priority.ALWAYS);

        // Member type filter
        ComboBox<String> memberType = new ComboBox<>();
        memberType.getItems().addAll(
                "All Member Types",
                "Student",
                "Staff"
        );
        memberType.setValue("All Member Types");

        // Register button
        Button register = UiComponents.actionButton("Register Member");

        // Table
        TableView<MemberRow> table = new TableView<>();
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.getColumns().addAll(
                column("User ID", "userId"),
                column("Name", "name"),
                column("Type", "type"),
                column("Email", "email"),
                column("Status", "status")
        );

        // Table data
        ObservableList<MemberRow> source =
                FXCollections.observableArrayList();

        FilteredList<MemberRow> filtered =
                new FilteredList<>(source, row -> true);

        table.setItems(filtered);

        Label paginationText = new Label();

        // Load members from database
        Runnable refreshMembers = () -> {

            try {
                source.clear();

                List<Member> members = dao.findAll();

                for (Member member : members) {
                    source.add(new MemberRow(member));
                }

                paginationText.setText(
                        "Showing " + source.size() + " members"
                );

            } catch (Exception ex) {
                showError("Unable to load members", ex);
            }
        };

        // Apply search and member type filter
        Runnable applyMemberFilter = () -> {

            String query = search.getText().trim();
            String selectedType = memberType.getValue();

            try {

                List<Member> results;

                if (query.isEmpty()) {
                    results = dao.findAll();
                } else {
                    results = dao.search(query);
                }

                source.clear();

                for (Member member : results) {

                    String type = member.getUserType().name();

                    boolean matchesType =
                            "All Member Types".equals(selectedType)
                            || type.equalsIgnoreCase(selectedType);

                    if (matchesType) {
                        source.add(new MemberRow(member));
                    }
                }

                paginationText.setText(
                        "Showing " + source.size()
                                + (source.size() == 1
                                ? " member"
                                : " members")
                );

            } catch (Exception ex) {
                showError("Unable to search members", ex);
            }
        };

        // Register member
        register.setOnAction(event -> {

            Window owner = getScene() == null
                    ? null
                    : getScene().getWindow();

            new MemberFormDialog(owner).showAndWait();

            refreshMembers.run();
            applyMemberFilter.run();
        });

        HBox filters = new HBox(
                8,
                search,
                memberType,
                register
        );

        filters.getStyleClass().add("filter-bar");
        getChildren().add(filters);

        // Initial database loading
        refreshMembers.run();
        applyMemberFilter.run();

        // Search listener
        search.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        applyMemberFilter.run()
        );

        // Filter listener
        memberType.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        applyMemberFilter.run()
        );

        // Double-click to view member details
        table.setOnMouseClicked(event -> {

            if (event.getClickCount() == 2
                    && table.getSelectionModel().getSelectedItem() != null) {

                showDetails(
                        table.getSelectionModel()
                                .getSelectedItem()
                                .getMember()
                );
            }
        });

        UiComponents.setTableRows(table, 10);

        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().add(table);

        // View Profile button
        Button view = new Button("View Profile");

        view.setOnAction(event -> {

            MemberRow selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                showDetails(selected.getMember());
            }
        });

        // Edit Member button
        Button edit = new Button("Edit Member");

        edit.setOnAction(event -> {

            MemberRow selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage("Please select a member to edit.");
                return;
            }

            Window owner = getScene() == null
                    ? null
                    : getScene().getWindow();

            new MemberFormDialog(
                    owner,
                    selected.getMember()
            ).showAndWait();

            refreshMembers.run();
            applyMemberFilter.run();
        });

        // Delete Member button
        Button delete = new Button("Delete Member");

        delete.setOnAction(event -> {

            MemberRow selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage("Please select a member to delete.");
                return;
            }

            Alert alert = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            alert.setTitle("Delete Member");
            alert.setHeaderText(
                    "Delete " + selected.getMember().getName() + "?"
            );

            alert.setContentText(
                    "This will permanently delete the member record."
            );

            if (alert.showAndWait().orElse(ButtonType.CANCEL)
                    == ButtonType.OK) {

                boolean success = dao.delete(
                        selected.getMember().getUserId()
                );

                if (success) {
                    refreshMembers.run();
                    applyMemberFilter.run();
                } else {
                    showMessage("Unable to delete member.");
                }
            }
        });

        // Table actions
        HBox actions = new HBox(
                8,
                view,
                edit,
                delete
        );

        actions.getStyleClass().add("table-actions");

        HBox pagination = new HBox(
                10,
                paginationText
        );

        pagination.getStyleClass().add("pagination");

        HBox tableFooter = new HBox(
                10,
                actions,
                UiComponents.spacer(),
                pagination
        );

        tableFooter.getStyleClass().add("table-footer");

        tableFooter.setAlignment(
                javafx.geometry.Pos.CENTER_LEFT
        );

        getChildren().add(tableFooter);
    }

    // Show member details
    private void showDetails(Member member) {

        Window owner = getScene() == null
                ? null
                : getScene().getWindow();

        new MemberDetailDialog(owner, member).showAndWait();
    }

    // Display error message
    private void showError(String message, Exception ex) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Member Management Error");
        alert.setHeaderText(message);
        alert.setContentText(ex.getMessage());

        alert.showAndWait();
    }

    // Display information message
    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Member Management");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // Table column creation
    private TableColumn<MemberRow, String> column(
            String title,
            String property
    ) {

        TableColumn<MemberRow, String> column =
                new TableColumn<>(title);

        if ("Name".equals(title) || "Email".equals(title)) {
            column.setPrefWidth(200);
        }

        column.setCellValueFactory(
                new PropertyValueFactory<>(property)
        );

        return column;
    }

    // Member table row
    public static final class MemberRow {

        private final Member member;

        private final String userId;
        private final String name;
        private final String type;
        private final String email;
        private final String status;

        public MemberRow(Member member) {

            this.member = member;

            this.userId = member.getUserId();
            this.name = member.getName();
            this.type = member.getUserType().name();
            this.email = member.getEmail();

            this.status = "Active";
        }

        public Member getMember() {
            return member;
        }

        public String getUserId() {
            return userId;
        }

        public String getName() {
            return name;
        }

        public String getType() {
            return type;
        }

        public String getEmail() {
            return email;
        }

        public String getStatus() {
            return status;
        }
    }
}
