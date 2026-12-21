package com.example.banking.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Stream;

import com.example.banking.model.Accounts.Account;
import com.example.banking.model.Accounts.CheckingAccount;
import com.example.banking.model.Accounts.SavingsAccount;
import com.example.banking.model.Transactions.Transaction;
import com.example.banking.model.Transactions.TransactionTypes;
import com.example.banking.model.Users.User;
import com.example.banking.model.Users.UserRoles;

public class StorageService {
    private final Path usersFile = Path.of("src/main/java/com/example/banking/storage/users.csv");
    private final Path transactionsFile = Path.of("src/main/java/com/example/banking/storage/transactions.csv");

    public void addNewUserData(User user) {
        try (BufferedWriter writer = Files.newBufferedWriter(usersFile, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            String interestRate = "";
            String overdraftLimit = "";
            if (user.account() instanceof SavingsAccount savingsAccount) {
                interestRate = savingsAccount.interestRate().toString();
            }  
            
            if (user.account() instanceof CheckingAccount checkingAccount) {
                overdraftLimit = checkingAccount.overdraftLimit().toString();
            }

            writer.write(user.username() + ";" + user.password() + ";"
                    + user.account().accountType() + ";" + user.account().balance() + ";"
                    + interestRate + ";" + overdraftLimit + ";" + user.userRole());
            writer.newLine();
            System.out.println("Added user succesfully");
        } catch (IOException e) {
            System.err.println("Could not locate the file to add the user.");
        }
    }
    
    public synchronized void addNewTransactionData(Transaction transaction) {
        try (BufferedWriter writer = Files.newBufferedWriter(transactionsFile, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(transaction.id() + ";" + transaction.username() + ";" + transaction.type() + ";" + transaction.amount()
                    + ";" + transaction.timestamp() + ";" + transaction.newBalance());
            writer.newLine();
            System.out.println("Added transaction succesfully");
        } catch (IOException e) {
            System.err.println("Could not locate the file to add the transaction.");
        }
    }

    public LinkedHashMap<String, User> getAllUsersData() {
        LinkedHashMap<String, User> users = new LinkedHashMap<>();

        try (Stream<String> lines = Files.lines(usersFile)) {
            lines.skip(1).filter(line -> !line.isBlank()).forEach(line -> {
                String[] fields = line.split(";", -1);

                String username = fields[0];
                String password = fields[1];
                BigDecimal balance = new BigDecimal(fields[3]);

                Account account = switch (fields[2]) {
                    case "Savings" -> new SavingsAccount(balance, new BigDecimal(fields[4]));
                    case "Checking" -> new CheckingAccount(balance, new BigDecimal(fields[5]));
                    default -> throw new IllegalArgumentException("Unknown account type: " + fields[2]);
                };

                User user = new User(
                        username, password, account, UserRoles.valueOf(fields[6]));
                users.put(username, user);
            });
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read users file.", e);
        }

        return users;
    }

    public LinkedHashMap<String, List<Transaction>> getAllTransactionsData() {
        LinkedHashMap<String, List<Transaction>> transactionsByUsername = new LinkedHashMap<>();
        try (Stream<String> lines = Files.lines(transactionsFile)) {
            lines.skip(1).filter(line -> !line.isBlank()).forEach(line -> {
                String[] fields = line.split(";", -1);
    
                Transaction transaction = new Transaction(
                        Long.parseLong(fields[0]),
                        fields[1],
                        TransactionTypes.valueOf(fields[2]),
                        new BigDecimal(fields[3]),
                        LocalDate.parse(fields[4]),
                        new BigDecimal(fields[5]));
                transactionsByUsername
                        .computeIfAbsent(transaction.username(), username -> new ArrayList<>())
                        .add(transaction);
            });
        } catch (IOException e) {
            throw new UncheckedIOException("Could not get all transactions", e);
        }
        return transactionsByUsername;
    }

    public void updateUserData(User user) throws IOException {
        List<String> lines = Files.readAllLines(usersFile);

        List<String> updatedLines = lines.stream()
            .map(line -> {
                if (line.isBlank() || line.startsWith("username;")) {
                    return line;
                }
                String[] fields = line.split(";", -1);
                if (fields[0].equals(user.username())) {
                    fields[3] = user.account().balance().toString();
                    return String.join(";", fields);
                }
                return line;
            })
            .toList();

        Files.write(usersFile, updatedLines);
    }
}
