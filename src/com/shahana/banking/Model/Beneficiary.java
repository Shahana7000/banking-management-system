package com.shahana.banking.Model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a saved beneficiary/payee for a customer.
 */
public class Beneficiary implements Serializable {
    private static final long serialVersionUID = 1L;

    private int beneficiaryId;
    private int customerId;
    private String beneficiaryName;
    private long beneficiaryAccountNumber;
    private String bankName;
    private String ifscCode;

    public Beneficiary() {
    }

    public Beneficiary(int beneficiaryId, String beneficiaryName, int customerId,
                       long beneficiaryAccountNumber, String bankName, String ifscCode) {
        this.beneficiaryId = beneficiaryId;
        this.beneficiaryName = beneficiaryName;
        this.customerId = customerId;
        this.beneficiaryAccountNumber = beneficiaryAccountNumber;
        this.bankName = bankName;
        this.ifscCode = ifscCode;
    }

    public int getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(int beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    public long getBeneficiaryAccountNumber() {
        return beneficiaryAccountNumber;
    }

    public void setBeneficiaryAccountNumber(long beneficiaryAccountNumber) {
        this.beneficiaryAccountNumber = beneficiaryAccountNumber;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getIfscCode() {
        return ifscCode;
    }

    public void setIfscCode(String ifscCode) {
        this.ifscCode = ifscCode;
    }

    @Override
    public String toString() {
        return "Beneficiary{"
                + "beneficiaryId=" + beneficiaryId
                + ", customerId=" + customerId
                + ", beneficiaryName='" + beneficiaryName + '\''
                + ", beneficiaryAccountNumber=" + beneficiaryAccountNumber
                + ", bankName='" + bankName + '\''
                + ", ifscCode='" + ifscCode + '\''
                + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Beneficiary)) {
            return false;
        }
        Beneficiary other = (Beneficiary) obj;
        return beneficiaryId == other.beneficiaryId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(beneficiaryId);
    }
}
