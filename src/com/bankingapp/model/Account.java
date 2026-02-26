package com.bankingapp.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Account implements Serializable {

    private static final long serialVersionUID = 1L;

    private String accountNumber;
    private String userId;
    private double balance;
    private String status;   // ACTIVE / FROZEN / CLOSED
    private String type;     // SAVINGS / CHECKING
    private LocalDateTime createdAt;

    public Account() {}

    public Account(String accountNumber, String userId, double balance,
                   String status, String type, LocalDateTime createdAt) {
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.balance = balance;
        this.status = status;
        this.type = type;
        this.createdAt = createdAt;
    }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void deposit(double amount) {
        this.balance += amount;
    }

    public boolean withdraw(double amount) {
        if (amount > balance) return false;
        this.balance -= amount;
        return true;
    }

    @Override
    public String toString() {
        return "Account{accountNumber='" + accountNumber + "', userId='" + userId +
                "', balance=" + balance + ", type='" + type + "', status='" + status + "'}";
    }
}