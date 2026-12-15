package com.example.banking.ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class ConsoleInput {
    public static final Scanner appScanner = new Scanner(System.in);

    public int readIntOption() {
        String input = appScanner.nextLine();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public BigDecimal readBigDecimalOption() {
        while (true) {
            String input = appScanner.nextLine();
            try {
                if (!input.matches("\\d+(\\.\\d{1,2})?")) {
                    System.out.println("Enter an amount with at most two decimal places.");
                    continue;
                }

                return new BigDecimal(input).setScale(2, RoundingMode.HALF_EVEN);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount, for example 12.50:");
            }
        }
    }

    public void waitForEnter() {
        System.out.println("Press Enter to return to the menu.");
        ConsoleInput.appScanner.nextLine();
    }
}
