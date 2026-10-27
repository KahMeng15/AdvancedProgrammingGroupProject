package com.smartlibrary.service;

/**
 * Multithreading Service:
 * Background thread running periodically (via ScheduledExecutorService)
 * to scan the database for overdue loans without freezing the JavaFX UI.
 * Integrates with OverdueNotifier (Observer Pattern) and uses Platform.runLater()
 * to alert the UI.
 * 
 * Assigned to: Qaiyyum (Threading + Observer Lead)
 */
public class OverdueCheckerService {
    // ScheduledExecutorService instance
    // startScheduler(long interval, TimeUnit unit)
    // stopScheduler()
    // checkOverdueTask()
}

