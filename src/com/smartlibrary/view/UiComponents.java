package com.smartlibrary.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class UiComponents {
    private UiComponents() {}

    public static void applyStylesheet(Scene scene) {
        var stylesheet = UiComponents.class.getResource("/css/style.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
            return;
        }

        java.io.File file = new java.io.File("resources/css/style.css");
        if (file.exists()) {
            scene.getStylesheets().add(file.toURI().toString());
        } else {
            System.err.println("Stylesheet not found: resources/css/style.css");
        }
    }

    public static Label pageTitle(String title, String subtitle) {
        Label heading = new Label(title);
        heading.getStyleClass().add("page-title");
        Label description = new Label(subtitle);
        description.getStyleClass().add("muted");
        VBox box = new VBox(4, heading, description);
        box.setPadding(new Insets(0, 0, 4, 0));
        return heading;
    }

    public static VBox pageHeading(String title, String subtitle) {
        Label heading = pageTitle(title, subtitle);
        return (VBox) heading.getParent();
    }

    public static Label sectionHeading(String text) {
        Label heading = new Label(text);
        heading.getStyleClass().add("section-title");
        return heading;
    }

    public static VBox card(String title, String value, String detail) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-label");
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("card-value");
        VBox card;
        if (detail == null || detail.isBlank()) {
            card = new VBox(10, titleLabel, valueLabel);
        } else {
            Label detailLabel = new Label(detail);
            detailLabel.getStyleClass().add("muted");
            card = new VBox(10, titleLabel, valueLabel, detailLabel);
        }
        card.getStyleClass().add("metric-card");
        card.setPrefWidth(0);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    public static ImageView logo(double size) {
        var resource = UiComponents.class.getResource("/img/library-logo.jpg");
        if (resource == null) {
            java.io.File file = new java.io.File("resources/img/library-logo.jpg");
            if (!file.exists()) return new ImageView();
            ImageView image = new ImageView(new Image(file.toURI().toString()));
            image.setFitWidth(size);
            image.setFitHeight(size);
            image.setPreserveRatio(true);
            return image;
        }
        ImageView image = new ImageView(new Image(resource.toExternalForm()));
        image.setFitWidth(size);
        image.setFitHeight(size);
        image.setPreserveRatio(true);
        return image;
    }

    public static <T> void setTableRows(TableView<T> table, int visibleRows) {
        table.setFixedCellSize(48);
        double height = visibleRows * 48 + 32;
        table.setPrefHeight(height);
        table.setMaxHeight(height);
    }

    public static <T> void limitTableRows(TableView<T> table, int visibleRows) {
        setTableRows(table, visibleRows);
    }

    public static Button actionButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("primary-button");
        return button;
    }

    public static HBox dialogActions(Button... buttons) {
        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.getStyleClass().add("dialog-actions");
        actions.getChildren().addAll(buttons);
        return actions;
    }

    public static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }
}
