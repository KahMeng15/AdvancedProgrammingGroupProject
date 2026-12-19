package com.smartlibrary.view;

import com.smartlibrary.service.OverdueCheckerService;
import com.smartlibrary.util.SessionContext;
import com.smartlibrary.view.book.BookManagementView;
import com.smartlibrary.view.dashboard.LibrarianDashboardView;
import com.smartlibrary.view.dashboard.MemberDashboardView;
import com.smartlibrary.view.loan.BorrowReturnView;
import com.smartlibrary.view.member.MemberManagementView;
import com.smartlibrary.view.overdue.OverdueFinesView;
import com.smartlibrary.view.overdue.OverduePopupAlert;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeRegular;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import java.util.ArrayList;
import java.util.List;
import javafx.stage.Stage;
import javafx.scene.Scene;

/**
 * Main application shell / container with navigation sidebar and dynamic content area.
 * Pure JavaFX implementation.
 * 
 * Assigned to: Qaiyyum (UI Mockup & Dashboard Lead)
 */
public class MainLayout extends BorderPane {
    private final boolean librarian;
    private final List<Button> navigationButtons = new ArrayList<>();
    private final OverdueCheckerService overdueChecker = new OverdueCheckerService();

    public MainLayout() {
        librarian = SessionContext.isLibrarian();
        getStyleClass().add("app-shell");
        setTop(createHeader());
        setLeft(createSidebar());
        showDashboard();
        if (librarian) {
            overdueChecker.registerObserver(new OverduePopupAlert());
            overdueChecker.startScheduler();
        }
    }

    private VBox createHeader() {
        HBox brandBox = new HBox(10,
                UiComponents.logo(42), new Label("Smart Library"));
        brandBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        brandBox.setOnMouseClicked(event -> showDashboard());
        brandBox.setStyle("-fx-cursor: hand;");
        Label brand = (Label) brandBox.getChildren().get(1);
        brand.getStyleClass().add("brand");
        Label user = new Label(SessionContext.getCurrentUser() == null
                ? "Hi, Guest" : "Hi, " + SessionContext.getCurrentUser().getName());
        user.getStyleClass().add("header-user");
        Button notifications = navButton("Notifications",
                new FontIcon(FontAwesomeRegular.BELL));
        notifications.setOnAction(event -> new NotificationDialog(getScene().getWindow()).showAndWait());
        String currentUserId = SessionContext.getCurrentUser() == null
                ? "" : SessionContext.getCurrentUser().getUserId();
        UiBackgroundLoader.load(
                () -> new com.smartlibrary.dao.NotificationDAO().countUnreadByUserId(currentUserId),
                unread -> {
                    if (unread != null && unread > 0) {
                        notifications.setText("Notifications (" + unread + ")");
                    }
                });
        HBox headerRow = new HBox(18, brandBox, UiComponents.spacer(),
                user, notifications);
        headerRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        VBox header = new VBox(headerRow);
        header.setPadding(new Insets(16, 24, 16, 24));
        header.getStyleClass().add("header");
        return header;
    }

    private VBox createSidebar() {
        Button dashboard = nav("Dashboard", new FontIcon(FontAwesomeSolid.CHART_BAR), event -> showDashboard());
        Button books = nav(librarian ? "Books" : "Search Books",
                new FontIcon(librarian
                        ? (org.kordamp.ikonli.Ikon) FontAwesomeSolid.BOOK
                        : (org.kordamp.ikonli.Ikon) FontAwesomeSolid.SEARCH),
                event -> showBooks());
        VBox links = new VBox(2, dashboard, books);
        if (librarian) {
            links.getChildren().addAll(
                    nav("Members", new FontIcon(FontAwesomeSolid.USERS), event -> showMembers()),
                    nav("Borrow & Return", new FontIcon(FontAwesomeSolid.EXCHANGE_ALT), event -> showLoans()),
                    nav("Overdue & Fines", new FontIcon(FontAwesomeSolid.CLOCK), event -> showOverdue()));
        } else {
            links.getChildren().addAll(
                    nav("My Loans", new FontIcon(FontAwesomeSolid.BOOK_READER), event -> showLoans()),
                    nav("My Fines", new FontIcon(FontAwesomeSolid.CREDIT_CARD), event -> showOverdue()));
        }
        Button active = navigationButtons.get(0);
        active.getStyleClass().add("active");
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Button logout = navButton("Log out", new FontIcon(FontAwesomeSolid.SIGN_OUT_ALT));
        logout.getStyleClass().add("logout-button");
        logout.setOnAction(event -> logout());
        VBox sidebar = new VBox(24, links, spacer, logout);
        sidebar.setPadding(new Insets(26, 16, 24, 16));
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }

    private void logout() {
        SessionContext.clear();
        Stage stage = (Stage) getScene().getWindow();
        stage.setTitle("Smart Library Management System");
        Scene scene = new Scene(new LoginView(), 1100, 700);
        UiComponents.applyStylesheet(scene);
        stage.setScene(scene);
    }

    private Button nav(String text, FontIcon icon, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = navButton(text, icon);
        button.setOnAction(event -> {
            navigationButtons.forEach(item -> item.getStyleClass().remove("active"));
            button.getStyleClass().add("active");
            action.handle(event);
        });
        navigationButtons.add(button);
        button.getStyleClass().add("nav-button");
        return button;
    }

    private Button navButton(String text, FontIcon icon) {
        Button button = new Button(text, icon);
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void showDashboard() {
        activateNavigation(0);
        setCenter(librarian ? new LibrarianDashboardView() : new MemberDashboardView());
    }

    public void showBooks() {
        activateNavigation(1);
        setCenter(new BookManagementView(librarian));
    }

    public void showMembers() {
        activateNavigation(2);
        setCenter(new MemberManagementView());
    }

    public void showLoans() {
        activateNavigation(librarian ? 3 : 2);
        setCenter(new BorrowReturnView(librarian));
    }

    public void showOverdue() {
        activateNavigation(librarian ? 4 : 3);
        setCenter(new OverdueFinesView(librarian, overdueChecker));
    }

    private void activateNavigation(int index) {
        if (index >= 0 && index < navigationButtons.size()) {
            navigationButtons.forEach(item -> item.getStyleClass().remove("active"));
            navigationButtons.get(index).getStyleClass().add("active");
        }
    }
}
