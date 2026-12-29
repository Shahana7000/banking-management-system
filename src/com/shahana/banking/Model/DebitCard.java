package com.shahana.banking.Model;

import com.shahana.banking.Enum.CardType;
import com.shahana.banking.Util.DateUtil;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a payment/debit card linked to a bank account.
 */
public class DebitCard implements Serializable {
    private static final long serialVersionUID = 1L;

    private String cardNumber;
    private long accountNumber;
    private int customerId;
    private CardType cardType;
    private String cvv;
    private String pinHash;
    private LocalDate expiryDate;
    private boolean active;
    private double dailyWithdrawalLimit;

    public DebitCard() {
        this.active = true;
    }

    public DebitCard(String cardNumber, long accountNumber, int customerId, CardType cardType,
                     String cvv, String pinHash, LocalDate expiryDate, double dailyWithdrawalLimit) {
        this.cardNumber = cardNumber;
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.cardType = cardType;
        this.cvv = cvv;
        this.pinHash = pinHash;
        this.expiryDate = expiryDate;
        this.active = true;
        this.dailyWithdrawalLimit = dailyWithdrawalLimit;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public CardType getCardType() {
        return cardType;
    }

    public void setCardType(CardType cardType) {
        this.cardType = cardType;
    }

    public String getCvv() {
        return cvv;
    }

    public void setCvv(String cvv) {
        this.cvv = cvv;
    }

    public String getPinHash() {
        return pinHash;
    }

    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public double getDailyWithdrawalLimit() {
        return dailyWithdrawalLimit;
    }

    public void setDailyWithdrawalLimit(double dailyWithdrawalLimit) {
        this.dailyWithdrawalLimit = dailyWithdrawalLimit;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public String getMaskedCardNumber() {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return "****-****-****-" + lastFour;
    }

    @Override
    public String toString() {
        return "DebitCard{"
                + "cardNumber='" + getMaskedCardNumber() + '\''
                + ", accountNumber=" + accountNumber
                + ", customerId=" + customerId
                + ", cardType=" + cardType
                + ", expiryDate=" + DateUtil.formatDate(expiryDate)
                + ", active=" + active
                + ", dailyWithdrawalLimit=" + dailyWithdrawalLimit
                + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof DebitCard)) {
            return false;
        }
        DebitCard other = (DebitCard) obj;
        return Objects.equals(cardNumber, other.cardNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cardNumber);
    }
}
