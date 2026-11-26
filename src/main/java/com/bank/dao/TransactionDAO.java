package com.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.bank.model.Transaction;
import com.bank.util.DBConnection;

public class TransactionDAO {

    public boolean saveTransaction(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions "
                + "(from_account_id, to_account_id, transaction_type, "
                + "amount, status, reference_number) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (transaction.getFromAccountId() == null) {
                ps.setNull(1, java.sql.Types.BIGINT);
            } else {
                ps.setLong(1, transaction.getFromAccountId());
            }

            if (transaction.getToAccountId() == null) {
                ps.setNull(2, java.sql.Types.BIGINT);
            } else {
                ps.setLong(2, transaction.getToAccountId());
            }

            ps.setString(3, transaction.getTransactionType());
            ps.setBigDecimal(4, transaction.getAmount());
            ps.setString(5, transaction.getStatus());
            ps.setString(6, transaction.getReferenceNumber());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(long transactionId, String status) throws SQLException {
        String sql = "UPDATE transactions SET status = ? WHERE transaction_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setLong(2, transactionId);

            return ps.executeUpdate() > 0;
        }
    }

    public List<Transaction> getTransactionsByAccount(long accountId) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions "
                + "WHERE from_account_id = ? OR to_account_id = ? "
                + "ORDER BY transaction_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountId);
            ps.setLong(2, accountId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction();
                    transaction.setTransactionId(rs.getLong("transaction_id"));

                    long fromId = rs.getLong("from_account_id");
                    transaction.setFromAccountId(rs.wasNull() ? null : fromId);

                    long toId = rs.getLong("to_account_id");
                    transaction.setToAccountId(rs.wasNull() ? null : toId);

                    transaction.setTransactionType(rs.getString("transaction_type"));
                    transaction.setAmount(rs.getBigDecimal("amount"));
                    transaction.setStatus(rs.getString("status"));
                    transaction.setReferenceNumber(rs.getString("reference_number"));
                    transaction.setTransactionDate(
                            rs.getTimestamp("transaction_date").toLocalDateTime());

                    transactions.add(transaction);
                }
            }
        }
        return transactions;
    }
}