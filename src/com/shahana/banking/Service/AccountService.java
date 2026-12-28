package com.shahana.banking.Service;

import com.shahana.banking.Enum.AccountStatus;
import com.shahana.banking.Enum.AccountType;
import com.shahana.banking.Exceptions.AccountNotFoundException;
import com.shahana.banking.Exceptions.CustomerNotFoundException;
import com.shahana.banking.Exceptions.InsufficientBalanceException;
import com.shahana.banking.Exceptions.InvalidAmountException;
import com.shahana.banking.Model.Account;
import com.shahana.banking.Model.Customer;
import com.shahana.banking.Repository.AccountRepository;
import com.shahana.banking.Repository.CustomerRepository;
import com.shahana.banking.Util.AccountNumberGenerator;
import com.shahana.banking.Util.ValidationUtil;
import java.util.List;
import java.util.Objects;

/**
 * Handles account business logic, validation, and persistence coordination.
 */
public class AccountService {
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = Objects.requireNonNull(accountRepository, "AccountRepository cannot be null.");
        this.customerRepository = Objects.requireNonNull(customerRepository, "CustomerRepository cannot be null.");
    }

    public Account openAccount(int customerId, AccountType accountType, double initialDeposit)
            throws CustomerNotFoundException, InvalidAmountException {
        Customer customer = requireCustomer(customerId);
        Objects.requireNonNull(accountType, "Account type cannot be null.");
        if (Double.isNaN(initialDeposit) || Double.isInfinite(initialDeposit) || initialDeposit < 0) {
            throw new InvalidAmountException("Initial deposit cannot be negative.");
        }

        long accountNumber = generateUniqueAccountNumber();
        Account account = new Account(accountNumber, initialDeposit, customer, accountType);
        accountRepository.addAccount(account);
        return account;
    }

    public Account getAccountByNumber(long accountNumber) throws AccountNotFoundException {
        if (!AccountNumberGenerator.isValidAccountNumber(accountNumber)) {
            throw new IllegalArgumentException("Invalid account number. Expected a 12-digit positive number.");
        }
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found with number: " + accountNumber));
    }

    public List<Account> getAccountsByCustomerId(int customerId) throws CustomerNotFoundException {
        requireCustomer(customerId);
        return accountRepository.findByCustomerId(customerId);
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public double getBalance(long accountNumber) throws AccountNotFoundException {
        return getAccountByNumber(accountNumber).getAccountBalance();
    }

    public Account deposit(long accountNumber, double amount)
            throws AccountNotFoundException, InvalidAmountException {
        validatePositiveAmount(amount, "Deposit amount");
        Account account = requireActiveAccount(accountNumber);
        account.deposit(amount);
        saveUpdatedAccount(account);
        return account;
    }

    public Account withdraw(long accountNumber, double amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        validatePositiveAmount(amount, "Withdrawal amount");
        Account account = requireActiveAccount(accountNumber);
        if (amount > account.getAccountBalance()) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Available balance: " + account.getAccountBalance());
        }
        account.withdraw(amount);
        saveUpdatedAccount(account);
        return account;
    }

    public Account updateAccountStatus(long accountNumber, AccountStatus newStatus)
            throws AccountNotFoundException {
        Objects.requireNonNull(newStatus, "Account status cannot be null.");
        Account account = getAccountByNumber(accountNumber);
        account.setStatus(newStatus);
        saveUpdatedAccount(account);
        return account;
    }

    public Account closeAccount(long accountNumber) throws AccountNotFoundException {
        Account account = getAccountByNumber(accountNumber);
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new IllegalStateException("Account is already closed.");
        }
        if (account.getAccountBalance() > 0) {
            throw new IllegalStateException(
                    "Cannot close account with non-zero balance. Please withdraw funds first.");
        }
        account.setStatus(AccountStatus.CLOSED);
        saveUpdatedAccount(account);
        return account;
    }

    private Customer requireCustomer(int customerId) throws CustomerNotFoundException {
        if (!ValidationUtil.isPositiveId(customerId)) {
            throw new IllegalArgumentException("Customer ID must be greater than zero.");
        }
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));
    }

    private Account requireActiveAccount(long accountNumber) throws AccountNotFoundException {
        Account account = getAccountByNumber(accountNumber);
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Account is not active (current status: " + account.getStatus() + ").");
        }
        return account;
    }

    private void validatePositiveAmount(double amount, String label) throws InvalidAmountException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || !ValidationUtil.isPositiveAmount(amount)) {
            throw new InvalidAmountException(label + " must be greater than zero.");
        }
    }

    private long generateUniqueAccountNumber() {
        long accountNumber = AccountNumberGenerator.generateAccountNumber();
        while (accountRepository.existsByAccountNumber(accountNumber)) {
            accountNumber = AccountNumberGenerator.generateAccountNumber();
        }
        return accountNumber;
    }

    private void saveUpdatedAccount(Account account) throws AccountNotFoundException {
        if (!accountRepository.updateAccount(account)) {
            throw new AccountNotFoundException(
                    "Account not found with number: " + account.getAccountNumber());
        }
    }
}
