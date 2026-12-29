package com.shahana.banking.Model;

import com.shahana.banking.Enum.PaymentMode;
import com.shahana.banking.Enum.TransactionStatus;
import com.shahana.banking.Enum.TransactionType;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a banking transaction (deposit, withdrawal, or transfer).
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private long transactionId;
    private double amount;
    private TransactionType transactionType;
    private TransactionStatus status;
    private Account sourceAccount;
    private Account destinationAccount;
    private PaymentMode paymentMode;
    private LocalDateTime timestamp;
    private String description;

    public Transaction() {
        this.status = TransactionStatus.PENDING;
        this.timestamp = LocalDateTime.now();
    }

    public Transaction(long transactionId, double amount, TransactionType transactionType, Account sourceAccount) {
        this(transactionId, amount, transactionType, sourceAccount, null, null, null);
    }

    public Transaction(long transactionId, double amount, TransactionType transactionType,
                       Account sourceAccount, Account destinationAccount) {
        this(transactionId, amount, transactionType, sourceAccount, destinationAccount, null, null);
    }

    public Transaction(long transactionId, double amount, TransactionType transactionType,
                       Account sourceAccount, Account destinationAccount,
                       PaymentMode paymentMode, String description) {
        validateAmount(amount);
        this.transactionId = transactionId;
        this.amount = amount;
        this.transactionType = transactionType;
        this.status = TransactionStatus.PENDING;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.paymentMode = paymentMode;
        this.timestamp = LocalDateTime.now();
        this.description = description;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(long transactionId) {
        this.transactionId = transactionId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        validateAmount(amount);
        this.amount = amount;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public Account getSourceAccount() {
        return sourceAccount;
    }

    public void setSourceAccount(Account sourceAccount) {
        this.sourceAccount = sourceAccount;
    }

    public Account getDestinationAccount() {
        return destinationAccount;
    }

    public void setDestinationAccount(Account destinationAccount) {
        this.destinationAccount = destinationAccount;
    }

    public PaymentMode getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(PaymentMode paymentMode) {
        this.paymentMode = paymentMode;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    private void validateAmount(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero.");
        }
    }

    @Override
    public String toString() {
        Long sourceNumber = sourceAccount != null ? sourceAccount.getAccountNumber() : null;
        Long destinationNumber = destinationAccount != null ? destinationAccount.getAccountNumber() : null;
        return "Transaction{"
                + "transactionId=" + transactionId
                + ", transactionType=" + transactionType
                + ", amount=" + amount
                + ", status=" + status
                + ", paymentMode=" + paymentMode
                + ", sourceAccount=" + sourceNumber
                + ", destinationAccount=" + destinationNumber
                + ", timestamp=" + timestamp
                + ", description='" + description + '\''
                + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Transaction)) {
            return false;
        }
        Transaction other = (Transaction) obj;
        return transactionId == other.transactionId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }
}
