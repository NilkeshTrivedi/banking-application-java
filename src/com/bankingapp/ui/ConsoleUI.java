package com.bankingapp.ui;

import com.bankingapp.AppContext;
import com.bankingapp.db.DatabaseViewer;
import com.bankingapp.model.Account;
import com.bankingapp.model.Transaction;
import com.bankingapp.model.User;

import java.util.List;
import java.util.Scanner;

/**
 * ConsoleUI — text-based interactive menu for the Banking Application.
 *
 * Roles:
 *   CUSTOMER — can view own accounts, deposit, withdraw, transfer, view history
 *   ADMIN    — everything + manage users and view full DB report
 */
public class ConsoleUI {

    private final AppContext ctx;
    private final Scanner scanner;

    public ConsoleUI(AppContext ctx) {
        this.ctx = ctx;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("\n╔══════════════════════════════════╗");
        System.out.println("║   🏦  BANKING APPLICATION v2.0   ║");
        System.out.println("╚══════════════════════════════════╝");

        // Bootstrap default admin if no users exist
        if (ctx.userRepository.findAll().isEmpty()) {
            ctx.userService.register("Admin User", "admin@bank.com", "0000000000", "admin123", "ADMIN");
            System.out.println("  [System] Default admin created → admin@bank.com / admin123");
        }

        while (true) {
            if (!ctx.userService.isLoggedIn()) {
                showAuthMenu();
            } else {
                User u = ctx.userService.getLoggedInUser();
                if ("ADMIN".equals(u.getRole())) showAdminMenu(u);
                else showCustomerMenu(u);
            }
        }
    }

    // ─── Auth ─────────────────────────────────────────────────────────────

    private void showAuthMenu() {
        System.out.println("\n── Main Menu ──────────────────────");
        System.out.println("  1. Login");
        System.out.println("  2. Register");
        System.out.println("  0. Exit");
        int choice = promptInt("Choice");
        switch (choice) {
            case 1 -> doLogin();
            case 2 -> doRegister();
            case 0 -> { System.out.println("Goodbye!"); System.exit(0); }
            default -> System.out.println("  Invalid option.");
        }
    }

    private void doLogin() {
        String email    = prompt("Email");
        String password = prompt("Password");
        try {
            User u = ctx.userService.login(email, password);
            System.out.println("  ✅ Welcome, " + u.getFullName() + "! [" + u.getRole() + "]");
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private void doRegister() {
        String name     = prompt("Full Name");
        String email    = prompt("Email");
        String phone    = prompt("Phone");
        String password = prompt("Password");
        try {
            User u = ctx.userService.register(name, email, phone, password, "CUSTOMER");
            System.out.println("  ✅ Registered! Your ID: " + u.getUserId());
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    // ─── Customer Menu ────────────────────────────────────────────────────

    private void showCustomerMenu(User user) {
        System.out.println("\n── Customer Menu [" + user.getFullName() + "] ──────────");
        System.out.println("  1. My Accounts");
        System.out.println("  2. Open New Account");
        System.out.println("  3. Deposit");
        System.out.println("  4. Withdraw");
        System.out.println("  5. Transfer");
        System.out.println("  6. Transaction History");
        System.out.println("  7. Change Password");
        System.out.println("  8. Logout");
        int choice = promptInt("Choice");
        switch (choice) {
            case 1 -> listMyAccounts(user);
            case 2 -> openAccount(user);
            case 3 -> deposit();
            case 4 -> withdraw();
            case 5 -> transfer();
            case 6 -> txHistory();
            case 7 -> changePassword(user);
            case 8 -> { ctx.userService.logout(); System.out.println("  Logged out."); }
            default -> System.out.println("  Invalid option.");
        }
    }

    private void listMyAccounts(User user) {
        List<Account> accs = ctx.accountService.getAccountsByUser(user.getUserId());
        if (accs.isEmpty()) { System.out.println("  No accounts found."); return; }
        System.out.printf("  %-18s %-10s %14s %-8s%n", "ACCOUNT NUMBER", "TYPE", "BALANCE (₹)", "STATUS");
        System.out.println("  " + "─".repeat(55));
        for (Account a : accs) {
            System.out.printf("  %-18s %-10s %14.2f %-8s%n",
                    a.getAccountNumber(), a.getType(), a.getBalance(), a.getStatus());
        }
    }

    private void openAccount(User user) {
        System.out.println("  Account type: 1-SAVINGS  2-CHECKING");
        int t = promptInt("Type");
        String type = t == 2 ? "CHECKING" : "SAVINGS";
        double initial = promptDouble("Initial Deposit (₹)");
        try {
            Account acc = ctx.accountService.openAccount(user.getUserId(), type, initial);
            System.out.println("  ✅ Account opened: " + acc.getAccountNumber());
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private void deposit() {
        String acc = prompt("Account Number");
        double amt = promptDouble("Amount (₹)");
        String desc = prompt("Description (or Enter to skip)");
        try {
            ctx.accountService.deposit(acc, amt, desc.isBlank() ? null : desc);
            System.out.println("  ✅ Deposited ₹" + String.format("%.2f", amt) +
                    " → Balance: ₹" + String.format("%.2f", ctx.accountService.getBalance(acc)));
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private void withdraw() {
        String acc = prompt("Account Number");
        double amt = promptDouble("Amount (₹)");
        String desc = prompt("Description (or Enter to skip)");
        try {
            ctx.accountService.withdraw(acc, amt, desc.isBlank() ? null : desc);
            System.out.println("  ✅ Withdrawn ₹" + String.format("%.2f", amt) +
                    " → Balance: ₹" + String.format("%.2f", ctx.accountService.getBalance(acc)));
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private void transfer() {
        String from = prompt("From Account Number");
        String to   = prompt("To Account Number");
        double amt  = promptDouble("Amount (₹)");
        String desc = prompt("Description (or Enter to skip)");
        try {
            ctx.accountService.transfer(from, to, amt, desc.isBlank() ? null : desc);
            System.out.println("  ✅ Transferred ₹" + String.format("%.2f", amt) + " from " + from + " to " + to);
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private void txHistory() {
        String acc = prompt("Account Number");
        try {
            List<Transaction> txns = ctx.accountService.getTransactionHistory(acc);
            if (txns.isEmpty()) { System.out.println("  No transactions found."); return; }
            System.out.printf("  %-16s %-10s %14s  %s%n", "TX ID", "TYPE", "AMOUNT (₹)", "TIMESTAMP");
            System.out.println("  " + "─".repeat(60));
            for (Transaction t : txns) {
                System.out.printf("  %-16s %-10s %14.2f  %s%n",
                        t.getTransactionId(), t.getType(), t.getAmount(), t.getTimestamp());
            }
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private void changePassword(User user) {
        String old  = prompt("Current Password");
        String neu  = prompt("New Password");
        try {
            ctx.userService.changePassword(user.getUserId(), old, neu);
            System.out.println("  ✅ Password updated.");
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    // ─── Admin Menu ───────────────────────────────────────────────────────

    private void showAdminMenu(User user) {
        System.out.println("\n── Admin Menu [" + user.getFullName() + "] ────────────────");
        System.out.println("  1. View All Users");
        System.out.println("  2. View All Accounts");
        System.out.println("  3. View All Transactions");
        System.out.println("  4. Open Account for User");
        System.out.println("  5. Freeze Account");
        System.out.println("  6. Unfreeze Account");
        System.out.println("  7. Close Account");
        System.out.println("  8. Suspend User");
        System.out.println("  9. Activate User");
        System.out.println(" 10. 📊 Full DB Report");
        System.out.println(" 11. Logout");
        int choice = promptInt("Choice");
        switch (choice) {
            case 1  -> listAllUsers();
            case 2  -> listAllAccounts();
            case 3  -> listAllTransactions();
            case 4  -> adminOpenAccount();
            case 5  -> adminFreezeAccount();
            case 6  -> adminUnfreezeAccount();
            case 7  -> adminCloseAccount();
            case 8  -> adminSuspendUser();
            case 9  -> adminActivateUser();
            case 10 -> DatabaseViewer.printReport(ctx.userRepository, ctx.accountRepository, ctx.transactionRepository);
            case 11 -> { ctx.userService.logout(); System.out.println("  Logged out."); }
            default -> System.out.println("  Invalid option.");
        }
    }

    private void listAllUsers() {
        List<User> users = ctx.userService.getAllUsers();
        System.out.printf("  %-14s %-22s %-28s %-9s %-9s%n", "USER ID", "NAME", "EMAIL", "ROLE", "STATUS");
        System.out.println("  " + "─".repeat(85));
        for (User u : users) {
            System.out.printf("  %-14s %-22s %-28s %-9s %-9s%n",
                    u.getUserId(), u.getFullName(), u.getEmail(), u.getRole(), u.getStatus());
        }
    }

    private void listAllAccounts() {
        List<Account> accs = ctx.accountService.getAllAccounts();
        System.out.printf("  %-18s %-14s %-10s %14s %-8s%n", "ACCOUNT NUMBER", "USER ID", "TYPE", "BALANCE (₹)", "STATUS");
        System.out.println("  " + "─".repeat(70));
        for (Account a : accs) {
            System.out.printf("  %-18s %-14s %-10s %14.2f %-8s%n",
                    a.getAccountNumber(), a.getUserId(), a.getType(), a.getBalance(), a.getStatus());
        }
    }

    private void listAllTransactions() {
        List<Transaction> txns = ctx.accountService.getAllTransactions();
        System.out.printf("  %-16s %-16s %-10s %14s%n", "TX ID", "FROM ACCOUNT", "TYPE", "AMOUNT (₹)");
        System.out.println("  " + "─".repeat(60));
        for (Transaction t : txns) {
            System.out.printf("  %-16s %-16s %-10s %14.2f%n",
                    t.getTransactionId(), t.getAccountNumber(), t.getType(), t.getAmount());
        }
    }

    private void adminOpenAccount() {
        String userId = prompt("User ID");
        System.out.println("  1-SAVINGS  2-CHECKING");
        int t = promptInt("Type");
        String type = t == 2 ? "CHECKING" : "SAVINGS";
        double initial = promptDouble("Initial Deposit (₹)");
        try {
            Account acc = ctx.accountService.openAccount(userId, type, initial);
            System.out.println("  ✅ Account created: " + acc.getAccountNumber());
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private void adminFreezeAccount()   { accountAction("Freeze", "freeze"); }
    private void adminUnfreezeAccount() { accountAction("Unfreeze", "unfreeze"); }
    private void adminCloseAccount()    { accountAction("Close", "close"); }

    private void accountAction(String label, String action) {
        String acc = prompt("Account Number to " + label);
        try {
            switch (action) {
                case "freeze"   -> ctx.accountService.freezeAccount(acc);
                case "unfreeze" -> ctx.accountService.unfreezeAccount(acc);
                case "close"    -> ctx.accountService.closeAccount(acc);
            }
            System.out.println("  ✅ Account " + label.toLowerCase() + "d: " + acc);
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    private void adminSuspendUser() {
        String id = prompt("User ID to Suspend");
        try { ctx.userService.suspendUser(id); System.out.println("  ✅ User suspended."); }
        catch (Exception e) { System.out.println("  ❌ " + e.getMessage()); }
    }

    private void adminActivateUser() {
        String id = prompt("User ID to Activate");
        try { ctx.userService.activateUser(id); System.out.println("  ✅ User activated."); }
        catch (Exception e) { System.out.println("  ❌ " + e.getMessage()); }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────

    private String prompt(String label) {
        System.out.print("  " + label + ": ");
        return scanner.nextLine().trim();
    }

    private int promptInt(String label) {
        System.out.print("  " + label + ": ");
        try { int v = Integer.parseInt(scanner.nextLine().trim()); return v; }
        catch (NumberFormatException e) { return -1; }
    }

    private double promptDouble(String label) {
        System.out.print("  " + label + ": ");
        try { return Double.parseDouble(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return 0; }
    }
}