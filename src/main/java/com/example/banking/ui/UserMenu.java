package com.example.banking.ui;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.example.banking.exceptions.InsufficientFundsException;
import com.example.banking.exceptions.InvalidAmountException;
import com.example.banking.interfaces.InterestBearing;
import com.example.banking.model.Accounts.Account;
import com.example.banking.model.Transactions.Transaction;
import com.example.banking.model.Transactions.TransactionTypes;
import com.example.banking.model.Users.User;
import com.example.banking.repository.TransactionRepository;
import com.example.banking.repository.UserRepository;
import com.example.banking.service.StorageService;
import com.example.banking.service.TransactionsService;
import com.example.banking.session.UserSession;

public class UserMenu {
    private final UserSession userSession;
    private final TransactionsService transactions;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMenu transactionMenu;

    private final ConsoleInput consoleInput = new ConsoleInput();
    private final StorageService storageService = new StorageService();

    public UserMenu(
            UserSession userSession,
            TransactionsService transactions,
            UserRepository userRepository,
            TransactionRepository transactionRepository) {
        this.userSession = userSession;
        this.transactions = transactions;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.transactionMenu = new TransactionMenu(userSession, transactionRepository);
    }

    public void displayUserMenu() {
        if (userSession.getUserSession() == null) {
            System.err.println("No user is currently logged in.");
            return;
        }

        while (userSession.getUserSession() != null) {
            User currentUser = userSession.getUserSession();
            System.out.println("--------------------------------");
            System.out.println("Welcome, " + currentUser.username());
            System.out.println("Current account balance: " + currentUser.account().balance());
            System.out.println("--------------------------------");
            System.out.println("1. Account Info");
            System.out.println("2. Deposit");
            System.out.println("3. Withdrawal");
            System.out.println("4. Transfer Money");
            System.out.println("5. Transactions History");
            System.out.println("6. Log out");

            System.out.println("Pick an option: ");
            switch (consoleInput.readIntOption()) {
                case 1 -> showAccountDetails(currentUser.account());
                case 2 -> handleDeposit();
                case 3 -> handleWithdrawal();
                case 4 -> handleTransfer();
                case 5 -> transactionMenu.transactionHistoryMenu();
                case 6 -> userSession.logoutUserSession();
                default -> System.out.println("Invalid option, pick 1-6");
            }
        }
    }

    private void handleDeposit() {
        System.out.println("Enter the amount to deposit:");
        BigDecimal userInput = consoleInput.readBigDecimalOption();
        User currentUser = userSession.getUserSession();
        try {
            transactions.depositBalance(userInput);
            Transaction newTransaction = new Transaction(
                currentUser.username(),
                TransactionTypes.DEPOSIT,
                userInput,
                LocalDate.now(),
                currentUser.account().balance()
            );
            transactionRepository.addNewTransaction(currentUser.username(), newTransaction);
            storageService.addNewTransactionData(newTransaction);
            storageService.updateUserData(currentUser);
            System.out.println("Successfully deposited");
        } catch (InvalidAmountException | IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void handleWithdrawal() {
        System.out.println("Enter the amount to withdraw:");
        User currentUser = userSession.getUserSession();
        BigDecimal userInput = consoleInput.readBigDecimalOption();
        try {
            transactions.withdrawBalance(userInput);
            Transaction newTransaction = new Transaction(
                currentUser.username(),
                TransactionTypes.WITHDRAW,
                userInput,
                LocalDate.now(),
                currentUser.account().balance()
            );
            transactionRepository.addNewTransaction(currentUser.username(), newTransaction);
            storageService.addNewTransactionData(newTransaction);
            storageService.updateUserData(currentUser);
            System.out.println("Successfully withdrew");
        } catch (InvalidAmountException | InsufficientFundsException | IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void showAccountDetails(Account account) {
        System.out.println("Account type: " + account.getClass().getSimpleName());
        System.out.println("Balance: " + account.balance());
        if (account instanceof InterestBearing interestBearing) {
            System.out.println("Interest rate: " + interestBearing.interestRate());
            System.out.println("Estimated interest: " + interestBearing.calculateInterest());
        }
        consoleInput.waitForEnter();
    }

    private void handleTransfer() {
        List<String> usernames = userRepository.getUsernames().stream()
                .filter(username -> !username.equals(userSession.getUserSession().username()))
                .toList();
        if (usernames.isEmpty()) {
            System.out.println("There are no users to select.");
            return;
        }

        System.out.println("Select a user to make transfer to:");
        for (int i = 0; i < usernames.size(); i++) {
            System.out.println((i + 1) + ". " + usernames.get(i));
        }

        int selectedPosition = consoleInput.readIntOption();
        if (selectedPosition < 1 || selectedPosition > usernames.size()) {
            System.out.println("Invalid user selection.");
            return;
        }

        System.out.println("Enter the amount: ");
        BigDecimal userInput = consoleInput.readBigDecimalOption();
        User currentUser = userSession.getUserSession();
        String selectedUsername = usernames.get(selectedPosition - 1);

        try {
            transactions.transferBalance(userInput, selectedUsername);
            Transaction newTransaction = new Transaction(
                currentUser.username(),
                TransactionTypes.TRANSFER,
                userInput,
                LocalDate.now(),
                currentUser.account().balance()
            );
            transactionRepository.addNewTransaction(currentUser.username(), newTransaction);
            storageService.addNewTransactionData(newTransaction);
            storageService.updateUserData(currentUser);
        } catch (InvalidAmountException | IllegalArgumentException | InsufficientFundsException | IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
