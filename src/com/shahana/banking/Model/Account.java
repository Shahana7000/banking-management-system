package com.shahana.banking.Model;

import com.shahana.banking.Enum.AccountStatus;
import com.shahana.banking.Enum.AccountType;
import java.util.Objects;
import java.io.Serializable;

/**
 * Represents a bank account belonging to a customer.
 */
public class Account implements Serializable{
    private long accountNumber;
    private double accountBalance;
    private Customer customer;
    private AccountStatus status;
    private AccountType accountType;
    private static final long serialVersionUID = 1L;

    public Account() {
        this.status = AccountStatus.ACTIVE;
    }

    public Account(long accountNumber, double accountBalance, Customer customer, AccountType accountType) {
        if (accountBalance < 0) {
            throw new IllegalArgumentException("Initial account balance cannot be negative.");
        }
        this.accountNumber = accountNumber;
        this.accountBalance = accountBalance;
        this.customer = customer;
        this.accountType = accountType;
        this.status = AccountStatus.ACTIVE;
    }

    public long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public double getAccountBalance() {
        return accountBalance;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public void deposit(double amount) {
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Cannot deposit to a non-active account.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        accountBalance += amount;
    }

    public void withdraw(double amount) {
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Cannot withdraw from a non-active account.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (amount > accountBalance) {
            throw new IllegalArgumentException("Insufficient balance.");
        }
        accountBalance -= amount;
    }

    @Override
    public String toString() {
        return "Account{"
                + "accountNumber=" + accountNumber
                + ", accountBalance=" + accountBalance
                + ", customer=" + customer
                + ", status=" + status
                + ", accountType=" + accountType
                + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Account)) {
            return false;
        }
        Account other = (Account) obj;
        return accountNumber == other.accountNumber;
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }
}