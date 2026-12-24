package com.shahana.banking.Menu;

import com.shahana.banking.Exceptions.CustomerNotFoundException;
import com.shahana.banking.Exceptions.DuplicateCustomerException;
import com.shahana.banking.Model.Customer;
import com.shahana.banking.Service.CustomerService;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * Console menu for managing customers.
 */
public class CustomerMenu {
    private final Scanner scanner;
    private final CustomerService customerService;

    public CustomerMenu(Scanner scanner, CustomerService customerService) {
        this.scanner = Objects.requireNonNull(scanner, "Scanner cannot be null.");
        this.customerService = Objects.requireNonNull(customerService, "CustomerService cannot be null.");
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        handleRegisterCustomer();
                        break;
                    case 2:
                        handleViewAllCustomers();
                        break;
                    case 3:
                        handleFindCustomerById();
                        break;
                    case 4:
                        handleUpdateCustomer();
                        break;
                    case 5:
                        handleDeleteCustomer();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Exiting Customer Menu...");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose between 0 and 5.");
                        break;
                }
            } catch (DuplicateCustomerException
                    | CustomerNotFoundException
                    | IllegalArgumentException
                    | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== Customer Management =====");
        System.out.println("1. Register Customer");
        System.out.println("2. View All Customers");
        System.out.println("3. Find Customer by ID");
        System.out.println("4. Update Customer");
        System.out.println("5. Delete Customer");
        System.out.println("0. Exit");
    }

    private void handleRegisterCustomer() throws DuplicateCustomerException {
        System.out.println("\n--- Register New Customer ---");
        CustomerForm form = readCustomerForm();
        Customer created = customerService.registerCustomer(
                form.name, form.address, form.phone, form.email, form.pan);
        System.out.println("Customer registered successfully: " + created);
    }

    private void handleViewAllCustomers() {
        System.out.println("\n--- All Customers ---");
        List<Customer> customers = customerService.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        for (Customer customer : customers) {
            System.out.println(customer);
        }
    }

    private void handleFindCustomerById() throws CustomerNotFoundException {
        int customerId = readInt("Enter Customer ID: ");
        Customer customer = customerService.getCustomerById(customerId);
        System.out.println(customer);
    }

    private void handleUpdateCustomer() throws CustomerNotFoundException, DuplicateCustomerException {
        System.out.println("\n--- Update Customer ---");
        int customerId = readInt("Enter Customer ID to update: ");
        Customer existing = customerService.getCustomerById(customerId);
        System.out.println("Current details: " + existing);

        CustomerForm form = readCustomerForm();
        Customer updated = customerService.updateCustomer(
                customerId, form.name, form.address, form.phone, form.email, form.pan);
        System.out.println("Customer updated successfully: " + updated);
    }

    private void handleDeleteCustomer() throws CustomerNotFoundException {
        int customerId = readInt("Enter Customer ID to delete: ");
        customerService.deleteCustomer(customerId);
        System.out.println("Customer deleted successfully (ID: " + customerId + ").");
    }

    private CustomerForm readCustomerForm() {
        String name = readLine("Enter Name: ");
        String address = readLine("Enter Address: ");
        String phone = readLine("Enter Phone (10 digits): ");
        String email = readLine("Enter Email: ");
        String pan = readLine("Enter PAN (e.g., ABCDE1234F): ");
        return new CustomerForm(name, address, phone, email, pan);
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
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }

    private static final class CustomerForm {
        private final String name;
        private final String address;
        private final String phone;
        private final String email;
        private final String pan;

        private CustomerForm(String name, String address, String phone, String email, String pan) {
            this.name = name;
            this.address = address;
            this.phone = phone;
            this.email = email;
            this.pan = pan;
        }
    }
}
