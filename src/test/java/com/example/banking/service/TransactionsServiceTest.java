package com.example.banking.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import org.junit.Test;

import com.example.banking.exceptions.InsufficientFundsException;
import com.example.banking.model.Accounts.SavingsAccount;
import com.example.banking.model.Users.User;
import com.example.banking.model.Users.UserRoles;
import com.example.banking.repository.UserRepository;
import com.example.banking.session.UserSession;

public class TransactionsServiceTest {
    @Test
    public void transferDebitsSenderAndCreditsRecipient() {
        SavingsAccount senderAccount = savingsAccount("100.00");
        SavingsAccount recipientAccount = savingsAccount("20.00");
        User sender = user("sender", senderAccount);
        User recipient = user("recipient", recipientAccount);
        TransactionsService service = serviceFor(sender, recipient);

        service.transferBalance(new BigDecimal("25.00"), recipient.username());

        assertEquals(new BigDecimal("75.00"), senderAccount.balance());
        assertEquals(new BigDecimal("45.00"), recipientAccount.balance());
    }

    @Test
    public void failedTransferLeavesBothBalancesUnchanged() {
        SavingsAccount senderAccount = savingsAccount("10.00");
        SavingsAccount recipientAccount = savingsAccount("20.00");
        User sender = user("sender", senderAccount);
        User recipient = user("recipient", recipientAccount);
        TransactionsService service = serviceFor(sender, recipient);

        assertThrows(InsufficientFundsException.class,
                () -> service.transferBalance(new BigDecimal("11.00"), recipient.username()));

        assertEquals(new BigDecimal("10.00"), senderAccount.balance());
        assertEquals(new BigDecimal("20.00"), recipientAccount.balance());
    }

    @Test
    public void oppositeDirectionTransfersCompleteAndPreserveCombinedBalance() throws Exception {
        SavingsAccount firstAccount = savingsAccount("1000.00");
        SavingsAccount secondAccount = savingsAccount("1000.00");
        User first = user("first", firstAccount);
        User second = user("second", secondAccount);
        UserRepository users = new UserRepository(Map.of(first.username(), first, second.username(), second));
        TransactionsService firstService = serviceFor(users, first);
        TransactionsService secondService = serviceFor(users, second);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<?> firstTransfers = executor.submit(() -> {
                for (int i = 0; i < 100; i++) {
                    firstService.transferBalance(BigDecimal.ONE, second.username());
                }
            });
            Future<?> secondTransfers = executor.submit(() -> {
                for (int i = 0; i < 100; i++) {
                    secondService.transferBalance(BigDecimal.ONE, first.username());
                }
            });

            firstTransfers.get(5, TimeUnit.SECONDS);
            secondTransfers.get(5, TimeUnit.SECONDS);
        }

        assertEquals(new BigDecimal("1000.00"), firstAccount.balance());
        assertEquals(new BigDecimal("1000.00"), secondAccount.balance());
    }

    private static TransactionsService serviceFor(User sender, User recipient) {
        UserRepository users = new UserRepository(Map.of(sender.username(), sender, recipient.username(), recipient));
        return serviceFor(users, sender);
    }

    private static TransactionsService serviceFor(UserRepository users, User sender) {
        UserSession session = new UserSession();
        session.getNewSession(sender);
        return new TransactionsService(users, session);
    }

    private static SavingsAccount savingsAccount(String balance) {
        return new SavingsAccount(new BigDecimal(balance), new BigDecimal("0.02"));
    }

    private static User user(String username, SavingsAccount account) {
        return new User(username, "password", account, UserRoles.CUSTOMER);
    }
}
