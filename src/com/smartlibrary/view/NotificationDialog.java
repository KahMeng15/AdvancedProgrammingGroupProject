package com.smartlibrary.view;

import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import com.smartlibrary.dao.NotificationDAO;
import com.smartlibrary.model.Notification;
import com.smartlibrary.util.SessionContext;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

public class NotificationDialog extends Stage {
    public NotificationDialog(Window owner) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Notifications");

        Label title = new Label("Notifications");
        title.getStyleClass().add("dialog-title");
        VBox notifications = new VBox(10);
        notifications.getChildren().add(new Label("Loading…"));

        String userId = SessionContext.getCurrentUser() == null
                ? "" : SessionContext.getCurrentUser().getUserId();

        UiBackgroundLoader.load(() -> new NotificationDAO().findByUserId(userId), items -> {
            notifications.getChildren().clear();
            if (items == null) {
                Label error = new Label("Could not load notifications from the database.");
                error.setStyle("-fx-text-fill: #b42318;");
                notifications.getChildren().add(error);
                return;
            }
            if (items.isEmpty()) {
                notifications.getChildren().add(new Label("No new notifications."));
                return;
            }
            for (Notification note : items) {
                Label text = new Label(note.getMessage());
                text.setWrapText(true);
                FontIcon warningIcon = new FontIcon(FontAwesomeSolid.EXCLAMATION_TRIANGLE);
                warningIcon.getStyleClass().add("icon-warning");
                HBox notification = new HBox(8, warningIcon, text);
                notification.getStyleClass().add("notification-item");
                if (!note.isRead()) {
                    notification.setStyle("-fx-border-color: #b42318; -fx-border-width: 0 0 0 3;");
                }
                notifications.getChildren().add(notification);
            }
        });

        Button close = new Button("Close");
        close.getStyleClass().add("secondary-button");
        close.setOnAction(event -> close());
        VBox content = new VBox(16, title, notifications, UiComponents.dialogActions(close));
        content.setPadding(new Insets(20));
        content.getStyleClass().add("dialog-content");
        setScene(new Scene(content, 440, 390));
        UiComponents.applyStylesheet(getScene());
        setMinWidth(440);
        setMinHeight(390);
    }
}
