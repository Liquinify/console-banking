package com.example.banking.service;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.example.banking.model.Accounts.SavingsAccount;
import com.example.banking.model.Users.User;
import com.example.banking.repository.UserRepository;

public class InterestService implements AutoCloseable {
    private final StorageService storageService = new StorageService();
    private final UserRepository userRepository;

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    public InterestService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                applyInterestToSavingsAccounts();
            } catch (IOException e) {
                System.err.println("Could not save monthly interest: " + e.getMessage());
            }
        }, 5, 5, TimeUnit.MINUTES);
    }

    @Override
    public void close() {
        scheduler.close();
    }

    public void applyInterestToSavingsAccounts() throws IOException {
        for (String username : userRepository.getUsernames()) {
            User user = userRepository.getUser(username);

            if (user.account() instanceof SavingsAccount savingsAccount) {
                savingsAccount.applyInterest();
                storageService.updateUserData(user);
            }
        }
    }
}
