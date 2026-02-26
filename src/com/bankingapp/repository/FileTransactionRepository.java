package com.bankingapp.repository;

import com.bankingapp.model.Transaction;
import java.util.List;
import java.util.stream.Collectors;

public class FileTransactionRepository implements TransactionRepository {

    private final FileRepository<Transaction> fileRepository;
    private List<Transaction> transactions;

    public FileTransactionRepository(String filePath) {
        this.fileRepository = new FileRepository<>(filePath);
        this.transactions = fileRepository.findAll();
    }

    @Override
    public void save(Transaction transaction) {
        transactions.add(transaction);
        fileRepository.saveAll(transactions);
    }

    @Override
    public Transaction findById(String transactionId) {
        return transactions.stream()
                .filter(t -> t.getTransactionId().equals(transactionId))
                .findFirst().orElse(null);
    }

    @Override
    public List<Transaction> findByAccountNumber(String accountNumber) {
        return transactions.stream()
                .filter(t -> accountNumber.equals(t.getAccountNumber())
                        || accountNumber.equals(t.getToAccountNumber()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findAll() {
        return transactions;
    }
}