package com.shahana.banking.Repository;

import com.shahana.banking.Enum.TransactionType;
import com.shahana.banking.Model.Account;
import com.shahana.banking.Model.Customer;
import com.shahana.banking.Model.Transaction;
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

public class TransactionRepository {
    public static final String DEFAULT_PATH = "data/transactions.dat";

    private final List<Transaction> transactions;
    private final String storageFilePath;

    public TransactionRepository() {
        this(DEFAULT_PATH);
    }

    public TransactionRepository(String storageFilePath) {
        if (storageFilePath == null || storageFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Storage file path cannot be null or blank.");
        }
        this.transactions = new ArrayList<>();
        this.storageFilePath = storageFilePath;
        loadFromFile();
    }

    public void addTransaction(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction cannot be null.");
        if (existsById(transaction.getTransactionId())) {
            throw new IllegalArgumentException(
                    "Transaction already exists with ID: " + transaction.getTransactionId());
        }
        transactions.add(copyTransaction(transaction));
        saveToFile();
    }

    public Optional<Transaction> findByTransactionId(long transactionId) {
        for (Transaction transaction : transactions) {
            if (transaction.getTransactionId() == transactionId) {
                return Optional.of(copyTransaction(transaction));
            }
        }
        return Optional.empty();
    }

    public List<Transaction> findByAccountNumber(long accountNumber) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction transaction : transactions) {
            boolean matchesSource = transaction.getSourceAccount() != null
                    && transaction.getSourceAccount().getAccountNumber() == accountNumber;
            boolean matchesDestination = transaction.getDestinationAccount() != null
                    && transaction.getDestinationAccount().getAccountNumber() == accountNumber;
            if (matchesSource || matchesDestination) {
                result.add(copyTransaction(transaction));
            }
        }
        return result;
    }

    public List<Transaction> findByTransactionType(TransactionType transactionType) {
        Objects.requireNonNull(transactionType, "TransactionType cannot be null.");
        List<Transaction> result = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if (transaction.getTransactionType() == transactionType) {
                result.add(copyTransaction(transaction));
            }
        }
        return result;
    }

    public List<Transaction> findAll() {
        List<Transaction> result = new ArrayList<>(transactions.size());
        for (Transaction transaction : transactions) {
            result.add(copyTransaction(transaction));
        }
        return result;
    }

    public boolean updateTransaction(Transaction updatedTransaction) {
        Objects.requireNonNull(updatedTransaction, "Updated transaction cannot be null.");
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getTransactionId() == updatedTransaction.getTransactionId()) {
                transactions.set(i, copyTransaction(updatedTransaction));
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public boolean existsById(long transactionId) {
        for (Transaction transaction : transactions) {
            if (transaction.getTransactionId() == transactionId) {
                return true;
            }
        }
        return false;
    }

    public long getNextTransactionId() {
        long maxId = 0L;
        for (Transaction transaction : transactions) {
            if (transaction.getTransactionId() > maxId) {
                maxId = transaction.getTransactionId();
            }
        }
        return maxId + 1L;
    }

    public int count() {
        return transactions.size();
    }

    private Transaction copyTransaction(Transaction transaction) {
        Account copiedSource = copyAccount(transaction.getSourceAccount());
        Account copiedDestination = copyAccount(transaction.getDestinationAccount());
        Transaction copy = new Transaction(
                transaction.getTransactionId(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                copiedSource,
                copiedDestination,
                transaction.getPaymentMode(),
                transaction.getDescription()
        );
        // Preserve recorded status and timestamp instead of resetting to defaults.
        copy.setStatus(transaction.getStatus());
        copy.setTimestamp(transaction.getTimestamp());
        return copy;
    }

    private Account copyAccount(Account account) {
        if (account == null) {
            return null;
        }
        Customer copiedCustomer = copyCustomer(account.getCustomer());
        Account copy = new Account(
                account.getAccountNumber(),
                account.getAccountBalance(),
                copiedCustomer,
                account.getAccountType()
        );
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
                    if (item instanceof Transaction) {
                        transactions.add((Transaction) item);
                    }
                }
            }
        } catch (EOFException ignored) {
            // Treat an empty/incomplete initial file as empty storage.
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load transactions from file: " + storageFilePath, e);
        }
    }

    private void saveToFile() {
        File file = new File(storageFilePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IllegalStateException("Failed to create storage directory: " + parentDir.getPath());
        }
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(file))) {
            outputStream.writeObject(new ArrayList<>(transactions));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save transactions to file: " + storageFilePath, e);
        }
    }
}
