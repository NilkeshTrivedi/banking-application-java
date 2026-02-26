package com.bankingapp;

import com.bankingapp.repository.FileAccountRepository;
import com.bankingapp.repository.FileTransactionRepository;
import com.bankingapp.repository.FileUserRepository;
import com.bankingapp.service.AccountService;
import com.bankingapp.service.UserService;

public class AppContext {

    private static final String USERS_FILE        = "data/users.dat";
    private static final String ACCOUNTS_FILE     = "data/accounts.dat";
    private static final String TRANSACTIONS_FILE = "data/transactions.dat";

    public final FileUserRepository        userRepository;
    public final FileAccountRepository     accountRepository;
    public final FileTransactionRepository transactionRepository;

    public final UserService    userService;
    public final AccountService accountService;

    public AppContext() {
        userRepository        = new FileUserRepository(USERS_FILE);
        accountRepository     = new FileAccountRepository(ACCOUNTS_FILE);
        transactionRepository = new FileTransactionRepository(TRANSACTIONS_FILE);

        userService    = new UserService(userRepository);
        accountService = new AccountService(accountRepository, transactionRepository);
    }
}