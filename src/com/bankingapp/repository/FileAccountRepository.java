package com.bankingapp.repository;

import com.bankingapp.model.Account;
import java.util.List;
import java.util.stream.Collectors;

public class FileAccountRepository implements AccountRepository {

    private final FileRepository<Account> fileRepository;
    private List<Account> accounts;

    public FileAccountRepository(String filePath) {
        this.fileRepository = new FileRepository<>(filePath);
        this.accounts = fileRepository.findAll();
    }

    @Override
    public void save(Account account) {
        accounts.add(account);
        fileRepository.saveAll(accounts);
    }

    @Override
    public void update(Account account) {
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getAccountNumber().equals(account.getAccountNumber())) {
                accounts.set(i, account);
                fileRepository.saveAll(accounts);
                return;
            }
        }
        throw new RuntimeException("Account not found: " + account.getAccountNumber());
    }

    @Override
    public Account findByAccountNumber(String accountNumber) {
        return accounts.stream()
                .filter(a -> a.getAccountNumber().equals(accountNumber))
                .findFirst().orElse(null);
    }

    @Override
    public List<Account> findByUserId(String userId) {
        return accounts.stream()
                .filter(a -> a.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Account> findAll() {
        return accounts;
    }

    @Override
    public void delete(String accountNumber) {
        accounts.removeIf(a -> a.getAccountNumber().equals(accountNumber));
        fileRepository.saveAll(accounts);
    }
}