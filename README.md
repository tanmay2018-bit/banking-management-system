# Banking Management System

A learning-oriented desktop banking simulation built with **Java 17, Swing, JDBC and MySQL**.

## Features

- Customer registration and login
- Unique bank account number generation
- Password hashing using PBKDF2-HMAC-SHA256 with a random salt
- View account balance
- Deposit and withdraw funds
- Transfer funds between accounts
- View the latest 100 transactions
- JDBC prepared statements and SQL transactions for balance changes

> **Important:** This is an educational project, not production banking software. Do not use real money, real customer information, or deploy it as a real financial service. A production system would need security review, audit controls, stronger identity verification, operational monitoring, and many additional safeguards.

## Requirements

- JDK 17+
- MySQL 8+
- Maven 3.8+
- Git (for GitHub upload)

## 1. Create the database

1. Start your MySQL server.
2. Open MySQL Workbench or the MySQL command line.
3. Run the script in `database/schema.sql`.

The script creates a database named `banking_db` and the required tables.

## 2. Configure database credentials

The application reads these environment variables:

- `BANK_DB_URL` (optional; default: `jdbc:mysql://localhost:3306/banking_db?useSSL=false&serverTimezone=UTC`)
- `BANK_DB_USER` (optional; default: `root`)
- `BANK_DB_PASSWORD` (recommended: set this to your MySQL password)

**Windows PowerShell example:**

```powershell
$env:BANK_DB_USER="root"
$env:BANK_DB_PASSWORD="your_mysql_password"
```

Set these in the terminal where you will run the application. Do not commit passwords or `.env` files to GitHub.

## 3. Run the application

Open a terminal in the project folder and run:

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.tanmay.bank.Main"
```

The Maven exec plugin is already configured in `pom.xml`. Alternatively, run `com.tanmay.bank.Main` from your IDE after Maven has resolved dependencies.

## 4. Basic test plan

1. Register a customer with a valid name, email, and password of at least 8 characters.
2. Note the generated account number.
3. Log in with the registered email and password.
4. Deposit a small test amount.
5. Withdraw an amount that is less than or equal to the available balance.
6. Register a second test customer and transfer funds to that account.
7. Check the transaction history for both accounts.
8. Try a withdrawal greater than the balance; it should be rejected.

## Project structure

```text
src/main/java/com/tanmay/bank/
├── Main.java
├── dao/       # SQL access
├── model/     # Customer, Account and TransactionRecord
├── service/   # Banking rules and transaction handling
├── ui/        # Swing screens
└── util/      # Database and password utilities

database/schema.sql
pom.xml
README.md
```

## GitHub upload

Create an empty repository on GitHub, for example `banking-management-system`. Then run these commands from this folder:

```bash
git init
git add .
git commit -m "Initial banking management system"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/banking-management-system.git
git push -u origin main
```

Replace `YOUR-USERNAME` with your GitHub username.

## Learning outcomes

This project demonstrates Java OOP, Swing event handling, JDBC, MySQL schema design, prepared statements, password hashing, exception handling, and database transactions.
