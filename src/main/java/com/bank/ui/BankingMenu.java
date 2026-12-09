package com.bank.ui;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.service.AccountService;
import com.bank.service.AdminService;
import com.bank.service.AuthenticationService;
import com.bank.service.CustomerService;
import com.bank.service.TransactionService;

public class BankingMenu {

    private final Scanner scanner;
    private final AuthenticationService authService;
    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final AdminService adminService;

    public BankingMenu() {
        this.scanner = new Scanner(System.in);
        this.authService = new AuthenticationService();
        this.customerService = new CustomerService();
        this.accountService = new AccountService();
        this.transactionService = new TransactionService();
        this.adminService = new AdminService();
    }

    public void start() {
        while (true) {
            System.out.println("\n=== BANKCORE SYSTEM ===");
            System.out.println("1. Login");
            System.out.println("2. Register User");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleLogin();
                    case "2" -> handleRegister();
                    case "3" -> {
                        System.out.println("Exiting BankCore. Goodbye.");
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void handleLogin() throws Exception {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = authService.login(username, password);
        if (user == null) {
            System.out.println("Invalid username or password.");
            return;
        }

        System.out.println("Welcome, " + user.getUsername() + " [" + user.getRole() + "]");
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            showAdminMenu();
        } else {
            showCustomerMenu();
        }
    }

    private void handleRegister() throws Exception {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password (min 6 chars): ");
        String password = scanner.nextLine();
        System.out.print("Role (CUSTOMER / ADMIN): ");
        String role = scanner.nextLine().trim().toUpperCase();

        Long customerId = null;
        if ("CUSTOMER".equals(role)) {
            System.out.print("Customer ID (leave blank if none): ");
            String cidInput = scanner.nextLine().trim();
            if (!cidInput.isEmpty()) {
                customerId = Long.parseLong(cidInput);
            }
        }

        if (authService.register(username, password, role, customerId)) {
            System.out.println("Registration successful.");
        }
    }

    private void showCustomerMenu() {
        while (true) {
            System.out.println("\n--- CUSTOMER MENU ---");
            System.out.println("1. Check Account Details & Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Money");
            System.out.println("5. View Transaction History");
            System.out.println("6. Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Account Number: ");
                        Account acc = accountService.getAccountDetails(scanner.nextLine().trim());
                        System.out.printf("Account: %s | Type: %s | Status: %s | Balance: %s%n",
                                acc.getAccountNumber(), acc.getAccountType(),
                                acc.getStatus(), acc.getBalance());
                    }
                    case "2" -> {
                        System.out.print("Account Number: ");
                        String accNum = scanner.nextLine().trim();
                        System.out.print("Amount to deposit: ");
                        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
                        String ref = transactionService.deposit(accNum, amount);
                        System.out.println("Deposit successful. Reference: " + ref);
                    }
                    case "3" -> {
                        System.out.print("Account Number: ");
                        String accNum = scanner.nextLine().trim();
                        System.out.print("Amount to withdraw: ");
                        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
                        String ref = transactionService.withdraw(accNum, amount);
                        System.out.println("Withdrawal successful. Reference: " + ref);
                    }
                    case "4" -> {
                        System.out.print("From Account Number: ");
                        String fromAcc = scanner.nextLine().trim();
                        System.out.print("To Account Number: ");
                        String toAcc = scanner.nextLine().trim();
                        System.out.print("Amount to transfer: ");
                        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
                        String ref = transactionService.transfer(fromAcc, toAcc, amount);
                        System.out.println("Transfer successful. Reference: " + ref);
                    }
                    case "5" -> {
                        System.out.print("Account Number: ");
                        List<Transaction> history =
                                transactionService.getTransactionHistory(scanner.nextLine().trim());
                        if (history.isEmpty()) {
                            System.out.println("No transactions found.");
                        } else {
                            for (Transaction tx : history) {
                                System.out.printf("[%s] %s | Amount: %s | Status: %s | Ref: %s%n",
                                        tx.getTransactionDate(), tx.getTransactionType(),
                                        tx.getAmount(), tx.getStatus(), tx.getReferenceNumber());
                            }
                        }
                    }
                    case "6" -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void showAdminMenu() {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Add Customer");
            System.out.println("2. Open Bank Account");
            System.out.println("3. Freeze / Unfreeze / Close Account");
            System.out.println("4. View All Accounts");
            System.out.println("5. Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Full Name: ");
                        String name = scanner.nextLine();
                        System.out.print("Email: ");
                        String email = scanner.nextLine();
                        System.out.print("Phone: ");
                        String phone = scanner.nextLine();
                        if (customerService.createCustomer(name, email, phone)) {
                            System.out.println("Customer created successfully.");
                        }
                    }
                    case "2" -> {
                        System.out.print("Customer ID: ");
                        long cid = Long.parseLong(scanner.nextLine().trim());
                        System.out.print("Account Type (SAVINGS / CHECKING): ");
                        String type = scanner.nextLine();
                        System.out.print("Initial Deposit: ");
                        BigDecimal deposit = new BigDecimal(scanner.nextLine().trim());
                        Account created = accountService.openAccount(cid, type, deposit);
                        System.out.println("Account opened. Number: " + created.getAccountNumber());
                    }
                    case "3" -> {
                        System.out.print("Account Number: ");
                        String accNum = scanner.nextLine().trim();
                        System.out.print("New Status (ACTIVE / FROZEN / CLOSED): ");
                        String status = scanner.nextLine();
                        if (adminService.updateAccountStatus(accNum, status)) {
                            System.out.println("Account status updated.");
                        }
                    }
                    case "4" -> {
                        List<Account> accounts = adminService.getAllAccounts();
                        for (Account acc : accounts) {
                            System.out.printf("ID: %d | CustID: %d | Acc: %s | Type: %s | Bal: %s | Status: %s%n",
                                    acc.getAccountId(), acc.getCustomerId(), acc.getAccountNumber(),
                                    acc.getAccountType(), acc.getBalance(), acc.getStatus());
                        }
                    }
                    case "5" -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Admin action failed: " + e.getMessage());
            }
        }
    }
}