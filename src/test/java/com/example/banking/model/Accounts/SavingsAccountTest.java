package com.example.banking.model.Accounts;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class SavingsAccountTest {
    @Test
    public void applyInterestAddsRoundedInterestToBalance() {
        SavingsAccount account = new SavingsAccount(new BigDecimal("1000.00"), new BigDecimal("0.02"));
        account.applyInterest();

        assertEquals(new BigDecimal("1020.00"), account.balance());
    }

    @Test
    public void zeroInterestLeavesBalanceUnchanged() {
        SavingsAccount account = new SavingsAccount(new BigDecimal("1000.00"), BigDecimal.ZERO);
        account.applyInterest();

        assertEquals(new BigDecimal("1000.00"), account.balance());
    }

    @Test
    public void applyInterestUsesTwoDecimalPlaceRounding() {
        SavingsAccount account = new SavingsAccount(new BigDecimal("3.00"), new BigDecimal("0.005"));
        account.applyInterest();

        assertEquals(new BigDecimal("3.02"), account.balance());
    }
}
