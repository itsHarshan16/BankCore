package com.bank.service;

import java.math.BigDecimal;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;

public class TransactionValidator {

    private static final BigDecimal MAX_SINGLE_TRANSACTION = new BigDecimal("100000.00");

    public void validateAmount(BigDecimal amount) throws InvalidTransactionException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Transaction amount must be greater than zero.");
        }
        if (amount.compareTo(MAX_SINGLE_TRANSACTION) > 0) {
            throw new InvalidTransactionException(
                    "Transaction exceeds single limit of " + MAX_SINGLE_TRANSACTION);
        }
    }

    public void validateActiveAccount(Account account) throws InvalidTransactionException {
        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            throw new InvalidTransactionException(
                    "Account " + account.getAccountNumber() + " is not active (status: "
                            + account.getStatus() + ").");
        }
    }

    public void validateSufficientFunds(Account account, BigDecimal amount)
            throws InsufficientBalanceException {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient funds in account " + account.getAccountNumber()
                            + ". Available: " + account.getBalance());
        }
    }

    public void validateTransferAccounts(Account fromAccount, Account toAccount)
            throws InvalidTransactionException {
        if (fromAccount.getAccountId() == toAccount.getAccountId()) {
            throw new InvalidTransactionException("Cannot transfer money to the same account.");
        }
    }
}