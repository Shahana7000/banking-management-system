package com.shahana.banking.Menu;

import com.shahana.banking.Enum.AccountStatus;
import com.shahana.banking.Enum.AccountType;
import com.shahana.banking.Exceptions.AccountNotFoundException;
import com.shahana.banking.Exceptions.CustomerNotFoundException;
import com.shahana.banking.Exceptions.InsufficientBalanceException;
import com.shahana.banking.Exceptions.InvalidAmountException;
import com.shahana.banking.Model.Account;
import com.shahana.banking.Service.AccountService;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * Console menu for managing bank accounts.
 */
public class AccountMenu {
    private final Scanner scanner;
    private final AccountService accountService;

    public AccountMenu(Scanner scanner, AccountService accountService) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner cannot be null.");
        this.accountService = Objects.requireNonNull(accountService, "AccountService cannot be null.");
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        handleOpenAccount();
                        break;
                    case 2:
                        handleViewAccountByNumber();
                        break;
                    case 3:
                        handleViewCustomerAccounts();
                        break;
                    case 4:
                        handleViewAllAccounts();
                        break;
                    case 5:
                        handleDeposit();
                        break;
                    case 6:
                        handleWithdraw();
                        break;
                    case 7:
                        handleCheckBalance();
                        break;
                    case 8:
                        handleUpdateStatus();
                        break;
                    case 9:
                        handleCloseAccount();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Returning from Account Menu...");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose between 0 and 9.");
                        break;
                }
            } catch (CustomerNotFoundException
                    | AccountNotFoundException
                    | InvalidAmountException
                    | InsufficientBalanceException
                    | IllegalArgumentException
                    | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== Account Management =====");
        System.out.println("1. Open New Account");
        System.out.println("2. View Account by Number");
        System.out.println("3. View Customer's Accounts");
        System.out.println("4. View All Accounts");
        System.out.println("5. Deposit Money");
        System.out.println("6. Withdraw Money");
        System.out.println("7. Check Balance");
        System.out.println("8. Update Account Status");
        System.out.println("9. Close Account");
        System.out.println("0. Back");
    }

    private void handleOpenAccount() throws CustomerNotFoundException, InvalidAmountException {
        System.out.println("\n--- Open New Account ---");
        int customerId = readInt("Enter Customer ID: ");
        AccountType accountType = readEnumChoice("Select Account Type:", AccountType.values());
        double initialDeposit = readDouble("Enter Initial Deposit: ");

        Account created = accountService.openAccount(customerId, accountType, initialDeposit);
        System.out.println("Account opened successfully!");
        System.out.println("Account Number: " + created.getAccountNumber());
        System.out.println(created);
    }

    private void handleViewAccountByNumber() throws AccountNotFoundException {
        long accountNumber = readLong("Enter 12-digit Account Number: ");
        Account account = accountService.getAccountByNumber(accountNumber);
        System.out.println(account);
    }

    private void handleViewCustomerAccounts() throws CustomerNotFoundException {
        int customerId = readInt("Enter Customer ID: ");
        System.out.println("\n--- Customer Accounts ---");
        printAccountList(accountService.getAccountsByCustomerId(customerId));
    }

    private void handleViewAllAccounts() {
        System.out.println("\n--- All Accounts ---");
        printAccountList(accountService.getAllAccounts());
    }

    private void handleDeposit() throws AccountNotFoundException, InvalidAmountException {
        System.out.println("\n--- Deposit Money ---");
        long accountNumber = readLong("Enter Account Number: ");
        double amount = readDouble("Enter Deposit Amount: ");

        Account updated = accountService.deposit(accountNumber, amount);
        System.out.println("Deposit successful. New Balance: " + updated.getAccountBalance());
    }

    private void handleWithdraw()
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        System.out.println("\n--- Withdraw Money ---");
        long accountNumber = readLong("Enter Account Number: ");
        double amount = readDouble("Enter Withdrawal Amount: ");

        Account updated = accountService.withdraw(accountNumber, amount);
        System.out.println("Withdrawal successful. New Balance: " + updated.getAccountBalance());
    }

    private void handleCheckBalance() throws AccountNotFoundException {
        long accountNumber = readLong("Enter Account Number: ");
        double balance = accountService.getBalance(accountNumber);
        System.out.println("Current Balance: " + balance);
    }

    private void handleUpdateStatus() throws AccountNotFoundException {
        System.out.println("\n--- Update Account Status ---");
        long accountNumber = readLong("Enter Account Number: ");
        AccountStatus newStatus = readEnumChoice("Select New Status:", AccountStatus.values());

        Account updated = accountService.updateAccountStatus(accountNumber, newStatus);
        System.out.println("Status updated to " + updated.getStatus()
                + " for Account " + updated.getAccountNumber());
    }

    private void handleCloseAccount() throws AccountNotFoundException {
        System.out.println("\n--- Close Account ---");
        long accountNumber = readLong("Enter Account Number to close: ");
        Account closed = accountService.closeAccount(accountNumber);
        System.out.println("Account closed successfully: " + closed.getAccountNumber());
    }

    private void printAccountList(List<Account> accounts) {
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        for (Account account : accounts) {
            System.out.println(account);
        }
    }

    private <T extends Enum<T>> T readEnumChoice(String title, T[] options) {
        System.out.println(title);
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }
        while (true) {
            int selection = readInt("Choose option (1-" + options.length + "): ");
            if (selection >= 1 && selection <= options.length) {
                return options[selection - 1];
            }
            System.out.println("Invalid choice. Enter a number between 1 and " + options.length + ".");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt).trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    private long readLong(String prompt) {
        while (true) {
            String input = readLine(prompt).trim();
            try {
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid account number. Please enter digits only.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            String input = readLine(prompt).trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a valid number.");
            }
        }
    }
}
