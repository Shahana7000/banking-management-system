package com.shahana.banking.Repository;

import com.shahana.banking.Model.Account;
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

public class AccountRepository {
    public static final String DEFAULT_STORAGE_PATH = "data/accounts.dat";

    private final List<Account> accounts;
    private final String storageFilePath;

    public AccountRepository() {
        this(DEFAULT_STORAGE_PATH);
    }

    public AccountRepository(String storageFilePath) {
        if (storageFilePath == null || storageFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Storage file path cannot be null or blank.");
        }
        this.accounts = new ArrayList<>();
        this.storageFilePath = storageFilePath;
        loadFromFile();
    }

    public void addAccount(Account account) {
        Objects.requireNonNull(account, "Account cannot be null.");
        if (existsByAccountNumber(account.getAccountNumber())) {
            throw new IllegalArgumentException(
                    "Account already exists with account number: " + account.getAccountNumber());
        }
        accounts.add(copyAccount(account));
        saveToFile();
    }

    public Optional<Account> findByAccountNumber(long accountNumber) {
        for (Account account : accounts) {
            if (account.getAccountNumber() == accountNumber) {
                return Optional.of(copyAccount(account));
            }
        }
        return Optional.empty();
    }

    public List<Account> findByCustomerId(int customerId) {
        List<Account> result = new ArrayList<>();
        for (Account account : accounts) {
            if (account.getCustomer() != null && account.getCustomer().getCustomerId() == customerId) {
                result.add(copyAccount(account));
            }
        }
        return result;
    }

    public boolean existsByAccountNumber(long accountNumber) {
        for (Account account : accounts) {
            if (account.getAccountNumber() == accountNumber) {
                return true;
            }
        }
        return false;
    }

    public List<Account> findAll() {
        List<Account> result = new ArrayList<>(accounts.size());
        for (Account account : accounts) {
            result.add(copyAccount(account));
        }
        return result;
    }

    public boolean updateAccount(Account updatedAccount) {
        Objects.requireNonNull(updatedAccount, "Updated account cannot be null.");
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getAccountNumber() == updatedAccount.getAccountNumber()) {
                accounts.set(i, copyAccount(updatedAccount));
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public boolean deleteAccount(long accountNumber) {
        boolean removed = accounts.removeIf(account -> account.getAccountNumber() == accountNumber);
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    public int count() {
        return accounts.size();
    }

    private Account copyAccount(Account account) {
        Customer copiedCustomer = copyCustomer(account.getCustomer());
        Account copy = new Account(
                account.getAccountNumber(),
                account.getAccountBalance(),
                copiedCustomer,
                account.getAccountType()
        );
        // Preserve exact status (Account constructor defaults to ACTIVE).
        copy.setStatus(account.getStatus());
        return copy;
    }

    private Customer copyCustomer(Customer customer) {
        if (customer == null) {
            return null;
        }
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
                    if (item instanceof Account) {
                        accounts.add((Account) item);
                    }
                }
            }
        } catch (EOFException ignored) {
            // Treat an empty/incomplete initial file as empty storage.
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load accounts from file: " + storageFilePath, e);
        }
    }

    private void saveToFile() {
        File file = new File(storageFilePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IllegalStateException("Failed to create storage directory: " + parentDir.getPath());
        }
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(file))) {
            outputStream.writeObject(new ArrayList<>(accounts));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save accounts to file: " + storageFilePath, e);
        }
    }
}
