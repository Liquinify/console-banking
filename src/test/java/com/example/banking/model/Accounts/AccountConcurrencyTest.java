package com.example.banking.model.Accounts;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import org.junit.Test;

import com.example.banking.exceptions.InsufficientFundsException;
import com.example.banking.exceptions.InvalidAmountException;

public class AccountConcurrencyTest {
    @Test
    public void concurrentDepositsAllUpdateTheBalance() throws Exception {
        SavingsAccount account = new SavingsAccount(new BigDecimal("0.00"), new BigDecimal("0.02"));

        try (ExecutorService executor = Executors.newFixedThreadPool(8)) {
            List<Future<?>> deposits = new ArrayList<>();
            for (int i = 0; i < 1000; i++) {
                deposits.add(executor.submit(() -> account.deposit(new BigDecimal("0.01"))));
            }
            for (Future<?> deposit : deposits) {
                deposit.get();
            }
        }

        assertEquals(new BigDecimal("10.00"), account.balance());
    }

    @Test
    public void savingsWithdrawalRejectsInsufficientFundsWithoutChangingBalance() {
        SavingsAccount account = new SavingsAccount(new BigDecimal("10.00"), new BigDecimal("0.02"));

        assertThrows(InsufficientFundsException.class,() -> account.withdraw(new BigDecimal("10.01")));
        assertEquals(new BigDecimal("10.00"), account.balance());
    }

    @Test
    public void depositRejectsNonPositiveAmounts() {
        SavingsAccount account = new SavingsAccount(new BigDecimal("10.00"), new BigDecimal("0.02"));

        assertThrows(InvalidAmountException.class, () -> account.deposit(BigDecimal.ZERO));
        assertEquals(new BigDecimal("10.00"), account.balance());
    }
}
