package com.bank.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;
import com.bank.dao.TransactionDAO;
import com.bank.model.Transaction;

public class TransactionLogger {

    private final TransactionDAO transactionDAO;

    public TransactionLogger() {
        this.transactionDAO = new TransactionDAO();
    }

    public String generateReferenceNumber() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // Logs inside an existing atomic JDBC connection (used by TransactionExecutor)
    public void logWithinConnection(Connection con, Long fromAccountId, Long toAccountId,
            String type, BigDecimal amount, String status, String referenceNumber)
            throws SQLException {

        String sql = "INSERT INTO transactions "
                + "(from_account_id, to_account_id, transaction_type, "
                + "amount, status, reference_number) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (fromAccountId == null) {
                ps.setNull(1, java.sql.Types.BIGINT);
            } else {
                ps.setLong(1, fromAccountId);
            }

            if (toAccountId == null) {
                ps.setNull(2, java.sql.Types.BIGINT);
            } else {
                ps.setLong(2, toAccountId);
            }

            ps.setString(3, type);
            ps.setBigDecimal(4, amount);
            ps.setString(5, status);
            ps.setString(6, referenceNumber);

            ps.executeUpdate();
        }
    }

    // Standalone logging for failed attempts outside a rolled-back transaction
    public void logFailedAttempt(Long fromAccountId, Long toAccountId, String type,
            BigDecimal amount) {
        try {
            Transaction tx = new Transaction();
            tx.setFromAccountId(fromAccountId);
            tx.setToAccountId(toAccountId);
            tx.setTransactionType(type);
            tx.setAmount(amount);
            tx.setStatus("FAILED");
            tx.setReferenceNumber(generateReferenceNumber());
            transactionDAO.saveTransaction(tx);
        } catch (SQLException e) {
            System.err.println("Warning: Could not record failed transaction log: " + e.getMessage());
        }
    }
}