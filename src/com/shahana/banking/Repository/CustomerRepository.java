package com.shahana.banking.Repository;

import com.shahana.banking.Model.Customer;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CustomerRepository {
    public static final String DEFAULT_STORAGE_PATH = "data/customers.dat";

    private final List<Customer> customers;
    private final String storageFilePath;

    public CustomerRepository() {
        this(DEFAULT_STORAGE_PATH);
    }

    public CustomerRepository(String storageFilePath) {
        if (storageFilePath == null || storageFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Storage file path cannot be null or blank.");
        }
        this.customers = new ArrayList<>();
        this.storageFilePath = storageFilePath;
        loadFromFile();
    }

    public void addCustomer(Customer customer) {
        Objects.requireNonNull(customer, "Customer cannot be null.");
        if (existsById(customer.getCustomerId())) {
            throw new IllegalArgumentException("Customer already exists with ID: " + customer.getCustomerId());
        }
        customers.add(copyCustomer(customer));
        saveToFile();
    }

    public Optional<Customer> findById(int customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId() == customerId) {
                return Optional.of(copyCustomer(customer));
            }
        }
        return Optional.empty();
    }

    public Optional<Customer> findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }
        for (Customer customer : customers) {
            if (customer.getCustomerEmail() != null && customer.getCustomerEmail().equalsIgnoreCase(email.trim())) {
                return Optional.of(copyCustomer(customer));
            }
        }
        return Optional.empty();
    }

    public Optional<Customer> findByPan(String pan) {
        if (pan == null || pan.trim().isEmpty()) {
            return Optional.empty();
        }
        for (Customer customer : customers) {
            if (customer.getCustomerPan() != null && customer.getCustomerPan().equalsIgnoreCase(pan.trim())) {
                return Optional.of(copyCustomer(customer));
            }
        }
        return Optional.empty();
    }

    public boolean existsById(int customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId() == customerId) {
                return true;
            }
        }
        return false;
    }

    public List<Customer> findAll() {
        List<Customer> result = new ArrayList<>(customers.size());
        for (Customer customer : customers) {
            result.add(copyCustomer(customer));
        }
        return result;
    }

    public boolean updateCustomer(Customer updatedCustomer) {
        Objects.requireNonNull(updatedCustomer, "Updated customer cannot be null.");
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getCustomerId() == updatedCustomer.getCustomerId()) {
                customers.set(i, copyCustomer(updatedCustomer));
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public boolean deleteCustomer(int customerId) {
        boolean removed = customers.removeIf(customer -> customer.getCustomerId() == customerId);
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    public int getNextCustomerId() {
        int maxId = 0;
        for (Customer customer : customers) {
            if (customer.getCustomerId() > maxId) {
                maxId = customer.getCustomerId();
            }
        }
        return maxId + 1;
    }

    public int count() {
        return customers.size();
    }

    private Customer copyCustomer(Customer customer) {
        return new Customer(
                customer.getCustomerId(),
                customer.getCustomerName(),
                customer.getCustomerAddress(),
                customer.getCustomerPhone(),
                customer.getCustomerEmail(),
                customer.getCustomerPan()
        );
    }

    private void loadFromFile() {
        File file = new File(storageFilePath);
        if (!file.exists() || file.length() == 0) {
            return;
        }
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(file))) {
            Object data = inputStream.readObject();
            if (data instanceof List<?>) {
                for (Object item : (List<?>) data) {
                    if (item instanceof Customer) {
                        customers.add((Customer) item);
                    }
                }
            }
        } catch (EOFException ignored) {
            // Treat an empty/incomplete initial file as empty storage.
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load customers from file: " + storageFilePath, e);
        }
    }

    private void saveToFile() {
        File file = new File(storageFilePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IllegalStateException("Failed to create storage directory: " + parentDir.getPath());
        }
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(file))) {
            outputStream.writeObject(new ArrayList<>(customers));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save customers to file: " + storageFilePath, e);
        }
    }
}