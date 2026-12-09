package com.bank.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;
import com.bank.model.Transaction;

public class TransactionService {

    private final TransactionExecutor executor;
    private final TransactionDAO transactionDAO;
    private final AccountDAO accountDAO;
    private final TransactionLogger logger;

    public TransactionService() {
        this.executor = new TransactionExecutor();
        this.transactionDAO = new TransactionDAO();
        this.accountDAO = new AccountDAO();
        this.logger = new TransactionLogger();
    }

    public String deposit(String accountNumber, BigDecimal amount)
            throws SQLException, AccountNotFoundException, InvalidTransactionException {
        try {
            return executor.executeDeposit(accountNumber, amount);
        } catch (Exception e) {
            Account acc = accountDAO.getAccountByNumber(accountNumber);
            logger.logFailedAttempt(null, acc != null ? acc.getAccountId() : null, "DEPOSIT", amount);
            throw e;
        }
    }

    public String withdraw(String accountNumber, BigDecimal amount)
            throws SQLException, AccountNotFoundException,
                   InvalidTransactionException, InsufficientBalanceException {
        try {
            return executor.executeWithdrawal(accountNumber, amount);
        } catch (Exception e) {
            Account acc = accountDAO.getAccountByNumber(accountNumber);
            logger.logFailedAttempt(acc != null ? acc.getAccountId() : null, null, "WITHDRAWAL", amount);
            throw e;
        }
    }

    public String transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount)
            throws SQLException, AccountNotFoundException,
                   InvalidTransactionException, InsufficientBalanceException {
        try {
            return executor.executeTransfer(fromAccountNumber, toAccountNumber, amount);
        } catch (Exception e) {
            Account fromAcc = accountDAO.getAccountByNumber(fromAccountNumber);
            Account toAcc = accountDAO.getAccountByNumber(toAccountNumber);
            logger.logFailedAttempt(
                    fromAcc != null ? fromAcc.getAccountId() : null,
                    toAcc != null ? toAcc.getAccountId() : null,
                    "TRANSFER", amount);
            throw e;
        }
    }

    public List<Transaction> getTransactionHistory(String accountNumber)
            throws SQLException, AccountNotFoundException {

        Account account = accountDAO.getAccountByNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }
        return transactionDAO.getTransactionsByAccount(account.getAccountId());
    }
}