package com.bank.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.bank.model.Account;
import com.bank.util.DBConnection;

public class AccountDAO {
	public boolean createAccount(Account account) throws SQLException {

        String sql = "INSERT INTO accounts "
                + "(customer_id, account_number, account_type, balance, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, account.getCustomerId());
            ps.setString(2, account.getAccountNumber());
            ps.setString(3, account.getAccountType());
            ps.setBigDecimal(4, account.getBalance());
            ps.setString(5, account.getStatus());

            return ps.executeUpdate() > 0;
        }
    }

    public Account getAccountByNumber(String accountNumber)
            throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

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

        return null;
    }

    public boolean updateBalance(long accountId, BigDecimal balance)
            throws SQLException {

        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, balance);
            ps.setLong(2, accountId);

            return ps.executeUpdate() > 0;
        }
    }
}
