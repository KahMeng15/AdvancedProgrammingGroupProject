package com.smartlibrary.view.book;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Standalone catalog launcher for local integration testing before team navigation is ready. */
public class BookCatalogApp extends Application {
    private BookManagementView catalog;

    @Override
    public void start(Stage stage) {
        boolean librarian = getParameters().getRaw().contains("--librarian");
        catalog = new BookManagementView(librarian);
        stage.setTitle("Smart Library — Book Catalog");
        stage.setScene(new Scene(catalog, 900, 540));
        stage.setMinWidth(720);
        stage.setMinHeight(420);
        stage.show();
    }

    @Override
    public void stop() {
        catalog.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
