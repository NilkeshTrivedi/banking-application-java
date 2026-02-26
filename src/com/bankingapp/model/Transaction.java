package com.bankingapp.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;

    private String transactionId;
    private String accountNumber;
    private String toAccountNumber; // for TRANSFER only
    private String type;            // DEPOSIT / WITHDRAW / TRANSFER
    private double amount;
    private String description;
    private LocalDateTime timestamp;

    public Transaction() {}

    public Transaction(String transactionId, String accountNumber, String toAccountNumber,
                       String type, double amount, String description, LocalDateTime timestamp) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.toAccountNumber = toAccountNumber;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.timestamp = timestamp;
    }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getToAccountNumber() { return toAccountNumber; }
    public void setToAccountNumber(String toAccountNumber) { this.toAccountNumber = toAccountNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "Transaction{id='" + transactionId + "', from='" + accountNumber +
                "', to='" + toAccountNumber + "', type='" + type +
                "', amount=" + amount + ", time=" + timestamp + "}";
    }
}