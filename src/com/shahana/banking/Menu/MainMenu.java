package com.shahana.banking.Menu;

import java.util.Objects;
import java.util.Scanner;

/**
 * Top-level console menu routing between banking modules.
 */
public class MainMenu {
    private final Scanner scanner;
    private final CustomerMenu customerMenu;
    private final AccountMenu accountMenu;
    private final TransactionMenu transactionMenu;
    private final BeneficiaryMenu beneficiaryMenu;
    private final CardMenu cardMenu;

    public MainMenu(Scanner scanner,
                    CustomerMenu customerMenu,
                    AccountMenu accountMenu,
                    TransactionMenu transactionMenu,
                    BeneficiaryMenu beneficiaryMenu,
                    CardMenu cardMenu) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner cannot be null.");
        this.customerMenu = Objects.requireNonNull(customerMenu, "CustomerMenu cannot be null.");
        this.accountMenu = Objects.requireNonNull(accountMenu, "AccountMenu cannot be null.");
        this.transactionMenu = Objects.requireNonNull(transactionMenu, "TransactionMenu cannot be null.");
        this.beneficiaryMenu = Objects.requireNonNull(beneficiaryMenu, "BeneficiaryMenu cannot be null.");
        this.cardMenu = Objects.requireNonNull(cardMenu, "CardMenu cannot be null.");
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    customerMenu.start();
                    break;
                case 2:
                    accountMenu.start();
                    break;
                case 3:
                    transactionMenu.start();
                    break;
                case 4:
                    beneficiaryMenu.start();
                    break;
                case 5:
                    cardMenu.start();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose between 0 and 5.");
                    break;
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== Banking Management System =====");
        System.out.println("1. Customer Management");
        System.out.println("2. Account Management");
        System.out.println("3. Transaction Management");
        System.out.println("4. Beneficiary Management");
        System.out.println("5. Debit Card Management");
        System.out.println("0. Exit");
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }
}
