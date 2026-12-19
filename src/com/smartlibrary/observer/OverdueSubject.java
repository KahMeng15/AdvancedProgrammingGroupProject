package com.smartlibrary.observer;

import com.smartlibrary.model.Loan;

import java.util.List;

/**
 * Subject interface in the Observer Pattern: UI components register to
 * receive overdue-loan updates from the background checker.
 */
public interface OverdueSubject {
    void registerObserver(OverdueObserver observer);
    void removeObserver(OverdueObserver observer);
    void notifyObservers(List<Loan> overdueLoans);
}
