package com.shahana.banking.Service;

import com.shahana.banking.Enum.AccountStatus;
import com.shahana.banking.Enum.PaymentMode;
import com.shahana.banking.Enum.TransactionStatus;
import com.shahana.banking.Enum.TransactionType;
import com.shahana.banking.Exceptions.AccountNotFoundException;
import com.shahana.banking.Exceptions.InsufficientBalanceException;
import com.shahana.banking.Exceptions.InvalidAmountException;
import com.shahana.banking.Model.Account;
import com.shahana.banking.Model.Transaction;
import com.shahana.banking.Repository.TransactionRepository;
import com.shahana.banking.Util.DateUtil;
import com.shahana.banking.Util.ValidationUtil;
import java.util.List;
import java.util.Objects;

/**
 * Coordinates deposits, withdrawals, transfers, and transaction history logging.
 */
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    public TransactionService(TransactionRepository transactionRepository, AccountService accountService) {
        this.transactionRepository = Objects.requireNonNull(
                transactionRepository, "TransactionRepository cannot be null.");
        this.accountService = Objects.requireNonNull(
                accountService, "AccountService cannot be null.");
    }

    public Transaction deposit(long accountNumber, double amount, PaymentMode paymentMode, String description)
            throws AccountNotFoundException, InvalidAmountException {
        validateTransactionInputs(amount, paymentMode);
        Account account = accountService.getAccountByNumber(accountNumber);

        try {
            Account updated = accountService.deposit(accountNumber, amount);
            return recordTransaction(
                    TransactionType.DEPOSIT, amount, updated, null,
                    paymentMode, normalizeDescription(description, "Cash/Account deposit"),
                    TransactionStatus.COMPLETED);
        } catch (IllegalStateException e) {
            recordTransaction(
                    TransactionType.DEPOSIT, amount, account, null,
                    paymentMode, "Failed: " + e.getMessage(),
                    TransactionStatus.FAILED);
            throw e;
        }
    }

    public Transaction withdraw(long accountNumber, double amount, PaymentMode paymentMode, String description)
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        validateTransactionInputs(amount, paymentMode);
        Account account = accountService.getAccountByNumber(accountNumber);

        try {
            Account updated = accountService.withdraw(accountNumber, amount);
            return recordTransaction(
                    TransactionType.WITHDRAWAL, amount, updated, null,
                    paymentMode, normalizeDescription(description, "Account withdrawal"),
                    TransactionStatus.COMPLETED);
        } catch (InsufficientBalanceException | IllegalStateException e) {
            recordTransaction(
                    TransactionType.WITHDRAWAL, amount, account, null,
                    paymentMode, "Failed: " + e.getMessage(),
                    TransactionStatus.FAILED);
            throw e;
        }
    }

    public Transaction transfer(long sourceAccountNumber, long destinationAccountNumber,
                                double amount, PaymentMode paymentMode, String description)
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        validateTransactionInputs(amount, paymentMode);
        if (sourceAccountNumber == destinationAccountNumber) {
            throw new IllegalArgumentException("Source and destination accounts cannot be the same.");
        }

        // Validate both accounts and statuses before moving money.
        Account source = accountService.getAccountByNumber(sourceAccountNumber);
        Account destination = accountService.getAccountByNumber(destinationAccountNumber);
        if (source.getStatus() != AccountStatus.ACTIVE) {
            recordTransaction(
                    TransactionType.TRANSFER, amount, source, destination,
                    paymentMode, "Failed: Source account is not active",
                    TransactionStatus.FAILED);
            throw new IllegalStateException(
                    "Source account is not active (current status: " + source.getStatus() + ").");
        }
        if (destination.getStatus() != AccountStatus.ACTIVE) {
            recordTransaction(
                    TransactionType.TRANSFER, amount, source, destination,
                    paymentMode, "Failed: Destination account is not active",
                    TransactionStatus.FAILED);
            throw new IllegalStateException(
                    "Destination account is not active (current status: " + destination.getStatus() + ").");
        }

        Account updatedSource;
        try {
            updatedSource = accountService.withdraw(sourceAccountNumber, amount);
        } catch (InsufficientBalanceException e) {
            recordTransaction(
                    TransactionType.TRANSFER, amount, source, destination,
                    paymentMode, "Failed: " + e.getMessage(),
                    TransactionStatus.FAILED);
            throw e;
        }

        Account updatedDestination;
        try {
            updatedDestination = accountService.deposit(destinationAccountNumber, amount);
        } catch (RuntimeException | AccountNotFoundException | InvalidAmountException e) {
            // Roll back the withdrawal if the deposit into destination unexpectedly fails.
            accountService.deposit(sourceAccountNumber, amount);
            recordTransaction(
                    TransactionType.TRANSFER, amount, source, destination,
                    paymentMode, "Failed: " + e.getMessage(),
                    TransactionStatus.FAILED);
            throw e;
        }

        return recordTransaction(
                TransactionType.TRANSFER, amount, updatedSource, updatedDestination,
                paymentMode, normalizeDescription(description, "Fund transfer"),
                TransactionStatus.COMPLETED);
    }

    public Transaction getTransactionById(long transactionId) {
        if (transactionId <= 0) {
            throw new IllegalArgumentException("Transaction ID must be greater than zero.");
        }
        return transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Transaction not found with ID: " + transactionId));
    }

    public List<Transaction> getTransactionsByAccount(long accountNumber) throws AccountNotFoundException {
        accountService.getAccountByNumber(accountNumber);
        return transactionRepository.findByAccountNumber(accountNumber);
    }

    public List<Transaction> getTransactionsByType(TransactionType transactionType) {
        Objects.requireNonNull(transactionType, "TransactionType cannot be null.");
        return transactionRepository.findByTransactionType(transactionType);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public String formatTransactionReceipt(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction cannot be null.");
        String source = transaction.getSourceAccount() != null
                ? String.valueOf(transaction.getSourceAccount().getAccountNumber())
                : "N/A";
        String destination = transaction.getDestinationAccount() != null
                ? String.valueOf(transaction.getDestinationAccount().getAccountNumber())
                : "N/A";
        return String.format(
                "ID: %d | %s | Amount: %.2f | Status: %s | Mode: %s | From: %s | To: %s | Date: %s | Note: %s",
                transaction.getTransactionId(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getStatus(),
                transaction.getPaymentMode(),
                source,
                destination,
                DateUtil.formatDateTime(transaction.getTimestamp()),
                transaction.getDescription());
    }

    private void validateTransactionInputs(double amount, PaymentMode paymentMode) throws InvalidAmountException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || !ValidationUtil.isPositiveAmount(amount)) {
            throw new InvalidAmountException("Transaction amount must be greater than zero.");
        }
        Objects.requireNonNull(paymentMode, "Payment mode cannot be null.");
    }

    private String normalizeDescription(String description, String fallback) {
        return ValidationUtil.isNotBlank(description) ? description.trim() : fallback;
    }

    private Transaction recordTransaction(TransactionType type, double amount,
                                          Account source, Account destination,
                                          PaymentMode paymentMode, String description,
                                          TransactionStatus status) {
        long transactionId = transactionRepository.getNextTransactionId();
        Transaction transaction = new Transaction(
                transactionId, amount, type, source, destination, paymentMode, description);
        transaction.setStatus(status);
        transactionRepository.addTransaction(transaction);
        return transaction;
    }
}
