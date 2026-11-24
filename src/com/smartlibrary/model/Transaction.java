package com.smartlibrary.model;

import java.time.LocalDate;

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
    // Transaction definition

    private String transactionId;
    private int loanId;
    private double amount;
    private LocalDate paymentDate;
    private PaymentMethod paymentMethod;

    //Used when a new payment is made
    public Transaction(int loanId, double amount, PaymentMethod paymentMethod) {
        this.loanId = loanId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentDate = LocalDate.now();
    }

    // Used when loading an EXISTING transaction from the database
    public Transaction(String transactionId, int loanId, double amount,LocalDate paymentDate, PaymentMethod paymentMethod) {
        this.transactionId = transactionId;
        this.loanId = loanId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionId() {
        return transactionId;
    }
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public int getLoanId() {
        return loanId; 
    }
    public double getAmount() { 
        return amount; 
    }
    public LocalDate getPaymentDate() { 
        return paymentDate; 
    }
    public PaymentMethod getPaymentMethod() { 
        return paymentMethod; 
    }

    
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
