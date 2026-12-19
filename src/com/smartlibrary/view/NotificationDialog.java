package com.smartlibrary.view;

import com.smartlibrary.util.DummyData;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

public class NotificationDialog extends Stage {
    public NotificationDialog(Window owner) {
        initOwner(owner);
        initModality(Modality.WINDOW_MODAL);
        setTitle("Notifications");

        Label title = new Label("Notifications");
        title.getStyleClass().add("dialog-title");
        VBox notifications = new VBox(10);
        DummyData.activities().stream()
                .filter(item -> "Alert".equals(item.getStatus()))
                .forEach(item -> {
                    Label text = new Label(item.getAction()
                            + "\n   " + item.getSubject() + " · " + item.getDateTime());
                    text.setWrapText(true);
                    FontIcon warningIcon = new FontIcon(FontAwesomeSolid.EXCLAMATION_TRIANGLE);
                    warningIcon.getStyleClass().add("icon-warning");
                    HBox notification = new HBox(8, warningIcon, text);
                    notification.getStyleClass().add("notification-item");
                    notifications.getChildren().add(notification);
                });
        if (notifications.getChildren().isEmpty()) {
            notifications.getChildren().add(new Label("No new notifications."));
        }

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
