package com.example.banking.model.Accounts;

import java.math.BigDecimal;

import com.example.banking.exceptions.InsufficientFundsException;
import com.example.banking.exceptions.InvalidAmountException;

public class CheckingAccount extends Account {
    private final BigDecimal overdraftLimit;

    public CheckingAccount(BigDecimal openingBalance, BigDecimal overdraftLimit) {
        super(openingBalance);
        this.overdraftLimit = requireMoneyAmount(overdraftLimit, "Overdraft limit");
        if (this.overdraftLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Overdraft limit cannot be negative.");
        }
    }

    public BigDecimal overdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public String accountType() {
        return "Checking";
    }

    @Override
    public synchronized void withdraw(BigDecimal amount) {
        BigDecimal withdrawalAmount = requireMoneyAmount(amount, "Withdrawal amount");
        if (!isPositive(withdrawalAmount)) {
            throw new InvalidAmountException("Withdrawal must be greater than zero.");
        }

        BigDecimal availableBalance = balance().add(overdraftLimit);
        if (availableBalance.compareTo(withdrawalAmount) < 0) {
            throw new InsufficientFundsException("Withdrawal exceeds the balance and overdraft limit.");
        }

        subtractFromBalance(withdrawalAmount);
    }
}
