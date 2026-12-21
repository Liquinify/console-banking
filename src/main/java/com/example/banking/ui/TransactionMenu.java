package com.example.banking.ui;

import java.util.List;

import com.example.banking.model.Transactions.Transaction;
import com.example.banking.model.Transactions.TransactionTypes;
import com.example.banking.model.Transactions.TransactionsSortDirection;
import com.example.banking.repository.TransactionRepository;
import com.example.banking.session.UserSession;

public class TransactionMenu {
    ConsoleInput consoleInput = new ConsoleInput();
    private final TransactionRepository transactionRepository;
    private final UserSession userSession;

    public TransactionMenu(UserSession userSession, TransactionRepository transactionRepository) {
        this.userSession = userSession;
        this.transactionRepository = transactionRepository;
    }

    public void transactionHistoryMenu() {
        boolean isHistoryMenuRunning = true;

        while (isHistoryMenuRunning) {
            System.out.println("Transaction History");
            System.out.println("-------------------");
            System.out.println("1. View all transactions");
            System.out.println("2. Filter transactions by type");
            System.out.println("3. Sort transactions by amount");
            System.out.println("4. View the most recent N transactions");
            System.out.println("5. Return to user menu");

            System.out.println("Pick an option: ");
            switch (consoleInput.readIntOption()) {
                case 1 -> listAllUserTransactions();
                case 2 -> filterTransactionByType();
                case 3 -> sortTransactionByAmount();
                case 4 -> showLastTransactions();
                case 5 -> isHistoryMenuRunning = false;
                default -> System.out.println("Invalid selection. Choose an option from 1 to 5.");
            }
        }
    }

    private void listAllUserTransactions() {
        List<Transaction> usersTransactions = transactionRepository.readTransactionsByUsername(userSession.getUserSession().username());

        for (Transaction userTransaction : usersTransactions) {
            System.out.println(userTransaction);
        }
        consoleInput.waitForEnter();
    }

    private void filterTransactionByType() {
        System.out.println("Filter transactions by type:");
        System.out.println("1. Deposits");
        System.out.println("2. Withdrawals");
        System.out.println("3. Transfers");
        System.out.println("Choose a transaction type (1-3):");
        int userOption = consoleInput.readIntOption();

        switch(userOption) {
            case 1 -> {
                List<Transaction> filteredTransactions = transactionRepository.readTransactionsByType(userSession.getUserSession().username(), TransactionTypes.DEPOSIT.toString());

                for(Transaction transaction : filteredTransactions) {
                    System.out.println(transaction);
                }
            }
            case 2 -> {
                List<Transaction> filteredTransactions = transactionRepository.readTransactionsByType(userSession.getUserSession().username(), TransactionTypes.WITHDRAW.toString());

                for (Transaction transaction : filteredTransactions) {
                    System.out.println(transaction);
                }
            }
            case 3 -> {
                List<Transaction> filteredTransactions = transactionRepository.readTransactionsByType(userSession.getUserSession().username(), TransactionTypes.TRANSFER.toString());

                for (Transaction transaction : filteredTransactions) {
                    System.out.println(transaction);
                }
            }
            default -> {
                System.out.println("Invalid selection. Choose a transaction type from 1 to 3.");
            }
        }
        consoleInput.waitForEnter();
    }

    private void sortTransactionByAmount() {
        System.out.println("Sort transactions by amount:");
        System.out.println("1. Ascending order");
        System.out.println("2. Descending order");
        System.out.println("Choose a sort order (1-2):");
        int userOption = consoleInput.readIntOption();

        switch (userOption) {
            case 1 -> {
                List<Transaction> usersTransactions = transactionRepository.readTransactionsSortedByAmount(userSession.getUserSession().username(), TransactionsSortDirection.ASC);

                for (Transaction userTransaction : usersTransactions) {
                    System.out.println(userTransaction);
                }
            }
            case 2 -> {
                List<Transaction> usersTransactions = transactionRepository.readTransactionsSortedByAmount(userSession.getUserSession().username(), TransactionsSortDirection.DESC);

                for (Transaction userTransaction : usersTransactions) {
                    System.out.println(userTransaction);
                }
            }
            default -> System.out.println("Invalid selection. Choose 1 or 2.");
        }
        consoleInput.waitForEnter();
    }

    private void showLastTransactions() {
        System.out.println("How many recent transactions would you like to view?");
        int userInput = consoleInput.readIntOption();
        List<Transaction> lastTransactionsList = transactionRepository.readLastTransactions(userSession.getUserSession().username(), userInput);

        for (Transaction userTransaction : lastTransactionsList) {
            System.out.println(userTransaction);
        }

        consoleInput.waitForEnter();
    }
}
