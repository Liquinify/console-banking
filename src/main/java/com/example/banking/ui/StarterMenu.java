package com.example.banking.ui;

import java.math.BigDecimal;

import com.example.banking.auth.Auth;
import com.example.banking.model.Accounts.Account;
import com.example.banking.model.Accounts.CheckingAccount;
import com.example.banking.model.Accounts.SavingsAccount;
import com.example.banking.repository.TransactionRepository;
import com.example.banking.repository.UserRepository;
import com.example.banking.service.InterestService;
import com.example.banking.service.StorageService;
import com.example.banking.service.TransactionsService;
import com.example.banking.session.UserSession;

public class StarterMenu {
    private final Auth auth;
    private final UserMenu userMenu;
    private final UserRepository userRepository;
    private final StorageService storageService;
    private boolean isAppRunning = true;

    ConsoleInput consoleInput = new ConsoleInput();

    public StarterMenu(
            Auth auth,
            UserSession userSession,
            TransactionsService transactions,
            UserRepository userRepository,
            TransactionRepository transactionRepository,
            StorageService storageService) {
        this.auth = auth;
        this.userRepository = userRepository;
        this.storageService = storageService;
        this.userMenu = new UserMenu(userSession, transactions, userRepository, transactionRepository);
    }

    private void registerUser() {
        System.out.println("Enter new username:");
        String username = ConsoleInput.appScanner.nextLine();
        System.out.println("Enter new password:");
        String password = ConsoleInput.appScanner.nextLine();

        Account account = createAccount();
        if (account != null && auth.registerUser(username, password, account)) {
            userMenu.displayUserMenu();
        }
    }

    private void loginUser() {
        System.out.println("Enter username:");
        String username = ConsoleInput.appScanner.nextLine();
        System.out.println("Enter password:");
        String password = ConsoleInput.appScanner.nextLine();
        if (auth.loginUser(username, password)) {
            userMenu.displayUserMenu();
        }
    }

    private Account createAccount() {
        System.out.println("Choose account type:");
        System.out.println("1. Savings account");
        System.out.println("2. Checking account");

        return switch (consoleInput.readIntOption()) {
            case 1 -> new SavingsAccount(new BigDecimal("1000.00"), new BigDecimal("0.02"));
            case 2 -> new CheckingAccount(new BigDecimal("1000.00"), new BigDecimal("500.00"));
            default -> {
                System.out.println("Invalid account type.");
                yield null;
            }
        };
    }

    public void mainMenu() {
        System.out.println("Banking app");
        System.out.println("-------------------");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Exit");

        switch (consoleInput.readIntOption()) {
            case 1 -> registerUser();
            case 2 -> loginUser();
            case 3 -> isAppRunning = false;
            default -> System.out.println("Invalid option, pick 1-3");
        }
    }

    public void run() {
        try (InterestService interestService = new InterestService(userRepository, storageService)) {
            interestService.start();
            while (isAppRunning) {
                mainMenu();
            }
        } catch (Exception e) {
            System.err.println("Interest Service error:" + e.getMessage());
        }
    }
}
