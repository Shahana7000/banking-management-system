package com.shahana.banking.Service;

import com.shahana.banking.Exceptions.CustomerNotFoundException;
import com.shahana.banking.Exceptions.DuplicateCustomerException;
import com.shahana.banking.Model.Customer;
import com.shahana.banking.Repository.CustomerRepository;
import com.shahana.banking.Util.ValidationUtil;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Handles customer business logic and validation.
 */
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "CustomerRepository cannot be null.");
    }

    public Customer registerCustomer(String name, String address, String phone, String email, String pan)
            throws DuplicateCustomerException {
        int nextId = customerRepository.getNextCustomerId();
        Customer customer = validateAndBuildCustomer(nextId, name, address, phone, email, pan);
        ensureUniqueEmailAndPan(customer.getCustomerEmail(), customer.getCustomerPan(), null);
        customerRepository.addCustomer(customer);
        return customer;
    }

    public Customer getCustomerById(int customerId) throws CustomerNotFoundException {
        validateCustomerId(customerId);
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer updateCustomer(int customerId, String name, String address, String phone, String email, String pan)
            throws CustomerNotFoundException, DuplicateCustomerException {
        getCustomerById(customerId);
        Customer updatedCustomer = validateAndBuildCustomer(customerId, name, address, phone, email, pan);
        ensureUniqueEmailAndPan(updatedCustomer.getCustomerEmail(), updatedCustomer.getCustomerPan(), customerId);
        if (!customerRepository.updateCustomer(updatedCustomer)) {
            throw new CustomerNotFoundException("Customer not found with ID: " + customerId);
        }
        return updatedCustomer;
    }

    public void deleteCustomer(int customerId) throws CustomerNotFoundException {
        validateCustomerId(customerId);
        if (!customerRepository.deleteCustomer(customerId)) {
            throw new CustomerNotFoundException("Customer not found with ID: " + customerId);
        }
    }

    private void validateCustomerId(int customerId) {
        if (!ValidationUtil.isPositiveId(customerId)) {
            throw new IllegalArgumentException("Customer ID must be greater than zero.");
        }
    }

    private Customer validateAndBuildCustomer(int customerId, String name, String address,
                                              String phone, String email, String pan) {
        String validName = ValidationUtil.requireValidName(name);
        String validAddress = ValidationUtil.requireNotBlank(address, "Address");
        String validPhone = ValidationUtil.requireValidPhone(phone);
        String validEmail = ValidationUtil.requireValidEmail(email);
        String validPan = ValidationUtil.requireValidPan(pan);
        return new Customer(customerId, validName, validAddress, validPhone, validEmail, validPan);
    }

    private void ensureUniqueEmailAndPan(String email, String pan, Integer excludeCustomerId)
            throws DuplicateCustomerException {
        Optional<Customer> existingByEmail = customerRepository.findByEmail(email);
        if (existingByEmail.isPresent()
                && (excludeCustomerId == null || existingByEmail.get().getCustomerId() != excludeCustomerId)) {
            throw new DuplicateCustomerException("A customer already exists with email: " + email);
        }

        Optional<Customer> existingByPan = customerRepository.findByPan(pan);
        if (existingByPan.isPresent()
                && (excludeCustomerId == null || existingByPan.get().getCustomerId() != excludeCustomerId)) {
            throw new DuplicateCustomerException("A customer already exists with PAN: " + pan);
        }
    }
}
