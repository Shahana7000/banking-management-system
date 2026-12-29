package com.shahana.banking.Service;

import com.shahana.banking.Exceptions.CustomerNotFoundException;
import com.shahana.banking.Model.Beneficiary;
import com.shahana.banking.Repository.BeneficiaryRepository;
import com.shahana.banking.Repository.CustomerRepository;
import com.shahana.banking.Util.ValidationUtil;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Handles beneficiary validation and business rules for customer payees.
 */
public class BeneficiaryService {
    private static final Pattern IFSC_PATTERN = Pattern.compile("^[A-Z]{4}0[A-Z0-9]{6}$");

    private final BeneficiaryRepository beneficiaryRepository;
    private final CustomerRepository customerRepository;

    public BeneficiaryService(BeneficiaryRepository beneficiaryRepository,
                              CustomerRepository customerRepository) {
        this.beneficiaryRepository = Objects.requireNonNull(
                beneficiaryRepository, "BeneficiaryRepository cannot be null.");
        this.customerRepository = Objects.requireNonNull(
                customerRepository, "CustomerRepository cannot be null.");
    }

    public Beneficiary addBeneficiary(int customerId, String beneficiaryName,
                                      long beneficiaryAccountNumber, String bankName, String ifscCode)
            throws CustomerNotFoundException {
        requireCustomer(customerId);
        int nextId = beneficiaryRepository.getNextBeneficiaryId();
        Beneficiary beneficiary = validateAndBuildBeneficiary(
                nextId, customerId, beneficiaryName, beneficiaryAccountNumber, bankName, ifscCode);
        ensureUniqueAccountForCustomer(customerId, beneficiaryAccountNumber, null);
        beneficiaryRepository.addBeneficiary(beneficiary);
        return beneficiary;
    }

    public Beneficiary getBeneficiaryById(int beneficiaryId) {
        validatePositiveId(beneficiaryId, "Beneficiary ID");
        return beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Beneficiary not found with ID: " + beneficiaryId));
    }

    public List<Beneficiary> getBeneficiariesByCustomerId(int customerId) throws CustomerNotFoundException {
        requireCustomer(customerId);
        return beneficiaryRepository.findByCustomerId(customerId);
    }

    public List<Beneficiary> getAllBeneficiaries() {
        return beneficiaryRepository.findAll();
    }

    public Beneficiary updateBeneficiary(int beneficiaryId, String beneficiaryName,
                                         long beneficiaryAccountNumber, String bankName, String ifscCode) {
        Beneficiary existing = getBeneficiaryById(beneficiaryId);
        Beneficiary updated = validateAndBuildBeneficiary(
                beneficiaryId, existing.getCustomerId(), beneficiaryName,
                beneficiaryAccountNumber, bankName, ifscCode);
        ensureUniqueAccountForCustomer(existing.getCustomerId(), beneficiaryAccountNumber, beneficiaryId);
        if (!beneficiaryRepository.updateBeneficiary(updated)) {
            throw new IllegalArgumentException("Beneficiary not found with ID: " + beneficiaryId);
        }
        return updated;
    }

    public void deleteBeneficiary(int beneficiaryId) {
        validatePositiveId(beneficiaryId, "Beneficiary ID");
        if (!beneficiaryRepository.deleteBeneficiary(beneficiaryId)) {
            throw new IllegalArgumentException("Beneficiary not found with ID: " + beneficiaryId);
        }
    }

    private void requireCustomer(int customerId) throws CustomerNotFoundException {
        validatePositiveId(customerId, "Customer ID");
        customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));
    }

    private void validatePositiveId(int id, String label) {
        if (!ValidationUtil.isPositiveId(id)) {
            throw new IllegalArgumentException(label + " must be greater than zero.");
        }
    }

    private Beneficiary validateAndBuildBeneficiary(int beneficiaryId, int customerId, String beneficiaryName,
                                                    long beneficiaryAccountNumber, String bankName, String ifscCode) {
        String validName = ValidationUtil.requireValidName(beneficiaryName);
        if (beneficiaryAccountNumber <= 0) {
            throw new IllegalArgumentException("Beneficiary account number must be positive.");
        }
        String validBankName = ValidationUtil.requireNotBlank(bankName, "Bank name");
        String validIfsc = requireValidIfsc(ifscCode);
        return new Beneficiary(
                beneficiaryId, validName, customerId, beneficiaryAccountNumber, validBankName, validIfsc);
    }

    private String requireValidIfsc(String ifscCode) {
        if (!ValidationUtil.isNotBlank(ifscCode)) {
            throw new IllegalArgumentException("IFSC code cannot be empty.");
        }
        String normalized = ifscCode.trim().toUpperCase();
        if (!IFSC_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid IFSC code. Expected format like SBIN0001234.");
        }
        return normalized;
    }

    private void ensureUniqueAccountForCustomer(int customerId, long accountNumber, Integer excludeBeneficiaryId) {
        Optional<Beneficiary> existing =
                beneficiaryRepository.findByCustomerIdAndAccountNumber(customerId, accountNumber);
        if (existing.isPresent()
                && (excludeBeneficiaryId == null || existing.get().getBeneficiaryId() != excludeBeneficiaryId)) {
            throw new IllegalArgumentException(
                    "Beneficiary account " + accountNumber + " is already saved for customer ID: " + customerId);
        }
    }
}
