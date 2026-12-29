package com.shahana.banking.Menu;

import com.shahana.banking.Exceptions.CustomerNotFoundException;
import com.shahana.banking.Model.Beneficiary;
import com.shahana.banking.Service.BeneficiaryService;
import com.shahana.banking.Util.ConsolePrinter;
import java.util.Objects;
import java.util.Scanner;

/**
 * Console menu for managing customer beneficiaries/payees.
 */
public class BeneficiaryMenu {
    private final Scanner scanner;
    private final BeneficiaryService beneficiaryService;

    public BeneficiaryMenu(Scanner scanner, BeneficiaryService beneficiaryService) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner cannot be null.");
        this.beneficiaryService = Objects.requireNonNull(
                beneficiaryService, "BeneficiaryService cannot be null.");
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        handleAddBeneficiary();
                        break;
                    case 2:
                        handleViewById();
                        break;
                    case 3:
                        handleViewByCustomer();
                        break;
                    case 4:
                        handleViewAll();
                        break;
                    case 5:
                        handleUpdateBeneficiary();
                        break;
                    case 6:
                        handleDeleteBeneficiary();
                        break;
                    case 0:
                        running = false;
                        ConsolePrinter.printInfo("Returning from Beneficiary Menu...");
                        break;
                    default:
                        ConsolePrinter.printInfo("Invalid option. Please choose between 0 and 6.");
                        break;
                }
            } catch (CustomerNotFoundException
                    | IllegalArgumentException
                    | IllegalStateException e) {
                ConsolePrinter.printError(e.getMessage());
            }
        }
    }

    private void printMenu() {
        ConsolePrinter.printHeader("Beneficiary Management");
        System.out.println("1. Add Beneficiary");
        System.out.println("2. View Beneficiary by ID");
        System.out.println("3. View Customer's Beneficiaries");
        System.out.println("4. View All Beneficiaries");
        System.out.println("5. Update Beneficiary");
        System.out.println("6. Delete Beneficiary");
        System.out.println("0. Back");
    }

    private void handleAddBeneficiary() throws CustomerNotFoundException {
        ConsolePrinter.printSection("Add New Beneficiary");
        int customerId = readInt("Enter Customer ID: ");
        BeneficiaryForm form = readBeneficiaryForm();

        Beneficiary created = beneficiaryService.addBeneficiary(
                customerId, form.name, form.accountNumber, form.bankName, form.ifscCode);
        ConsolePrinter.printSuccess("Beneficiary added! ID: " + created.getBeneficiaryId());
        System.out.println(created);
    }

    private void handleViewById() {
        int beneficiaryId = readInt("Enter Beneficiary ID: ");
        Beneficiary beneficiary = beneficiaryService.getBeneficiaryById(beneficiaryId);
        System.out.println(beneficiary);
    }

    private void handleViewByCustomer() throws CustomerNotFoundException {
        int customerId = readInt("Enter Customer ID: ");
        ConsolePrinter.printSection("Customer Beneficiaries");
        ConsolePrinter.printList(
                beneficiaryService.getBeneficiariesByCustomerId(customerId),
                "No beneficiaries found for customer ID: " + customerId);
    }

    private void handleViewAll() {
        ConsolePrinter.printSection("All Beneficiaries");
        ConsolePrinter.printList(beneficiaryService.getAllBeneficiaries(), "No beneficiaries found.");
    }

    private void handleUpdateBeneficiary() {
        ConsolePrinter.printSection("Update Beneficiary");
        int beneficiaryId = readInt("Enter Beneficiary ID to update: ");
        Beneficiary existing = beneficiaryService.getBeneficiaryById(beneficiaryId);
        System.out.println("Current details: " + existing);

        BeneficiaryForm form = readBeneficiaryForm();
        Beneficiary updated = beneficiaryService.updateBeneficiary(
                beneficiaryId, form.name, form.accountNumber, form.bankName, form.ifscCode);
        ConsolePrinter.printSuccess("Beneficiary updated!");
        System.out.println(updated);
    }

    private void handleDeleteBeneficiary() {
        int beneficiaryId = readInt("Enter Beneficiary ID to delete: ");
        beneficiaryService.deleteBeneficiary(beneficiaryId);
        ConsolePrinter.printSuccess("Beneficiary deleted (ID: " + beneficiaryId + ").");
    }

    private BeneficiaryForm readBeneficiaryForm() {
        String name = readLine("Enter Beneficiary Name: ");
        long accountNumber = readLong("Enter Beneficiary Account Number: ");
        String bankName = readLine("Enter Bank Name: ");
        String ifscCode = readLine("Enter IFSC Code (e.g., SBIN0001234): ");
        return new BeneficiaryForm(name, accountNumber, bankName, ifscCode);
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

    private static final class BeneficiaryForm {
        private final String name;
        private final long accountNumber;
        private final String bankName;
        private final String ifscCode;

        private BeneficiaryForm(String name, long accountNumber, String bankName, String ifscCode) {
            this.name = name;
            this.accountNumber = accountNumber;
            this.bankName = bankName;
            this.ifscCode = ifscCode;
        }
    }
}
