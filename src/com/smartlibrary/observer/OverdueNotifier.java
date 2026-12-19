package com.smartlibrary.observer;

import java.util.ArrayList;
import java.util.List;

import com.smartlibrary.model.Loan;

/**
 * Concrete Subject in the Observer Pattern: keeps the list of registered
 * observers and notifies each one when the overdue checker finds results.
 */
public class OverdueNotifier implements OverdueSubject {

    private final List<OverdueObserver> observers = new ArrayList<>();

    @Override
    public void registerObserver(OverdueObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(OverdueObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(List<Loan> overdueLoans) {
        for (OverdueObserver observer : new ArrayList<>(observers)) {
            observer.onOverdueDetected(overdueLoans);
        }
    }
}
