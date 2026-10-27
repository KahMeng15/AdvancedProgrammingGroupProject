package com.smartlibrary.view.dashboard.components;

import com.smartlibrary.model.Loan;
import com.smartlibrary.observer.OverdueObserver;
import javafx.scene.layout.VBox;
import java.util.List;

/**
 * Alert and Recent Activity Panel in the dashboard.
 * Implements OverdueObserver to update dynamically when overdue loans are detected.
 * Pure JavaFX implementation.
 * 
 * Assigned to: Qaiyyum (Observer + Dashboard Lead)
 */
public class AlertPanel extends VBox implements OverdueObserver {

    @Override
    public void onOverdueDetected(List<Loan> overdueLoans) {
        // Platform.runLater safe UI update for overdue alerts
    }
}

