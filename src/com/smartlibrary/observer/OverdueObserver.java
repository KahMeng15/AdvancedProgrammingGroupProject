package com.smartlibrary.observer;

import com.smartlibrary.model.Loan;
import java.util.List;

/**
 * Observer interface in the Observer Pattern.
 * Implemented by UI components that react to overdue alerts.
 * 
 * Assigned to: Qaiyyum (Threading + Observer Lead)
 */
public interface OverdueObserver {
    /**
     * Called when overdue loans are detected by the background thread.
     * Must be dispatched to JavaFX UI thread via Platform.runLater().
     */
    void onOverdueDetected(List<Loan> overdueLoans);
}

