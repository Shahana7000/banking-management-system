package com.shahana.banking.Constant;

/**
 * Application-wide constants for storage paths, formats, limits, and validation patterns.
 */
public final class BankingConstants {
    public static final String DATA_DIRECTORY = "data";
    public static final String CUSTOMERS_DATA_FILE = "data/customers.dat";
    public static final String ACCOUNTS_DATA_FILE = "data/accounts.dat";
    public static final String TRANSACTIONS_DATA_FILE = "data/transactions.dat";
    public static final String BENEFICIARIES_DATA_FILE = "data/beneficiaries.dat";
    public static final String CARDS_DATA_FILE = "data/cards.dat";

    public static final int ACCOUNT_NUMBER_LENGTH = 12;
    public static final int CARD_NUMBER_LENGTH = 16;
    public static final int PIN_LENGTH = 4;
    public static final int CARD_VALIDITY_YEARS = 5;

    public static final double DEFAULT_DAILY_WITHDRAWAL_LIMIT = 50000.0;
    public static final double MINIMUM_SAVINGS_BALANCE = 500.0;

    public static final String DATE_FORMAT = "dd-MM-yyyy";
    public static final String DATE_TIME_FORMAT = "dd-MM-yyyy HH:mm:ss";

    public static final String PHONE_REGEX = "^\\d{10}$";
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    public static final String PAN_REGEX = "^[A-Z]{5}[0-9]{4}[A-Z]$";
    public static final String IFSC_REGEX = "^[A-Z]{4}0[A-Z0-9]{6}$";

    private BankingConstants() {
    }
}
