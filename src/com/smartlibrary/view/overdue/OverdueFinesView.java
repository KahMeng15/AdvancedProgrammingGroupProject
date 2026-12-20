package com.smartlibrary.view.overdue;

import java.util.HashMap;
import java.util.Map;

import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import com.smartlibrary.dao.BookDAO;
import com.smartlibrary.dao.MemberDAO;
import com.smartlibrary.model.Book;
import com.smartlibrary.model.Member;
import com.smartlibrary.model.Person;
import com.smartlibrary.service.FineService.FineRecord;
import com.smartlibrary.service.FineService;
import com.smartlibrary.service.OverdueCheckerService;
import com.smartlibrary.util.SessionContext;
import com.smartlibrary.view.UiComponents;

public class OverdueFinesView extends VBox {
    private static final String ALL_PAYMENTS = "All payments";

    private final FineService fineService = new FineService();
    private final MemberDAO memberDAO = new MemberDAO();
    private final BookDAO bookDAO = new BookDAO();
    private final boolean librarian;
    private final String currentUserId;

    private final ObservableList<FineRow> source = FXCollections.observableArrayList();
    private final ComboBox<String> paymentFilter = new ComboBox<>();
    private final Label overdueValue;
    private final Label finesValue;
    private final Label count = new Label();
    private final Label feedback = new Label();

    public OverdueFinesView() {
        this(true, null);
    }

    public OverdueFinesView(boolean librarian, OverdueCheckerService checker) {
        this.librarian = librarian;
        Person user = SessionContext.getCurrentUser();
        this.currentUserId = user == null ? "" : user.getUserId();

        setPadding(new Insets(28));
        setSpacing(14);
        String title = librarian ? "Overdue & Fines" : "My Fines";
        String subtitle = librarian
                ? "Review overdue loans and outstanding payments"
                : "View your overdue loans and outstanding payments";
        getChildren().add(UiComponents.pageHeading(title, subtitle));

        VBox overdueCard = UiComponents.card(
                librarian ? "Overdue Loans" : "My Overdue Loans", "0", "");
        VBox finesCard = UiComponents.card(
                "Outstanding Fines", "RM0.00", "");
        overdueValue = (Label) overdueCard.getChildren().get(1);
        finesValue = (Label) finesCard.getChildren().get(1);
        HBox cards = new HBox(10, overdueCard, finesCard);
        for (javafx.scene.Node card : cards.getChildren()) {
            if (card instanceof javafx.scene.layout.Region) {
                HBox.setHgrow(card, Priority.ALWAYS);
            }
        }
        getChildren().add(cards);

        TextField search = new TextField();
        search.setPromptText(librarian
                ? "Search by loan ID, member or book"
                : "Search by loan ID or book");
        HBox.setHgrow(search, Priority.ALWAYS);
        paymentFilter.getItems().addAll(ALL_PAYMENTS, "Unpaid", "Paid");
        paymentFilter.setValue(librarian ? "Unpaid" : ALL_PAYMENTS);
        HBox filters = new HBox(10, search, paymentFilter);
        filters.getStyleClass().add("filter-bar");
        getChildren().add(filters);

        TableView<FineRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        FilteredList<FineRow> filtered =
                new FilteredList<>(source, row -> true);
        table.setItems(filtered);
        table.getColumns().add(column("Loan ID", "loan"));
        if (librarian) {
            table.getColumns().add(column("Member", "member"));
        }
        table.getColumns().add(column("Book", "book"));
        table.getColumns().add(column("Days Late", "days"));
        table.getColumns().add(column("Fine", "fine"));
        table.getColumns().add(column("Payment", "payment"));

        Runnable reload = () -> source.setAll(loadRows());
        Runnable applyFilter = () -> {
            String query = search.getText().trim().toLowerCase();
            String payment = paymentFilter.getValue();
            filtered.setPredicate(row -> {
                boolean matchesText = query.isEmpty()
                        || row.getLoan().toLowerCase().contains(query)
                        || row.getMember().toLowerCase().contains(query)
                        || row.getBook().toLowerCase().contains(query);
                boolean matchesPayment = ALL_PAYMENTS.equals(payment)
                        || row.getPayment().equalsIgnoreCase(payment);
                return matchesText && matchesPayment;
            });
            count.setText("Showing " + filtered.size() + " "
                    + (filtered.size() == 1 ? "overdue loan" : "overdue loans"));

        // cards count only unpaid fines
            int unpaidCount = 0;
            double total = 0.0;
            for (FineRow row : source) {
                if ("Unpaid".equals(row.getPayment())) {
                    unpaidCount++;
                    total += row.getFineAmount();
                }
            }
            overdueValue.setText(String.valueOf(unpaidCount));
            finesValue.setText(String.format("RM%.2f", total));
        };

        reload.run();
        applyFilter.run();
        search.textProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());
        paymentFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());

        UiComponents.setTableRows(table, 6);
        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().add(table);

        Button details = new Button("View Details");
        details.setOnAction(event -> {
            FineRow selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                new OverdueDetailDialog(getScene().getWindow(), selected.getLoan(),
                        selected.getMember(), selected.getBook(), selected.getDays(),
                        String.format("RM%.2f", selected.getFineAmount()),
                        selected.getPayment()).showAndWait();
            }
        });
        Button refresh = new Button("Refresh");
        refresh.setOnAction(event -> {
            reload.run();
            applyFilter.run();
        });
        HBox actions = new HBox(8, details, refresh);
        actions.getStyleClass().add("table-actions");

        if (librarian) {
            Runnable afterMutation = () -> {
                reload.run();
                applyFilter.run();
            };
            Button recordPayment = UiComponents.actionButton("Record Payment");
            recordPayment.setOnAction(event -> recordPayment(table, afterMutation));
            actions.getChildren().add(recordPayment);
            if (checker != null) {
                Button runCheck = new Button("Run Overdue Check");
                runCheck.setOnAction(event -> {
                    feedback.setText("Running overdue check…");
                    feedback.setStyle("");
                    checker.runCheckNow();
                    PauseTransition done = new PauseTransition(
                            Duration.seconds(4));
                    done.setOnFinished(event2 -> {
                        reload.run();
                        applyFilter.run();
                    });
                    done.play();
                });
                actions.getChildren().add(runCheck);
            }
        }

        feedback.getStyleClass().add("muted");
        HBox pagination = new HBox(10, count);
        pagination.getStyleClass().add("pagination");
        HBox tableFooter = new HBox(10, actions, UiComponents.spacer(), pagination);
        tableFooter.getStyleClass().add("table-footer");
        tableFooter.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(tableFooter, feedback);
    }

    private TableColumn<FineRow, String> column(String title, String property) {
        TableColumn<FineRow, String> column = new TableColumn<>(title);
        if ("Member".equals(title) || "Book".equals(title)) column.setPrefWidth(190);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        return column;
    }

    private java.util.List<FineRow> loadRows() {
        Map<String, String> memberNames = new HashMap<>();
        for (Member member : memberDAO.findAll()) {
            memberNames.put(member.getUserId(), member.getName());
        }
        Map<String, String> bookTitles = new HashMap<>();
        for (Book book : bookDAO.findAll()) {
            bookTitles.put(book.getAssetNumber(), book.getTitle());
        }

        java.util.List<FineRow> rows = new java.util.ArrayList<>();
        for (FineRecord record : fineService.findFineRecords(currentUserId, librarian)) {
            String memberName = memberNames.getOrDefault(record.getUserId(), record.getUserId());
            String bookTitle = bookTitles.getOrDefault(record.getAssetNumber(), record.getAssetNumber());
            rows.add(new FineRow(record, memberName, bookTitle));
        }
        return rows;
    }

    private void recordPayment(TableView<FineRow> table, Runnable refresh) {
        FineRow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setFeedbackError("Select a fine to record its payment.");
            return;
        }
        if ("Paid".equals(selected.getPayment())) {
            setFeedbackError("This fine is already fully paid.");
            return;
        }
        new RecordPaymentDialog(getScene().getWindow(), selected.getRecord(),
                selected.getMember())
                .showAndWait();
        refresh.run();
        feedback.setText("Payment recorded for " + selected.getLoan()
                + ". The table above is up to date.");
    }

    private void setFeedbackError(String message) {
        feedback.setText(message);
        feedback.setStyle("-fx-text-fill: #b42318;");
    }

    public static final class FineRow {
        private final FineRecord record;
        private final String member, book;
        public FineRow(FineRecord record, String member, String book) {
            this.record = record;
            this.member = member;
            this.book = book;
        }
        public String getLoan() { return record.getLoanId(); }
        public String getMember() { return member; }
        public String getBook() { return book; }
        public String getDays() { return String.valueOf(record.getDaysLate()); }
        public String getFine() { return String.format("RM%.2f", record.getFine()); }
        public double getFineAmount() { return record.getFine(); }
        public String getPayment() { return record.isSettled() ? "Paid" : "Unpaid"; }
        public FineRecord getRecord() { return record; }
    }
}
