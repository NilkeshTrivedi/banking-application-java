# 🏦 Banking Application

A console-based Java banking application built from scratch — Phase 1 of a full-stack banking platform.

---

## 📌 Project Phases

| Phase | Description | Status |
|-------|-------------|--------|
| **Phase 1** | Console-based Java app (this repo) | ✅ Complete |
| **Phase 2** | Spring Boot REST API backend | 🔜 Planned |
| **Phase 3** | React.js frontend dashboard | 🔜 Planned |
| **Phase 4** | MySQL database integration | 🔜 Planned |
| **Phase 5** | Security, JWT auth, deployment | 🔜 Planned |

---

## 🚀 Features (Phase 1 — Console)

### Customer
- Register & Login (SHA-256 password hashing)
- Open Savings / Checking accounts
- Deposit, Withdraw, Transfer funds
- View transaction history
- Change password

### Admin
- View & manage all users
- View all accounts & transactions
- Freeze / Unfreeze / Close accounts
- Suspend / Activate users
- Full database report

---

## 🗂️ Project Structure

```
src/com/bankingapp/
├── model/          → User, Account, Transaction
├── repository/     → File-based persistence (data/*.dat)
├── service/        → UserService, AccountService
├── ui/             → ConsoleUI (interactive terminal menu)
├── db/             → DatabaseViewer (human-readable DB report)
├── util/           → DateUtil, HashUtil, IdGeneratorUtil
├── AppContext.java  → Dependency wiring
└── MainApp.java     → Entry point
```

---

## 🗄️ Database (Phase 1)

Phase 1 uses **Java file serialization** — no external database required.

| File | Contents |
|------|----------|
| `data/users.dat` | Serialized List of User objects |
| `data/accounts.dat` | Serialized List of Account objects |
| `data/transactions.dat` | Serialized List of Transaction objects |

> These files are auto-created on first run and are excluded from version control.

---

## ▶️ How to Run

**Requirements:** Java 17+, IntelliJ IDEA (or any Java IDE)

```bash
# Clone the repo
git clone https://github.com/YOUR_USERNAME/BankingApplication.git

# Open in IntelliJ → Run MainApp.java
# OR compile manually:
javac -d out $(find src -name "*.java")
java -cp out com.bankingapp.MainApp
```

**Default Admin Login:**
```
Email:    admin@bank.com
Password: admin123
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 22 |
| Persistence | Java Serialization (File I/O) |
| Password Security | SHA-256 Hashing |
| IDE | IntelliJ IDEA |

---

## 📅 Built By
**nptri** — Phase 1 complete. Full stack version coming soon.