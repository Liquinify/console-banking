package com.example.banking.service;

import java.math.BigDecimal;

import com.example.banking.model.Accounts.Account;
import com.example.banking.model.Users.User;
import com.example.banking.repository.UserRepository;
import com.example.banking.session.UserSession;

public class TransactionsService {
    private final UserSession userSession;
    private final UserRepository users;

    public TransactionsService(UserRepository users, UserSession userSession) {
        this.users = users;
        this.userSession = userSession;
    }

    public void depositBalance(BigDecimal amount) {
        userSession.getUserSession().account().deposit(amount);
    }

    public void withdrawBalance(BigDecimal amount) {
        userSession.getUserSession().account().withdraw(amount);
    }

    public void transferBalance(BigDecimal transferAmount, String receivedUsername) {
        User currentUser = userSession.getUserSession();
        User receivedUser = users.getUser(receivedUsername);

        if (receivedUser == null) {
            throw new IllegalArgumentException("The selected recipient does not exist.");
        }

        if (currentUser.username().equals(receivedUsername)) {
            throw new IllegalArgumentException("Cannot transfer to the same user.");
        }

        Account senderAccount = currentUser.account();
        Account recipientAccount = receivedUser.account();
        senderAccount.withdraw(transferAmount);
        recipientAccount.deposit(transferAmount);
    }
}
