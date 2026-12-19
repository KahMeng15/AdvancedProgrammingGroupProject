package com.smartlibrary.view;

import java.util.function.Consumer;
import java.util.function.Supplier;

import javafx.concurrent.Task;

/**
 * Runs a database read on a background thread (javafx.concurrent.Task)
 * and delivers the result to the UI thread, so slow network round trips
 * never freeze the interface.
 */
public final class UiBackgroundLoader {

    private UiBackgroundLoader() {
    }

    public static <T> void load(Supplier<T> work, Consumer<T> onSuccess) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() {
                return work.get();
            }
        };
        task.setOnSucceeded(event -> onSuccess.accept(task.getValue()));
        task.setOnFailed(event -> onSuccess.accept(null));
        Thread thread = new Thread(task, "ui-db-loader");
        thread.setDaemon(true);
        thread.start();
    }
}
