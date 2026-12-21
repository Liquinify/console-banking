package com.example.banking.model.Accounts;

import java.math.BigDecimal;

import com.example.banking.exceptions.InsufficientFundsException;
import com.example.banking.exceptions.InvalidAmountException;
import com.example.banking.interfaces.InterestBearing;

public class SavingsAccount extends Account implements InterestBearing {
    private final BigDecimal interestRate;

    public SavingsAccount(BigDecimal openingBalance, BigDecimal interestRate) {
        super(openingBalance);
        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Interest rate cannot be null or negative.");
        }

        this.interestRate = interestRate;
    }

    @Override
    public BigDecimal interestRate() {
        return interestRate;
    }

    @Override
    public String accountType() {
        return "Savings";
    }

    @Override
    public synchronized void withdraw(BigDecimal amount) {
        BigDecimal withdrawalAmount = requireMoneyAmount(amount, "Withdrawal amount");
        if (!isPositive(withdrawalAmount)) {
            throw new InvalidAmountException("Withdrawal must be greater than zero.");
        }
        if (balance().compareTo(withdrawalAmount) < 0) {
            throw new InsufficientFundsException("Insufficient funds.");
        }
        subtractFromBalance(withdrawalAmount);
    }

    public synchronized void applyInterest() {
        BigDecimal interest = calculateInterest();
        if (interest.signum() > 0) {
            deposit(interest);
        }
    }
}
