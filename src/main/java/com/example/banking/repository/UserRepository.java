package com.example.banking.repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.example.banking.model.Users.User;
import com.example.banking.service.StorageService;

public class UserRepository {
    private final Map<String, User> userList;

    public UserRepository() {
        this(new StorageService().getAllUsersData());
    }

    public UserRepository(Map<String, User> users) {
        this.userList = new ConcurrentHashMap<>(users);
    }

    public Map<String, User> getAllUsers() {
        return Map.copyOf(userList);
    }

    public boolean containsUser(String username) {
        return userList.containsKey(username);
    }

    public User getUser(String username) {
        return userList.get(username);
    }

    public List<String> getUsernames() {
        return List.copyOf(userList.keySet());
    }

    public void updateUserData(String username, User userData) {
        userList.replace(username, userData);
    }

    public void addNewUser(String username, User userData) {
        userList.put(username, userData);
    }
}
