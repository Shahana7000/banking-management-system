package com.shahana.banking.Menu;

import com.shahana.banking.Enum.PaymentMode;
import com.shahana.banking.Enum.TransactionType;
import com.shahana.banking.Exceptions.AccountNotFoundException;
import com.shahana.banking.Exceptions.InsufficientBalanceException;
import com.shahana.banking.Exceptions.InvalidAmountException;
import com.shahana.banking.Model.Transaction;
import com.shahana.banking.Service.TransactionService;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * Console menu for deposits, withdrawals, transfers, and transaction history.
 */
public class TransactionMenu {
    private final Scanner scanner;
    private final TransactionService transactionService;

    public TransactionMenu(Scanner scanner, TransactionService transactionService) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner cannot be null.");
        this.transactionService = Objects.requireNonNull(
                transactionService, "TransactionService cannot be null.");
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        handleDeposit();
                        break;
                    case 2:
                        handleWithdraw();
                        break;
                    case 3:
                        handleTransfer();
                        break;
                    case 4:
                        handleViewTransactionById();
                        break;
                    case 5:
                        handleAccountStatement();
                        break;
                    case 6:
                        handleFilterByType();
                        break;
                    case 7:
                        handleViewAllTransactions();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Returning from Transaction Menu...");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose between 0 and 7.");
                        break;
                }
            } catch (AccountNotFoundException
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
        System.out.println("===== Transaction Management =====");
        System.out.println("1. Deposit");
        System.out.println("2. Withdraw");
        System.out.println("3. Transfer Funds");
        System.out.println("4. View Transaction by ID");
        System.out.println("5. View Account Statement");
        System.out.println("6. Filter by Transaction Type");
        System.out.println("7. View All Transactions");
        System.out.println("0. Back");
    }

    private void handleDeposit() throws AccountNotFoundException, InvalidAmountException {
        System.out.println("\n--- Deposit Transaction ---");
        long accountNumber = readLong("Enter Account Number: ");
        double amount = readDouble("Enter Deposit Amount: ");
        PaymentMode paymentMode = readEnumChoice("Select Payment Mode:", PaymentMode.values());
        String description = readLine("Enter Description (optional): ");

        Transaction transaction = transactionService.deposit(accountNumber, amount, paymentMode, description);
        System.out.println("Deposit completed!");
        System.out.println(transactionService.formatTransactionReceipt(transaction));
    }

    private void handleWithdraw()
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        System.out.println("\n--- Withdrawal Transaction ---");
        long accountNumber = readLong("Enter Account Number: ");
        double amount = readDouble("Enter Withdrawal Amount: ");
        PaymentMode paymentMode = readEnumChoice("Select Payment Mode:", PaymentMode.values());
        String description = readLine("Enter Description (optional): ");

        Transaction transaction = transactionService.withdraw(accountNumber, amount, paymentMode, description);
        System.out.println("Withdrawal completed!");
        System.out.println(transactionService.formatTransactionReceipt(transaction));
    }

    private void handleTransfer()
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        System.out.println("\n--- Fund Transfer ---");
        long sourceAccountNumber = readLong("Enter Source Account Number: ");
        long destinationAccountNumber = readLong("Enter Destination Account Number: ");
        double amount = readDouble("Enter Transfer Amount: ");
        PaymentMode paymentMode = readEnumChoice("Select Payment Mode:", PaymentMode.values());
        String description = readLine("Enter Description (optional): ");

        Transaction transaction = transactionService.transfer(
                sourceAccountNumber, destinationAccountNumber, amount, paymentMode, description);
        System.out.println("Transfer completed!");
        System.out.println(transactionService.formatTransactionReceipt(transaction));
    }

    private void handleViewTransactionById() {
        long transactionId = readLong("Enter Transaction ID: ");
        Transaction transaction = transactionService.getTransactionById(transactionId);
        System.out.println(transactionService.formatTransactionReceipt(transaction));
    }

    private void handleAccountStatement() throws AccountNotFoundException {
        long accountNumber = readLong("Enter Account Number: ");
        System.out.println("\n--- Account Statement (" + accountNumber + ") ---");
        printTransactions(transactionService.getTransactionsByAccount(accountNumber));
    }

    private void handleFilterByType() {
        TransactionType type = readEnumChoice("Select Transaction Type:", TransactionType.values());
        System.out.println("\n--- Transactions (" + type + ") ---");
        printTransactions(transactionService.getTransactionsByType(type));
    }

    private void handleViewAllTransactions() {
        System.out.println("\n--- All Transactions ---");
        printTransactions(transactionService.getAllTransactions());
    }

    private void printTransactions(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        for (Transaction transaction : transactions) {
            System.out.println(transactionService.formatTransactionReceipt(transaction));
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
                System.out.println("Invalid number. Please enter digits only.");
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
