package com.shahana.banking.Util;

import java.security.SecureRandom;

/**
 * Utility class for generating and checking 12-digit bank account numbers.
 */
public final class AccountNumberGenerator {
    private static final int ACCOUNT_LENGTH = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    private AccountNumberGenerator() {
    }

    public static long generateAccountNumber() {
        // Keep the first digit between 1 and 9 so a leading zero is never dropped by long.
        long accountNumber = 1L + RANDOM.nextInt(9);
        for (int i = 1; i < ACCOUNT_LENGTH; i++) {
            accountNumber = accountNumber * 10 + RANDOM.nextInt(10);
        }
        return accountNumber;
    }

    public static boolean isValidAccountNumber(long accountNumber) {
        return accountNumber > 0 && String.valueOf(accountNumber).length() == ACCOUNT_LENGTH;
    }
}
