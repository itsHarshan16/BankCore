package com.bank.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.bank.exception.AccountNotFoundException;
import com.bank.model.Account;
import com.bank.util.DBConnection;

public class AdminService {

    public boolean updateAccountStatus(String accountNumber, String newStatus)
            throws SQLException, AccountNotFoundException {

        String normalizedStatus = newStatus.trim().toUpperCase();
        if (!normalizedStatus.equals("ACTIVE")
                && !normalizedStatus.equals("FROZEN")
                && !normalizedStatus.equals("CLOSED")) {
            throw new IllegalArgumentException("Invalid status. Use ACTIVE, FROZEN, or CLOSED.");
        }

        String sql = "UPDATE accounts SET status = ? WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, normalizedStatus);
            ps.setString(2, accountNumber);

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new AccountNotFoundException("Account not found: " + accountNumber);
            }
            return true;
        }
    }

    public List<Account> getAllAccounts() throws SQLException {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts ORDER BY account_id ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Account account = new Account();
                account.setAccountId(rs.getLong("account_id"));
                account.setCustomerId(rs.getLong("customer_id"));
                account.setAccountNumber(rs.getString("account_number"));
                account.setAccountType(rs.getString("account_type"));
                account.setBalance(rs.getBigDecimal("balance"));
                account.setStatus(rs.getString("status"));
                accounts.add(account);
            }
        }
        return accounts;
    }
}