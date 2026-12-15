package com.example.banking;

import com.example.banking.auth.Auth;
import com.example.banking.repository.TransactionRepository;
import com.example.banking.repository.UserRepository;
import com.example.banking.service.Transactions;
import com.example.banking.session.UserSession;
import com.example.banking.ui.StarterMenu;

public class Main {
    void main() {
        UserRepository userRepository = new UserRepository();
        TransactionRepository transactionRepository = new TransactionRepository();
        UserSession userSession = new UserSession();
        Auth auth = new Auth(userRepository, userSession);
        Transactions transactions = new Transactions(userRepository, userSession);
        StarterMenu starterMenu = new StarterMenu(
            auth,
            userSession,
            transactions,
            userRepository,
            transactionRepository);

        starterMenu.run();
    }
}
