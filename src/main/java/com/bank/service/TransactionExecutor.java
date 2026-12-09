package com.bank.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;
import com.bank.util.DBConnection;

public class TransactionExecutor {

    private final TransactionValidator validator;
    private final TransactionLogger logger;

    public TransactionExecutor() {
        this.validator = new TransactionValidator();
        this.logger = new TransactionLogger();
    }

    public String executeDeposit(String accountNumber, BigDecimal amount)
            throws SQLException, AccountNotFoundException, InvalidTransactionException {

        validator.validateAmount(amount);
        String referenceNumber = logger.generateReferenceNumber();

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Account account = lockAccountByNumber(con, accountNumber);
                validator.validateActiveAccount(account);

                BigDecimal newBalance = account.getBalance().add(amount);
                updateAccountBalance(con, account.getAccountId(), newBalance);

                logger.logWithinConnection(
                        con, null, account.getAccountId(),
                        "DEPOSIT", amount, "SUCCESS", referenceNumber);

                con.commit();
                return referenceNumber;
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }

    public String executeWithdrawal(String accountNumber, BigDecimal amount)
            throws SQLException, AccountNotFoundException,
                   InvalidTransactionException, InsufficientBalanceException {

        validator.validateAmount(amount);
        String referenceNumber = logger.generateReferenceNumber();

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Account account = lockAccountByNumber(con, accountNumber);
                validator.validateActiveAccount(account);
                validator.validateSufficientFunds(account, amount);

                BigDecimal newBalance = account.getBalance().subtract(amount);
                updateAccountBalance(con, account.getAccountId(), newBalance);

                logger.logWithinConnection(
                        con, account.getAccountId(), null,
                        "WITHDRAWAL", amount, "SUCCESS", referenceNumber);

                con.commit();
                return referenceNumber;
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }

    public String executeTransfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount)
            throws SQLException, AccountNotFoundException,
                   InvalidTransactionException, InsufficientBalanceException {

        validator.validateAmount(amount);
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new InvalidTransactionException("Cannot transfer money to the same account.");
        }

        String referenceNumber = logger.generateReferenceNumber();

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Lock accounts in deterministic order to prevent database deadlocks
                Account firstLock;
                Account secondLock;
                if (fromAccountNumber.compareTo(toAccountNumber) < 0) {
                    firstLock = lockAccountByNumber(con, fromAccountNumber);
                    secondLock = lockAccountByNumber(con, toAccountNumber);
                } else {
                    secondLock = lockAccountByNumber(con, toAccountNumber);
                    firstLock = lockAccountByNumber(con, fromAccountNumber);
                }

                Account fromAccount = fromAccountNumber.equals(firstLock.getAccountNumber())
                        ? firstLock : secondLock;
                Account toAccount = toAccountNumber.equals(firstLock.getAccountNumber())
                        ? firstLock : secondLock;

                validator.validateTransferAccounts(fromAccount, toAccount);
                validator.validateActiveAccount(fromAccount);
                validator.validateActiveAccount(toAccount);
                validator.validateSufficientFunds(fromAccount, amount);

                updateAccountBalance(con, fromAccount.getAccountId(),
                        fromAccount.getBalance().subtract(amount));
                updateAccountBalance(con, toAccount.getAccountId(),
                        toAccount.getBalance().add(amount));

                logger.logWithinConnection(
                        con, fromAccount.getAccountId(), toAccount.getAccountId(),
                        "TRANSFER", amount, "SUCCESS", referenceNumber);

                con.commit();
                return referenceNumber;
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }

    private Account lockAccountByNumber(Connection con, String accountNumber)
            throws SQLException, AccountNotFoundException {

        String sql = "SELECT * FROM accounts WHERE account_number = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account account = new Account();
                    account.setAccountId(rs.getLong("account_id"));
                    account.setCustomerId(rs.getLong("customer_id"));
                    account.setAccountNumber(rs.getString("account_number"));
                    account.setAccountType(rs.getString("account_type"));
                    account.setBalance(rs.getBigDecimal("balance"));
                    account.setStatus(rs.getString("status"));
                    return account;
                }
            }
        }
        throw new AccountNotFoundException("Account not found: " + accountNumber);
    }

    private void updateAccountBalance(Connection con, long accountId, BigDecimal newBalance)
            throws SQLException {

        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, accountId);
            ps.executeUpdate();
        }
    }
}