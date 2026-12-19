package com.smartlibrary.service;

import com.smartlibrary.dao.LoanDAO;
import com.smartlibrary.dao.NotificationDAO;
import com.smartlibrary.model.Loan;
import com.smartlibrary.model.Notification;
import com.smartlibrary.observer.OverdueNotifier;
import com.smartlibrary.observer.OverdueObserver;
import com.smartlibrary.util.AppConstants;
import javafx.application.Platform;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Background scheduler that scans the database for overdue loans without
 * blocking the JavaFX UI. Results are dispatched to registered observers
 * through the OverdueNotifier (Observer Pattern) on the FX thread.
 */
public class OverdueCheckerService {

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "overdue-checker");
                thread.setDaemon(true);
                return thread;
            });
    private final OverdueNotifier notifier = new OverdueNotifier();
    private final LoanDAO loanDAO = new LoanDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    public void registerObserver(OverdueObserver observer) {
        notifier.registerObserver(observer);
    }

    public void removeObserver(OverdueObserver observer) {
        notifier.removeObserver(observer);
    }

    public void runCheckNow() {
        scheduler.execute(this::checkOverdueTask);
    }

    public void startScheduler() {
        scheduler.scheduleAtFixedRate(this::checkOverdueTask,
                AppConstants.OVERDUE_CHECK_INTERVAL_HOURS,
                AppConstants.OVERDUE_CHECK_INTERVAL_HOURS,
                TimeUnit.HOURS);
    }

    public void stopScheduler() {
        scheduler.shutdownNow();
    }

    private void checkOverdueTask() {
        try {
            loanDAO.updateOverdueStatuses();
            List<Loan> overdueLoans = loanDAO.findOverdueLoans();

            for (Loan loan : overdueLoans) {
                String notificationId = "N-" + loan.getLoanId();
                if (notificationDAO.findById(notificationId).isEmpty()) {
                    notificationDAO.insert(new Notification(
                            notificationId,
                            loan.getUserId(),
                            loan.getLoanId(),
                            "Your loan " + loan.getLoanId() + " is overdue. "
                                    + "A fine of RM0.50 per day applies.",
                            LocalDate.now(),
                            false));
                }
            }

            if (!overdueLoans.isEmpty()) {
                Platform.runLater(() -> notifier.notifyObservers(overdueLoans));
            }
        } catch (Exception e) {
            System.err.println("[OverdueCheckerService] check failed: " + e.getMessage());
        }
    }
}
