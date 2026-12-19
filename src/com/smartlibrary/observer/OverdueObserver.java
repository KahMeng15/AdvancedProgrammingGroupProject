package com.smartlibrary.observer;

import java.util.List;

import com.smartlibrary.model.Loan;

/**
 * Observer interface in the Observer Pattern.
 * Implemented by UI components that react to overdue alerts.
 */
public interface OverdueObserver {
    /**
     * Called when overdue loans are detected by the background thread.
     * Must be dispatched to JavaFX UI thread via Platform.runLater().
     */
    void onOverdueDetected(List<Loan> overdueLoans);
}

