package com.bankingapp.service;

import com.bankingapp.model.Account;
import com.bankingapp.repository.AccountRepository;

public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }

    public void createAccount(Account account){
        if(accountRepository.findByAccountNumber(account.getAccountNumber()) != null){
            throw new RuntimeException("Account already exists");
        }
        accountRepository.save(account);
    }

    public void deposit(String accountNumber, double amount){
        if(amount <= 0){
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber);
        if(account == null){
            throw new RuntimeException("Account not found");
        }

        account.deposit(amount);
        accountRepository.save(account);
    }

    public void withdraw(String accountNumber, double amount){
        if(amount <= 0){
            throw new IllegalArgumentException("Withdrawl amount must be positive");
        }
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new RuntimeException("Account not found");
        }

        if (!account.withdraw(amount)) {
            throw new RuntimeException("Insufficient balance");
        }

        accountRepository.save(account);
    }
}
