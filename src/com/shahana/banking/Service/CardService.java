package com.shahana.banking.Service;

import com.shahana.banking.Enum.AccountStatus;
import com.shahana.banking.Enum.CardType;
import com.shahana.banking.Exceptions.AccountNotFoundException;
import com.shahana.banking.Exceptions.InsufficientBalanceException;
import com.shahana.banking.Exceptions.InvalidAmountException;
import com.shahana.banking.Model.Account;
import com.shahana.banking.Model.DebitCard;
import com.shahana.banking.Util.PasswordUtil;
import com.shahana.banking.Util.ValidationUtil;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Manages debit/payment card issuance, PIN updates, blocking, and ATM withdrawals.
 */
public class CardService {
    public static final String DEFAULT_STORAGE_PATH = "data/cards.dat";
    private static final int CARD_NUMBER_LENGTH = 16;
    private static final int CARD_VALIDITY_YEARS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountService accountService;
    private final List<DebitCard> cards;
    private final String storageFilePath;

    public CardService(AccountService accountService) {
        this(accountService, DEFAULT_STORAGE_PATH);
    }

    public CardService(AccountService accountService, String storageFilePath) {
        this.accountService = Objects.requireNonNull(accountService, "AccountService cannot be null.");
        if (!ValidationUtil.isNotBlank(storageFilePath)) {
            throw new IllegalArgumentException("Storage file path cannot be null or blank.");
        }
        this.cards = new ArrayList<>();
        this.storageFilePath = storageFilePath;
        loadFromFile();
    }

    public DebitCard issueCard(long accountNumber, CardType cardType, String pin, double dailyWithdrawalLimit)
            throws AccountNotFoundException, InvalidAmountException {
        Account account = accountService.getAccountByNumber(accountNumber);
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Cards can only be issued for active accounts.");
        }
        if (account.getCustomer() == null) {
            throw new IllegalStateException("Account has no customer linked.");
        }
        Objects.requireNonNull(cardType, "CardType cannot be null.");
        if (Double.isNaN(dailyWithdrawalLimit) || Double.isInfinite(dailyWithdrawalLimit)
                || !ValidationUtil.isPositiveAmount(dailyWithdrawalLimit)) {
            throw new InvalidAmountException("Daily withdrawal limit must be greater than zero.");
        }

        String pinHash = PasswordUtil.hashPin(pin);
        String cardNumber = generateUniqueCardNumber();
        String cvv = String.format("%03d", RANDOM.nextInt(1000));
        LocalDate expiryDate = LocalDate.now().plusYears(CARD_VALIDITY_YEARS);

        DebitCard card = new DebitCard(
                cardNumber,
                account.getAccountNumber(),
                account.getCustomer().getCustomerId(),
                cardType,
                cvv,
                pinHash,
                expiryDate,
                dailyWithdrawalLimit
        );
        cards.add(copyCard(card));
        saveToFile();
        return copyCard(card);
    }

    public DebitCard getCardByNumber(String cardNumber) {
        return copyCard(findMutableCard(cardNumber));
    }

    public List<DebitCard> getCardsByAccount(long accountNumber) throws AccountNotFoundException {
        accountService.getAccountByNumber(accountNumber);
        List<DebitCard> result = new ArrayList<>();
        for (DebitCard card : cards) {
            if (card.getAccountNumber() == accountNumber) {
                result.add(copyCard(card));
            }
        }
        return result;
    }

    public List<DebitCard> getCardsByCustomer(int customerId) {
        if (!ValidationUtil.isPositiveId(customerId)) {
            throw new IllegalArgumentException("Customer ID must be greater than zero.");
        }
        List<DebitCard> result = new ArrayList<>();
        for (DebitCard card : cards) {
            if (card.getCustomerId() == customerId) {
                result.add(copyCard(card));
            }
        }
        return result;
    }

    public List<DebitCard> getAllCards() {
        List<DebitCard> result = new ArrayList<>(cards.size());
        for (DebitCard card : cards) {
            result.add(copyCard(card));
        }
        return result;
    }

    public void changePin(String cardNumber, String oldPin, String newPin) {
        DebitCard card = findMutableCard(cardNumber);
        if (!PasswordUtil.verifyPin(oldPin, card.getPinHash())) {
            throw new IllegalArgumentException("Current PIN is incorrect.");
        }
        if (Objects.equals(oldPin.trim(), newPin == null ? null : newPin.trim())) {
            throw new IllegalArgumentException("New PIN must be different from the current PIN.");
        }
        card.setPinHash(PasswordUtil.hashPin(newPin));
        saveToFile();
    }

    public boolean verifyCardPin(String cardNumber, String pin) {
        DebitCard card = findMutableCard(cardNumber);
        return card.isActive() && !card.isExpired() && PasswordUtil.verifyPin(pin, card.getPinHash());
    }

    public DebitCard blockCard(String cardNumber) {
        DebitCard card = findMutableCard(cardNumber);
        card.setActive(false);
        saveToFile();
        return copyCard(card);
    }

    public DebitCard unblockCard(String cardNumber) {
        DebitCard card = findMutableCard(cardNumber);
        if (card.isExpired()) {
            throw new IllegalStateException("Cannot unblock an expired card.");
        }
        card.setActive(true);
        saveToFile();
        return copyCard(card);
    }

    public Account withdrawWithCard(String cardNumber, String pin, double amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {
        DebitCard card = findMutableCard(cardNumber);
        if (!card.isActive()) {
            throw new IllegalStateException("Card is blocked.");
        }
        if (card.isExpired()) {
            throw new IllegalStateException("Card is expired.");
        }
        if (!PasswordUtil.verifyPin(pin, card.getPinHash())) {
            throw new IllegalArgumentException("Invalid card PIN.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || !ValidationUtil.isPositiveAmount(amount)) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        if (amount > card.getDailyWithdrawalLimit()) {
            throw new IllegalArgumentException(
                    "Amount exceeds card daily withdrawal limit: " + card.getDailyWithdrawalLimit());
        }
        return accountService.withdraw(card.getAccountNumber(), amount);
    }

    private DebitCard findMutableCard(String cardNumber) {
        if (!ValidationUtil.isNotBlank(cardNumber)) {
            throw new IllegalArgumentException("Card number cannot be empty.");
        }
        String normalized = cardNumber.trim();
        return findCardOptional(normalized)
                .orElseThrow(() -> new IllegalArgumentException("Card not found."));
    }

    private Optional<DebitCard> findCardOptional(String cardNumber) {
        for (DebitCard card : cards) {
            if (Objects.equals(card.getCardNumber(), cardNumber)) {
                return Optional.of(card);
            }
        }
        return Optional.empty();
    }

    private String generateUniqueCardNumber() {
        String cardNumber;
        do {
            StringBuilder builder = new StringBuilder(CARD_NUMBER_LENGTH);
            builder.append('4');
            for (int i = 1; i < CARD_NUMBER_LENGTH; i++) {
                builder.append(RANDOM.nextInt(10));
            }
            cardNumber = builder.toString();
        } while (findCardOptional(cardNumber).isPresent());
        return cardNumber;
    }

    private DebitCard copyCard(DebitCard card) {
        DebitCard copy = new DebitCard(
                card.getCardNumber(),
                card.getAccountNumber(),
                card.getCustomerId(),
                card.getCardType(),
                card.getCvv(),
                card.getPinHash(),
                card.getExpiryDate(),
                card.getDailyWithdrawalLimit()
        );
        copy.setActive(card.isActive());
        return copy;
    }

    private void loadFromFile() {
        File file = new File(storageFilePath);
        if (!file.exists() || file.length() == 0) {
            return;
        }
        try (ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream(file))) {
            Object data = inputStream.readObject();
            if (data instanceof List<?>) {
                for (Object item : (List<?>) data) {
                    if (item instanceof DebitCard) {
                        cards.add((DebitCard) item);
                    }
                }
            }
        } catch (EOFException ignored) {
            // Treat an empty/incomplete initial file as empty storage.
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load cards from file: " + storageFilePath, e);
        }
    }

    private void saveToFile() {
        File file = new File(storageFilePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IllegalStateException("Failed to create storage directory: " + parentDir.getPath());
        }
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(file))) {
            outputStream.writeObject(new ArrayList<>(cards));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save cards to file: " + storageFilePath, e);
        }
    }
}
