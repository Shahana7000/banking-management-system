package com.shahana.banking.Menu;

import com.shahana.banking.Enum.CardType;
import com.shahana.banking.Exceptions.AccountNotFoundException;
import com.shahana.banking.Exceptions.InsufficientBalanceException;
import com.shahana.banking.Exceptions.InvalidAmountException;
import com.shahana.banking.Model.Account;
import com.shahana.banking.Model.DebitCard;
import com.shahana.banking.Service.CardService;
import com.shahana.banking.Util.ConsolePrinter;
import java.util.Objects;
import java.util.Scanner;

/**
 * Console menu for issuing and managing debit/payment cards.
 */
public class CardMenu {
    private final Scanner scanner;
    private final CardService cardService;

    public CardMenu(Scanner scanner, CardService cardService) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner cannot be null.");
        this.cardService = Objects.requireNonNull(cardService, "CardService cannot be null.");
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        handleIssueCard();
                        break;
                    case 2:
                        handleViewCardByNumber();
                        break;
                    case 3:
                        handleViewCardsByAccount();
                        break;
                    case 4:
                        handleViewCardsByCustomer();
                        break;
                    case 5:
                        handleViewAllCards();
                        break;
                    case 6:
                        handleChangePin();
                        break;
                    case 7:
                        handleBlockCard();
                        break;
                    case 8:
                        handleUnblockCard();
                        break;
                    case 9:
                        handleWithdrawWithCard();
                        break;
                    case 0:
                        running = false;
                        ConsolePrinter.printInfo("Returning from Debit Card Menu...");
                        break;
                    default:
                        ConsolePrinter.printInfo("Invalid option. Please choose between 0 and 9.");
                        break;
                }
            } catch (AccountNotFoundException
                    | InvalidAmountException
                    | InsufficientBalanceException
                    | IllegalArgumentException
                    | IllegalStateException e) {
                ConsolePrinter.printError(e.getMessage());
            }
        }
    }

    private void printMenu() {
        ConsolePrinter.printHeader("Debit Card Management");
        System.out.println("1. Issue New Card");
        System.out.println("2. View Card Details");
        System.out.println("3. View Account's Cards");
        System.out.println("4. View Customer's Cards");
        System.out.println("5. View All Cards");
        System.out.println("6. Change Card PIN");
        System.out.println("7. Block Card");
        System.out.println("8. Unblock Card");
        System.out.println("9. ATM Withdrawal (Card + PIN)");
        System.out.println("0. Back");
    }

    private void handleIssueCard() throws AccountNotFoundException, InvalidAmountException {
        ConsolePrinter.printSection("Issue New Card");
        long accountNumber = readLong("Enter Linked Account Number: ");
        CardType cardType = readEnumChoice("Select Card Type:", CardType.values());
        String pin = readLine("Set 4-digit PIN: ");
        double dailyLimit = readDouble("Enter Daily Withdrawal Limit: ");

        DebitCard created = cardService.issueCard(accountNumber, cardType, pin, dailyLimit);
        ConsolePrinter.printSuccess("Card issued successfully!");
        // Print unmasked number and CVV once at issuance since toString() masks them.
        ConsolePrinter.printKeyValue("Card Number", created.getCardNumber());
        ConsolePrinter.printKeyValue("CVV", created.getCvv());
        System.out.println(created);
    }

    private void handleViewCardByNumber() {
        String cardNumber = readLine("Enter 16-digit Card Number: ");
        System.out.println(cardService.getCardByNumber(cardNumber));
    }

    private void handleViewCardsByAccount() throws AccountNotFoundException {
        long accountNumber = readLong("Enter Account Number: ");
        ConsolePrinter.printSection("Account Cards");
        ConsolePrinter.printList(
                cardService.getCardsByAccount(accountNumber),
                "No cards found for account: " + accountNumber);
    }

    private void handleViewCardsByCustomer() {
        int customerId = readInt("Enter Customer ID: ");
        ConsolePrinter.printSection("Customer Cards");
        ConsolePrinter.printList(
                cardService.getCardsByCustomer(customerId),
                "No cards found for customer ID: " + customerId);
    }

    private void handleViewAllCards() {
        ConsolePrinter.printSection("All Cards");
        ConsolePrinter.printList(cardService.getAllCards(), "No cards found.");
    }

    private void handleChangePin() {
        ConsolePrinter.printSection("Change Card PIN");
        String cardNumber = readLine("Enter 16-digit Card Number: ");
        String oldPin = readLine("Enter Current 4-digit PIN: ");
        String newPin = readLine("Enter New 4-digit PIN: ");
        cardService.changePin(cardNumber, oldPin, newPin);
        ConsolePrinter.printSuccess("PIN updated successfully.");
    }

    private void handleBlockCard() {
        String cardNumber = readLine("Enter 16-digit Card Number to block: ");
        DebitCard blocked = cardService.blockCard(cardNumber);
        ConsolePrinter.printSuccess("Card blocked: " + blocked.getMaskedCardNumber());
    }

    private void handleUnblockCard() {
        String cardNumber = readLine("Enter 16-digit Card Number to unblock: ");
        DebitCard unblocked = cardService.unblockCard(cardNumber);
        ConsolePrinter.printSuccess("Card unblocked: " + unblocked.getMaskedCardNumber());
    }

    private void handleWithdrawWithCard()
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        ConsolePrinter.printSection("ATM Withdrawal");
        String cardNumber = readLine("Enter 16-digit Card Number: ");
        String pin = readLine("Enter 4-digit PIN: ");
        double amount = readDouble("Enter Withdrawal Amount: ");

        Account updatedAccount = cardService.withdrawWithCard(cardNumber, pin, amount);
        ConsolePrinter.printSuccess("ATM withdrawal successful! Remaining Balance: "
                + updatedAccount.getAccountBalance());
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
