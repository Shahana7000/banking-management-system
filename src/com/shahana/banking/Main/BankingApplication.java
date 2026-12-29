package com.shahana.banking.Main;

import com.shahana.banking.Menu.AccountMenu;
import com.shahana.banking.Menu.BeneficiaryMenu;
import com.shahana.banking.Menu.CardMenu;
import com.shahana.banking.Menu.CustomerMenu;
import com.shahana.banking.Menu.MainMenu;
import com.shahana.banking.Menu.TransactionMenu;
import com.shahana.banking.Repository.AccountRepository;
import com.shahana.banking.Repository.BeneficiaryRepository;
import com.shahana.banking.Repository.CustomerRepository;
import com.shahana.banking.Repository.TransactionRepository;
import com.shahana.banking.Service.AccountService;
import com.shahana.banking.Service.BeneficiaryService;
import com.shahana.banking.Service.CardService;
import com.shahana.banking.Service.CustomerService;
import com.shahana.banking.Service.TransactionService;
import java.util.Scanner;

/**
 * Entry point for the Banking Management System console application.
 */
public class BankingApplication {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            CustomerRepository customerRepository = new CustomerRepository();
            AccountRepository accountRepository = new AccountRepository();
            TransactionRepository transactionRepository = new TransactionRepository();
            BeneficiaryRepository beneficiaryRepository = new BeneficiaryRepository();

            CustomerService customerService = new CustomerService(customerRepository);
            AccountService accountService = new AccountService(accountRepository, customerRepository);
            TransactionService transactionService = new TransactionService(transactionRepository, accountService);
            BeneficiaryService beneficiaryService =
                    new BeneficiaryService(beneficiaryRepository, customerRepository);
            CardService cardService = new CardService(accountService);

            CustomerMenu customerMenu = new CustomerMenu(scanner, customerService);
            AccountMenu accountMenu = new AccountMenu(scanner, accountService);
            TransactionMenu transactionMenu = new TransactionMenu(scanner, transactionService);
            BeneficiaryMenu beneficiaryMenu = new BeneficiaryMenu(scanner, beneficiaryService);
            CardMenu cardMenu = new CardMenu(scanner, cardService);
            MainMenu mainMenu = new MainMenu(
                    scanner, customerMenu, accountMenu, transactionMenu, beneficiaryMenu, cardMenu);

            System.out.println("Welcome to Banking Management System");
            mainMenu.start();
            System.out.println("Thank you for using Banking Management System.");
        }
    }
}
