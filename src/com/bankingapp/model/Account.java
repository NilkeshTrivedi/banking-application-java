package com.bankingapp.model;

import java.io.Serializable;

public class Account implements Serializable{

    private static final long serialVersionUID = 1L;

    private String accountNumber;
    private String userId;
    private double balance;
    private String status;

    public Account(){
    }

    public Account(String accountNumber, String userId, double balance, String status) {
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.balance = balance;
        this.status = status;
    }

    // Getters & Setters
    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void deposit(double amount){
        this.balance += amount;
    }

    public boolean withdraw(double amount){
        if(amount > balance){
            return false;
        }
        this.balance -= amount;
        return true;
    }

    @Override
    public String toString(){
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", userId='" + userId + '\'' +
                ", balance=" + balance +
                ", status='" + status + '\'' +
                '}';
    }
}
