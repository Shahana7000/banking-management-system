package com.shahana.banking.Model;

import java.util.Objects;
import com.shahana.banking.Enum.TransactionStatus;
import com.shahana.banking.Enum.TransactionType;

public class Transaction {
    private long transactionId;
    private double amount;
    private TransactionType transactionType;

    private TransactionStatus status;

    private Account sourceAccount;

    private Account destinationAccount;

    public Transaction(
            long transactionId,
            double amount,
            TransactionType transactionType,
            Account sourceAccount) {

        this.transactionId = transactionId;
        this.amount = amount;
        this.transactionType = transactionType;
        this.sourceAccount = sourceAccount;
        this.status = TransactionStatus.PENDING;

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

}