package com.smartlibrary.view.overdue;

import com.smartlibrary.model.Loan;
import com.smartlibrary.observer.OverdueObserver;
import javafx.stage.Stage;
import java.util.List;

/**
 * Modal Popup Alert triggered by the background OverdueChecker thread.
 * Implements OverdueObserver to display immediate notification when overdue items are found.
 * Dispatched safely via Platform.runLater().
 * 
 * Assigned to: Qaiyyum (Observer + Threading Lead)
 */
public class OverduePopupAlert extends Stage implements OverdueObserver {

    @Override
    public void onOverdueDetected(List<Loan> overdueLoans) {
        // Show popup notification on JavaFX UI thread
    }
}

