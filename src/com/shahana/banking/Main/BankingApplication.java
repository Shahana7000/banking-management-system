package com.shahana.banking.Main;

import com.shahana.banking.Menu.CustomerMenu;
import com.shahana.banking.Repository.CustomerRepository;
import com.shahana.banking.Service.CustomerService;
import java.util.Scanner;

/**
 * Entry point for the Banking Management System console application.
 */
public class BankingApplication {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            CustomerRepository customerRepository = new CustomerRepository();
            CustomerService customerService = new CustomerService(customerRepository);
            CustomerMenu customerMenu = new CustomerMenu(scanner, customerService);

            System.out.println("Welcome to Banking Management System");
            customerMenu.start();
            System.out.println("Thank you for using Banking Management System.");
        }
    }
}
