package com.shahana.banking.Main;

import com.shahana.banking.Menu.AccountMenu;
import com.shahana.banking.Menu.CustomerMenu;
import com.shahana.banking.Menu.MainMenu;
import com.shahana.banking.Repository.AccountRepository;
import com.shahana.banking.Repository.CustomerRepository;
import com.shahana.banking.Service.AccountService;
import com.shahana.banking.Service.CustomerService;
import java.util.Scanner;

/**
 * Entry point for the Banking Management System console application.
 */
public class BankingApplication {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            CustomerRepository customerRepository = new CustomerRepository();
            AccountRepository accountRepository = new AccountRepository();

            CustomerService customerService = new CustomerService(customerRepository);
            AccountService accountService = new AccountService(accountRepository, customerRepository);

            CustomerMenu customerMenu = new CustomerMenu(scanner, customerService);
            AccountMenu accountMenu = new AccountMenu(scanner, accountService);
            MainMenu mainMenu = new MainMenu(scanner, customerMenu, accountMenu);

            System.out.println("Welcome to Banking Management System");
            mainMenu.start();
            System.out.println("Thank you for using Banking Management System.");
        }
    }
}
