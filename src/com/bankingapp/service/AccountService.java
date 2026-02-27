package com.bankingapp.service;

import com.bankingapp.model.Account;
import com.bankingapp.model.Transaction;
import com.bankingapp.repository.AccountRepository;
import com.bankingapp.repository.TransactionRepository;
import com.bankingapp.util.DateUtil;
import com.bankingapp.util.IdGeneratorUtil;

import java.util.List;

public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // ─── Account Lifecycle ───────────────────────────────────────────────────

    public Account openAccount(String userId, String type, double initialDeposit) {
        if (initialDeposit < 0) throw new IllegalArgumentException("Initial deposit cannot be negative.");
        String accNumber = IdGeneratorUtil.generateAccountNumber();
        Account account = new Account(accNumber, userId, initialDeposit, "ACTIVE", type, DateUtil.now());
        accountRepository.save(account);
        if (initialDeposit > 0) {
            recordTransaction(accNumber, null, "DEPOSIT", initialDeposit, "Initial deposit");
        }
        return account;
    }

    public void freezeAccount(String accountNumber) {
        Account account = getActiveAccount(accountNumber);
        account.setStatus("FROZEN");
        accountRepository.update(account);
    }

    public void unfreezeAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) throw new RuntimeException("Account not found.");
        account.setStatus("ACTIVE");
        accountRepository.update(account);
    }

    public void closeAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) throw new RuntimeException("Account not found.");
        if (account.getBalance() > 0) {
            throw new RuntimeException("Cannot close account with non-zero balance. Withdraw ₹" + account.getBalance() + " first.");
        }
        account.setStatus("CLOSED");
        accountRepository.update(account);
    }

    // ─── Transactions (with ownership verification) ───────────────────────────

    /**
     * Deposit — only the account owner can deposit into their own account.
     */
    public void deposit(String requestingUserId, String accountNumber, double amount, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");
        Account account = getActiveAccount(accountNumber);
        verifyOwnership(requestingUserId, account, "deposit into");
        account.deposit(amount);
        accountRepository.update(account);
        recordTransaction(accountNumber, null, "DEPOSIT", amount,
                description != null ? description : "Deposit");
    }

    /**
     * Withdraw — only the account owner can withdraw from their own account.
     */
    public void withdraw(String requestingUserId, String accountNumber, double amount, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive.");
        Account account = getActiveAccount(accountNumber);
        verifyOwnership(requestingUserId, account, "withdraw from");
        if (!account.withdraw(amount)) {
            throw new RuntimeException("Insufficient balance. Available: ₹" + account.getBalance());
        }
        accountRepository.update(account);
        recordTransaction(accountNumber, null, "WITHDRAW", amount,
                description != null ? description : "Withdrawal");
    }

    /**
     * Transfer — only the owner of the FROM account can initiate a transfer.
     * The TO account can belong to anyone (that's the point of a transfer).
     */
    public void transfer(String requestingUserId, String fromAccountNumber,
                         String toAccountNumber, double amount, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Transfer amount must be positive.");
        if (fromAccountNumber.equals(toAccountNumber))
            throw new IllegalArgumentException("Cannot transfer to the same account.");

        Account from = getActiveAccount(fromAccountNumber);
        Account to   = getActiveAccount(toAccountNumber);

        // ✅ Security gate — only the owner of FROM account can send money
        verifyOwnership(requestingUserId, from, "transfer from");

        if (!from.withdraw(amount)) {
            throw new RuntimeException("Insufficient balance. Available: ₹" + from.getBalance());
        }
        to.deposit(amount);

        accountRepository.update(from);
        accountRepository.update(to);

        recordTransaction(fromAccountNumber, toAccountNumber, "TRANSFER", amount,
                description != null ? description : "Transfer to " + toAccountNumber);
    }

    // ─── Queries ─────────────────────────────────────────────────────────────

    /**
     * Get account — only owner can view their own account.
     */
    public Account getAccount(String requestingUserId, String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) throw new RuntimeException("Account not found: " + accountNumber);
        verifyOwnership(requestingUserId, account, "view");
        return account;
    }

    /**
     * Admin-only — no ownership check.
     */
    public Account getAccountAdmin(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) throw new RuntimeException("Account not found: " + accountNumber);
        return account;
    }

    public List<Account> getAccountsByUser(String userId) {
        return accountRepository.findByUserId(userId);
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    /**
     * Transaction history — only owner can view their account's history.
     */
    public List<Transaction> getTransactionHistory(String requestingUserId, String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) throw new RuntimeException("Account not found: " + accountNumber);
        verifyOwnership(requestingUserId, account, "view transactions of");
        return transactionRepository.findByAccountNumber(accountNumber);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public double getBalance(String requestingUserId, String accountNumber) {
        return getAccount(requestingUserId, accountNumber).getBalance();
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    /**
     * Core security check — verifies the requesting user owns the account.
     * This is called before every sensitive operation.
     */
    private void verifyOwnership(String requestingUserId, Account account, String action) {
        if (!account.getUserId().equals(requestingUserId)) {
            throw new RuntimeException(
                    "❌ Unauthorized: You do not have permission to " + action +
                            " account " + account.getAccountNumber() + "."
            );
        }
    }

    private Account getActiveAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) throw new RuntimeException("Account not found: " + accountNumber);
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new RuntimeException("Account is " + account.getStatus() + " and cannot be used for transactions.");
        }
        return account;
    }

    private void recordTransaction(String from, String to, String type, double amount, String description) {
        Transaction tx = new Transaction(
                IdGeneratorUtil.generateTransactionId(),
                from, to, type, amount, description, DateUtil.now()
        );
        transactionRepository.save(tx);
    }
}