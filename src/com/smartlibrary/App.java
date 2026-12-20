package com.smartlibrary;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import com.smartlibrary.util.DatabaseConnection;
import com.smartlibrary.view.LoginView;
import com.smartlibrary.view.UiComponents;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseConnection.initializeDatabase();
        Scene scene = new Scene(new LoginView(), 1100, 700);
        UiComponents.applyStylesheet(scene);
        primaryStage.setTitle("Smart Library - Login");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(500);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
