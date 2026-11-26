package com.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.bank.model.Customer;
import com.bank.util.DBConnection;

public class CustomerDAO {

    public boolean addCustomer(Customer customer) throws SQLException {

        String sql = "INSERT INTO customers(name, email, phone) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, customer.getName());
            ps.setString(2, customer.getEmail());
            ps.setString(3, customer.getPhone());

            return ps.executeUpdate() > 0;
        }
    }

    public Customer getCustomerById(long customerId) throws SQLException {

        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Customer customer = new Customer();

                    customer.setCustomerId(rs.getLong("customer_id"));
                    customer.setName(rs.getString("name"));
                    customer.setEmail(rs.getString("email"));
                    customer.setPhone(rs.getString("phone"));

                    return customer;
                }
            }
        }

        return null;
    }
}
