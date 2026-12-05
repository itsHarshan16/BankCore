package com.bank.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import com.bank.dao.AccountDAO;
import com.bank.dao.CustomerDAO;
import com.bank.exception.AccountNotFoundException;
import com.bank.model.Account;
import com.bank.util.AccountNumberGenerator;

public class AccountService {

    private final AccountDAO accountDAO;
    private final CustomerDAO customerDAO;

    public AccountService() {
        this.accountDAO = new AccountDAO();
        this.customerDAO = new CustomerDAO();
    }

    public Account openAccount(long customerId, String accountType, BigDecimal initialDeposit)
            throws SQLException {

        if (customerDAO.getCustomerById(customerId) == null) {
            throw new IllegalArgumentException("Customer ID " + customerId + " does not exist.");
        }
        if (initialDeposit == null || initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }

        String normalizedType = accountType.trim().toUpperCase();
        if (!normalizedType.equals("SAVINGS") && !normalizedType.equals("CHECKING")) {
            throw new IllegalArgumentException("Account type must be SAVINGS or CHECKING.");
        }

        Account account = new Account();
        account.setCustomerId(customerId);
        account.setAccountType(normalizedType);
        account.setBalance(initialDeposit);
        account.setStatus("ACTIVE");

        // Retry up to 5 times in case of random account number collision
        for (int attempt = 0; attempt < 5; attempt++) {
            String generatedNumber = AccountNumberGenerator.generateAccountNumber();
            account.setAccountNumber(generatedNumber);
            try {
                if (accountDAO.createAccount(account)) {
                    return accountDAO.getAccountByNumber(generatedNumber);
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                if (attempt == 4) {
                    throw new SQLException("Failed to generate a unique account number.", e);
                }
            }
        }
        return null;
    }

    public Account getAccountDetails(String accountNumber)
            throws SQLException, AccountNotFoundException {

        Account account = accountDAO.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }
        return account;
    }
}