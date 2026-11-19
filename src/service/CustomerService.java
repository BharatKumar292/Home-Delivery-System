
package service;

import dao.CustomerDAO;
import model.Customer;

import java.sql.SQLException;
import java.util.List;

public class CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    // Register a new customer
    public int registerCustomer(Customer customer)
            throws SQLException {

        validateCustomer(customer);
        normalise(customer);

        // Check whether phone number already exists
        Customer existing =
                customerDAO.getCustomerByPhone(customer.getPhone());

        if (existing != null) {
            throw new IllegalArgumentException(
                "This phone number is already registered."
            );
        }

        return customerDAO.addCustomer(customer);
    }

    // Find customer using phone number
    public Customer findCustomerByPhone(String phone)
            throws SQLException {

        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Phone number cannot be empty."
            );
        }

        return customerDAO.getCustomerByPhone(phone.trim());
    }

    // Get customer using ID
    public Customer getCustomerById(int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                "Invalid customer ID."
            );
        }

        return customerDAO.getCustomerById(customerId);
    }

    // Get all customers
    public List<Customer> getAllCustomers()
            throws SQLException {

        return customerDAO.getAllCustomers();
    }

    // Update customer details
    public boolean updateCustomer(Customer customer)
            throws SQLException {

        validateCustomer(customer);
        normalise(customer);

        if (customer.getCustomerId() <= 0) {
            throw new IllegalArgumentException(
                "Invalid customer ID."
            );
        }

        Customer existing =
                customerDAO.getCustomerByPhone(customer.getPhone());

        if (existing != null &&
            existing.getCustomerId() != customer.getCustomerId()) {

            throw new IllegalArgumentException(
                "This phone number belongs to another customer."
            );
        }

        return customerDAO.updateCustomer(customer);
    }

    // Trim text and turn a blank email into null (email is UNIQUE in the database)
    private void normalise(Customer customer) {
        customer.setName(customer.getName().trim());
        customer.setPhone(customer.getPhone().trim());
        customer.setAddress(customer.getAddress().trim());

        String email = customer.getEmail();
        customer.setEmail(email == null || email.trim().isEmpty() ? null : email.trim());
    }

    // Validate customer information
    private void validateCustomer(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                "Customer cannot be null."
            );
        }

        if (customer.getName() == null ||
            customer.getName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Customer name is required."
            );
        }

        if (customer.getPhone() == null ||
            customer.getPhone().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Phone number is required."
            );
        }

        if (!customer.getPhone().trim().matches("[0-9+\\- ]{7,15}")) {
            throw new IllegalArgumentException(
                "Phone number must have 7-15 digits."
            );
        }

        if (customer.getEmail() != null && !customer.getEmail().trim().isEmpty()
                && !customer.getEmail().trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException(
                "Email address is not valid."
            );
        }

        if (customer.getAddress() == null ||
            customer.getAddress().trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Delivery address is required."
            );
        }
    }
}
