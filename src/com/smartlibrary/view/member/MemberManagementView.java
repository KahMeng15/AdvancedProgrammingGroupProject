package com.smartlibrary.view.member;

import com.smartlibrary.model.Member;
import com.smartlibrary.model.Student;
import com.smartlibrary.util.DummyData;
import com.smartlibrary.view.UiComponents;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.ObservableList;

/**
 * Member Management View for Librarian.
 * Features:
 * - TableView of registered members (Students and Staff)
 * - Search by name, UserID, Student/Staff ID
 * - Filter by Member Type
 * - Action buttons: Register Member, Edit Member, View Profile Details, Delete Member
 * Pure JavaFX implementation.
 * 
 * Assigned to: Sarah (Member Module Lead)
 */
public class MemberManagementView extends VBox {
    private Runnable refreshMembers = () -> {};
    private Runnable applyMemberFilter = () -> {};
    public MemberManagementView() {
        setPadding(new Insets(28));
        setSpacing(14);
        getChildren().add(UiComponents.pageHeading("Member Management", "Register and manage library members"));
        TextField search = new TextField();
        search.setPromptText("Search by name, user ID or student/staff ID");
        HBox.setHgrow(search, Priority.ALWAYS);
        ComboBox<String> memberType = new ComboBox<>();
        memberType.getItems().addAll("All Member Types", "Student");
        memberType.setValue("All Member Types");
        Button register = UiComponents.actionButton("Register Member");
        register.setOnAction(event -> {
            Window owner = getScene() == null ? null : getScene().getWindow();
            new MemberFormDialog(owner).showAndWait();
            refreshMembers.run();
            applyMemberFilter.run();
        });
        HBox filters = new HBox(8, search, memberType, register);
        filters.getStyleClass().add("filter-bar");
        getChildren().add(filters);

        TableView<MemberRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(column("User ID", "userId"), column("Name", "name"),
                column("Type", "type"), column("Email", "email"), column("Status", "status"));
        Label paginationText = new Label("Showing 0 members");
        ObservableList<MemberRow> source = FXCollections.observableArrayList();
        FilteredList<MemberRow> filtered = new FilteredList<>(source, row -> true);
        table.setItems(filtered);
        refreshMembers = () -> {
            source.clear();
            DummyData.members().forEach(member -> source.add(new MemberRow(member)));
        };
        refreshMembers.run();
        applyMemberFilter = () -> {
            String query = search.getText().trim().toLowerCase();
            String typeValue = memberType.getValue();
            filtered.setPredicate(row -> {
                boolean matchesText = query.isEmpty()
                        || row.getName().toLowerCase().contains(query)
                        || row.getUserId().toLowerCase().contains(query)
                        || row.getEmail().toLowerCase().contains(query);
                boolean matchesType = "All Member Types".equals(typeValue)
                        || row.getType().equalsIgnoreCase(typeValue);
                return matchesText && matchesType;
            });
            paginationText.setText("Showing " + filtered.size() + " "
                    + (filtered.size() == 1 ? "member" : "members"));
        };
        applyMemberFilter.run();
        search.textProperty().addListener((observable, oldValue, newValue) -> applyMemberFilter.run());
        memberType.valueProperty().addListener((observable, oldValue, newValue) -> applyMemberFilter.run());
        UiComponents.setTableRows(table, 10);
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && table.getSelectionModel().getSelectedItem() != null) {
                showDetails(table.getSelectionModel().getSelectedItem().getMember());
            }
        });
        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().add(table);
        Button view = new Button("View Profile");
        view.setOnAction(event -> {
            MemberRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) showDetails(selected.getMember());
        });
        Button edit = new Button("Edit Member");
        edit.setOnAction(event -> {
            MemberRow selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            Window owner = getScene() == null ? null : getScene().getWindow();
            new MemberFormDialog(owner, selected.getMember()).showAndWait();
            refreshMembers.run();
            applyMemberFilter.run();
        });
        Button deactivate = new Button("Deactivate");
        deactivate.setOnAction(event -> {
            MemberRow selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Deactivate member");
            alert.setHeaderText("Deactivate " + selected.getMember().getName() + "?");
            alert.setContentText("Remove this member from the displayed sample data?");
            if (alert.getDialogPane().getScene() != null) {
                UiComponents.applyStylesheet(alert.getDialogPane().getScene());
            }
            if (alert.showAndWait().orElse(javafx.scene.control.ButtonType.CANCEL)
                    == javafx.scene.control.ButtonType.OK) {
                DummyData.removeMember(selected.getMember().getUserId());
                refreshMembers.run();
                applyMemberFilter.run();
            }
        });
        HBox actions = new HBox(8, view, edit, deactivate);
        actions.getStyleClass().add("table-actions");
        HBox pagination = new HBox(10, paginationText);
        pagination.getStyleClass().add("pagination");
        HBox tableFooter = new HBox(10, actions, UiComponents.spacer(), pagination);
        tableFooter.getStyleClass().add("table-footer");
        tableFooter.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        getChildren().add(tableFooter);
    }

    private void showDetails(Member member) {
        Window owner = getScene() == null ? null : getScene().getWindow();
        new MemberDetailDialog(owner, member).showAndWait();
    }

    private TableColumn<MemberRow, String> column(String title, String property) {
        TableColumn<MemberRow, String> column = new TableColumn<>(title);
        if ("Name".equals(title) || "Email".equals(title)) column.setPrefWidth(200);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }

    public static final class MemberRow {
        private final Member member;
        private final String userId, name, type, email, status;
        public MemberRow(Member member) {
            this.member = member;
            this.userId = member.getUserId();
            this.name = member.getName();
            this.type = member.getUserType().name();
            this.email = member.getEmail();
            this.status = "Active";
        }
        public Member getMember() { return member; }
        public String getUserId() { return userId; }
        public String getName() { return name; }
        public String getType() { return type; }
        public String getEmail() { return email; }
        public String getStatus() { return status; }
    }
}
