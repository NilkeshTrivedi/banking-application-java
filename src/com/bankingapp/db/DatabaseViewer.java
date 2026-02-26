package com.bankingapp.db;

import com.bankingapp.model.Account;
import com.bankingapp.model.Transaction;
import com.bankingapp.model.User;
import com.bankingapp.repository.FileAccountRepository;
import com.bankingapp.repository.FileTransactionRepository;
import com.bankingapp.repository.FileUserRepository;
import com.bankingapp.util.DateUtil;

import java.util.List;

/**
 * DatabaseViewer — human-readable console report of all stored .dat files.
 *
 * Run this class directly to inspect the "database" at any time:
 *   javac ... && java com.bankingapp.db.DatabaseViewer
 */
public class DatabaseViewer {

    public static void printReport(FileUserRepository userRepo,
                                   FileAccountRepository accountRepo,
                                   FileTransactionRepository txRepo) {

        String line  = "─".repeat(70);
        String dline = "═".repeat(70);

        System.out.println("\n" + dline);
        System.out.println("  📁  BANKING APPLICATION — DATABASE SNAPSHOT  [" + DateUtil.format(DateUtil.now()) + "]");
        System.out.println(dline);

        // ── USERS ──────────────────────────────────────────────────────────
        List<User> users = userRepo.findAll();
        System.out.println("\n  👤 USERS  (" + users.size() + " records)  →  data/users.dat");
        System.out.println(line);
        System.out.printf("  %-14s %-22s %-28s %-10s %-9s%n",
                "USER ID", "FULL NAME", "EMAIL", "ROLE", "STATUS");
        System.out.println(line);
        if (users.isEmpty()) {
            System.out.println("  (no users)");
        } else {
            for (User u : users) {
                System.out.printf("  %-14s %-22s %-28s %-10s %-9s%n",
                        u.getUserId(), u.getFullName(), u.getEmail(), u.getRole(), u.getStatus());
            }
        }

        // ── ACCOUNTS ───────────────────────────────────────────────────────
        List<Account> accounts = accountRepo.findAll();
        System.out.println("\n  🏦 ACCOUNTS  (" + accounts.size() + " records)  →  data/accounts.dat");
        System.out.println(line);
        System.out.printf("  %-16s %-14s %-12s %-12s %-8s%n",
                "ACCOUNT NUMBER", "USER ID", "TYPE", "BALANCE (₹)", "STATUS");
        System.out.println(line);
        if (accounts.isEmpty()) {
            System.out.println("  (no accounts)");
        } else {
            double totalBalance = 0;
            for (Account a : accounts) {
                System.out.printf("  %-16s %-14s %-12s %12.2f %-8s%n",
                        a.getAccountNumber(), a.getUserId(), a.getType(), a.getBalance(), a.getStatus());
                totalBalance += a.getBalance();
            }
            System.out.println(line);
            System.out.printf("  %-44s TOTAL: %,10.2f%n", "", totalBalance);
        }

        // ── TRANSACTIONS ───────────────────────────────────────────────────
        List<Transaction> txns = txRepo.findAll();
        System.out.println("\n  💳 TRANSACTIONS  (" + txns.size() + " records)  →  data/transactions.dat");
        System.out.println(line);
        System.out.printf("  %-16s %-16s %-16s %-10s %12s  %s%n",
                "TX ID", "FROM ACCOUNT", "TO ACCOUNT", "TYPE", "AMOUNT (₹)", "TIMESTAMP");
        System.out.println(line);
        if (txns.isEmpty()) {
            System.out.println("  (no transactions)");
        } else {
            for (Transaction t : txns) {
                System.out.printf("  %-16s %-16s %-16s %-10s %12.2f  %s%n",
                        t.getTransactionId(),
                        t.getAccountNumber(),
                        t.getToAccountNumber() != null ? t.getToAccountNumber() : "—",
                        t.getType(),
                        t.getAmount(),
                        DateUtil.format(t.getTimestamp()));
            }
        }

        System.out.println("\n" + dline + "\n");
    }
}