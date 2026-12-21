package com.example.banking.model.Accounts;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.example.banking.exceptions.InvalidAmountException;
import com.example.banking.interfaces.Withdrawable;

public abstract class Account implements Withdrawable {
    private BigDecimal balance;

    public abstract String accountType();

    protected Account(BigDecimal openingBalance) {
        this.balance = requireMoneyAmount(openingBalance, "Opening balance");
        if (this.balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Opening balance cannot be negative.");
        }
    }

    public synchronized BigDecimal balance() {
        return balance;
    }

    public synchronized void deposit(BigDecimal amount) {
        BigDecimal depositAmount = requireMoneyAmount(amount, "Deposit amount");
        if (depositAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Deposit must be greater than zero.");
        }
        balance = balance.add(depositAmount);
    }

    protected synchronized void subtractFromBalance(BigDecimal amount) {
        balance = balance.subtract(amount);
    }

    protected static BigDecimal requireMoneyAmount(BigDecimal amount, String description) {
        if (amount == null) {
            throw new InvalidAmountException(description + " is required.");
        }

        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new InvalidAmountException(description + " cannot have more than two decimal places.");
        }
    }
}
