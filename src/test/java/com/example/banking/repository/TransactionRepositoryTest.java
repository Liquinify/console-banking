package com.example.banking.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.Test;

import com.example.banking.model.Transactions.Transaction;
import com.example.banking.model.Transactions.TransactionTypes;

public class TransactionRepositoryTest {
    @Test
    public void nextIdContinuesAfterHighestStoredTransactionId() {
        TransactionRepository repository = new TransactionRepository(storedTransactions(12));

        assertEquals(13L, repository.nextId());
    }

    @Test
    public void concurrentIdRequestsAreUnique() throws Exception {
        TransactionRepository repository = new TransactionRepository(storedTransactions(12));
        List<Callable<List<Long>>> idBatches = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            idBatches.add(() -> {
                List<Long> ids = new ArrayList<>();
                for (int j = 0; j < 100; j++) {
                    ids.add(repository.nextId());
                }
                return ids;
            });
        }

        List<Long> ids = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(8)) {
            for (Future<List<Long>> batch : executor.invokeAll(idBatches)) {
                ids.addAll(batch.get());
            }
        }

        Set<Long> uniqueIds = new HashSet<>(ids);
        assertEquals(800, ids.size());
        assertEquals(800, uniqueIds.size());
        assertTrue(uniqueIds.stream().allMatch(id -> id > 12));
    }

    private static LinkedHashMap<String, List<Transaction>> storedTransactions(long id) {
        LinkedHashMap<String, List<Transaction>> stored = new LinkedHashMap<>();
        stored.put("user", List.of(new Transaction(
                id,
                "user",
                TransactionTypes.DEPOSIT,
                new BigDecimal("10.00"),
                LocalDate.of(2026, 1, 1),
                new BigDecimal("10.00"))));
        return stored;
    }
}
