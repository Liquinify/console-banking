package com.example.banking.repository;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import com.example.banking.model.Transactions.Transaction;
import com.example.banking.model.Transactions.TransactionsSortDirection;
import com.example.banking.service.StorageService;

public class TransactionRepository {
    private final StorageService storageService = new StorageService();
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Transaction>> transactionsByUser;
    private final AtomicLong lastTransactionId;

    public TransactionRepository() {
        LinkedHashMap<String,List<Transaction>> storedTransactions = storageService.getAllTransactionsData();
        transactionsByUser = new ConcurrentHashMap<>();
        storedTransactions.forEach((username, transactions) -> {
            transactionsByUser.put(username, new CopyOnWriteArrayList<>(transactions));
        });
        long highestId = storedTransactions.values().stream()
                .flatMap(List::stream)
                .mapToLong(Transaction::id)
                .max()
                .orElse(0);
        lastTransactionId = new AtomicLong(highestId);
    }

    public void addNewTransaction(String username, Transaction transaction) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction is required.");
        }

        transactionsByUser.computeIfAbsent(username, key -> new CopyOnWriteArrayList<>()).add(transaction);
    }

    public List<Transaction> readTransactionsByUsername(String username) {
        List<Transaction> transactions = transactionsByUser.get(username);
        return transactions == null
                ? Collections.emptyList()
                : List.copyOf(transactions);
    }

    public List<Transaction> readTransactionsByType(String username, String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Transaction type is required.");
        }

        return readTransactionsByUsername(username).stream()
                .filter(transaction -> transaction.type().toString().equalsIgnoreCase(type))
                .toList();
    }

    public List<Transaction> readTransactionsSortedByAmount(String username, TransactionsSortDirection order) {
        Comparator<Transaction> comparator = Comparator.comparing(Transaction::amount);

        if (order == TransactionsSortDirection.DESC) {
            comparator = comparator.reversed();
        }

        return readTransactionsByUsername(username).stream()
                .sorted(comparator)
                .toList();
    }

    public List<Transaction> readLastTransactions(String username, int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Count cannot be negative.");
        }

        List<Transaction> transactions = readTransactionsByUsername(username);
        if (count == 0 || transactions.isEmpty()) {
            return Collections.emptyList();
        }

        int startIndex = Math.max(0, transactions.size() - count);
        return List.copyOf(transactions.subList(startIndex, transactions.size()));
    }

    public boolean containsTransactions(String username) {
        return transactionsByUser.containsKey(username);
    }

    public long nextId() {
        return lastTransactionId.incrementAndGet();
    }
}
