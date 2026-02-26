package com.bankingapp.repository;

import com.bankingapp.model.Transaction;
import java.util.List;

public interface TransactionRepository {
    void save(Transaction transaction);
    Transaction findById(String transactionId);
    List<Transaction> findByAccountNumber(String accountNumber);
    List<Transaction> findAll();
}