package com.smartlibrary.model;

import com.smartlibrary.model.enums.PaymentMethod;
import java.time.LocalDate;

/**
 * Model representing a fine payment transaction.
 * 
 * Attributes to include:
 * - transactionId
 * - loanId
 * - amount
 * - paymentDate
 * - paymentMethod (PaymentMethod)
 * 
 * Assigned to: Izhan (Borrow/Return + Fines)
 */
public class Transaction {
    // Attributes to include: transactionId, amount, paymentMethod
    private final String transactionId;
    private final String loanId;
    private final double amount;
    private final LocalDate paymentDate;
    private final PaymentMethod paymentMethod;

    public Transaction(String transactionId, String loanId, double amount,
                       LocalDate paymentDate, PaymentMethod paymentMethod) {
        this.transactionId = required(transactionId, "Transaction ID");
        this.loanId = required(loanId, "Loan ID");
        if (amount < 0) throw new IllegalArgumentException("Amount cannot be negative.");
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod == null ? PaymentMethod.CASH : paymentMethod;
    }

    private static String required(String value, String field) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(field + " is required.");
        return result;
    }

    public String getTransactionId() { return transactionId; }
    public String getLoanId() { return loanId; }
    public double getAmount() { return amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
}
