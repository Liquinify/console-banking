package com.example.banking.auth;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import com.example.banking.model.Accounts.Account;
import com.example.banking.model.Users.User;
import com.example.banking.model.Users.UserRoles;
import com.example.banking.repository.UserRepository;
import com.example.banking.service.StorageService;
import com.example.banking.session.UserSession;

public class Auth {
    private final UserRepository users;
    private final UserSession userSession;
    private final StorageService storageService = new StorageService();

    public Auth(UserRepository users, UserSession userSession) {
        this.users = users;
        this.userSession = userSession;
    }

    public boolean registerUser(String userName, String userPassword, Account account) {
        if (users.containsUser(userName)) {
            System.err.println("Username with this name already exists.");
            return false;
        }
        String password = hashPassword(userPassword);
        User newUser = new User(userName, password, account, UserRoles.CUSTOMER);
        users.addNewUser(userName, newUser);
        storageService.addNewUserData(newUser);
        userSession.getNewSession(newUser);
        return true;
    }

    public boolean loginUser(String login, String password) {
        User userLogin = users.getUser(login);
        if (userLogin == null) {
            System.err.println("Username does not exist.");
            return false;
        }

        String hashedPassword = hashPassword(password);
        if (!hashedPassword.equals(userLogin.password())) {
            System.err.println("Incorrect password.");
            return false;
        }

        userSession.getNewSession(userLogin);
        return true;
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] passwordBytes = password.getBytes();
            md.update(passwordBytes);
            byte[] bytes = md.digest();
            String hashedPassword = hexToBytes(bytes);

            return hashedPassword;
        } catch (NoSuchAlgorithmException e) {
            System.err.println("couldn't make digest of partial content " + e);
        }

        return "";
    }

    private static String hexToBytes(byte[] bytes) {
        StringBuilder hexPassword = new StringBuilder();
        for (byte hexByte : bytes) {
            hexPassword.append(String.format("%02X", hexByte));
        }

        return hexPassword.toString();
    }
}
