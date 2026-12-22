package com.example.banking.service;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

import org.junit.Test;

import com.example.banking.model.Accounts.CheckingAccount;
import com.example.banking.model.Accounts.SavingsAccount;
import com.example.banking.model.Users.User;
import com.example.banking.model.Users.UserRoles;
import com.example.banking.repository.UserRepository;

public class InterestServiceTest {
    @Test
    public void appliesAndPersistsInterestOnlyForSavingsAccounts() {
        SavingsAccount savings = new SavingsAccount(new BigDecimal("1000.00"), new BigDecimal("0.02"));
        CheckingAccount checking = new CheckingAccount(new BigDecimal("500.00"), new BigDecimal("100.00"));
        User savingsUser = user("saver", savings);
        User checkingUser = user("checker", checking);
        UserRepository users = new UserRepository(Map.of(
                savingsUser.username(), savingsUser,
                checkingUser.username(), checkingUser));
        RecordingStorageService storage = new RecordingStorageService();

        try (InterestService service = new InterestService(users, storage)) {
            service.applyInterestToSavingsAccounts();
        }

        assertEquals(new BigDecimal("1020.00"), savings.balance());
        assertEquals(new BigDecimal("500.00"), checking.balance());
        assertEquals(1, storage.updatedUsers);
        assertEquals("saver", storage.lastUpdatedUsername);
    }

    private static User user(String username, com.example.banking.model.Accounts.Account account) {
        return new User(username, "password", account, UserRoles.CUSTOMER);
    }

    private static final class RecordingStorageService extends StorageService {
        private int updatedUsers;
        private String lastUpdatedUsername;

        @Override
        public void updateUserData(User user) throws IOException {
            updatedUsers++;
            lastUpdatedUsername = user.username();
        }
    }
}
