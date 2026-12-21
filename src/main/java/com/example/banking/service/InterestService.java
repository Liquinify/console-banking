package com.example.banking.service;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.example.banking.model.Accounts.SavingsAccount;
import com.example.banking.model.Users.User;
import com.example.banking.repository.UserRepository;

public class InterestService implements AutoCloseable {
    private final StorageService storageService;
    private final UserRepository userRepository;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public InterestService(UserRepository userRepository, StorageService storageService) {
        this.userRepository = userRepository;
        this.storageService = storageService;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(() -> {
            applyInterestToSavingsAccounts();
        }, 30, 30, TimeUnit.DAYS);
    }

    @Override
    public void close() {
        scheduler.close();
    }

    public void applyInterestToSavingsAccounts() {
        try {
            for (User user : userRepository.getAllUsers().values()) {
                if (user.account() instanceof SavingsAccount savingsAccount) {
                    savingsAccount.applyInterest();
                    storageService.updateUserData(user);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not save monthly interest: " + e.getMessage());
        }
    }
}
