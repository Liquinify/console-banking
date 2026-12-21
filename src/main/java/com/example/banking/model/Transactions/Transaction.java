package com.example.banking.model.Transactions;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transaction(long id, String username, TransactionTypes type, BigDecimal amount, LocalDate timestamp, BigDecimal newBalance) {}
