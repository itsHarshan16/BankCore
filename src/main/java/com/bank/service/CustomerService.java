package com.bank.service;

import java.sql.SQLException;
import com.bank.dao.CustomerDAO;
import com.bank.model.Customer;

public class CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    public boolean createCustomer(String name, String email, String phone) throws SQLException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }

        Customer customer = new Customer();
        customer.setName(name.trim());
        customer.setEmail(email.trim());
        customer.setPhone(phone.trim());

        return customerDAO.addCustomer(customer);
    }

    public Customer getCustomer(long customerId) throws SQLException {
        return customerDAO.getCustomerById(customerId);
    }
}