package com.shahana.banking.Repository;

import com.shahana.banking.Model.Beneficiary;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class BeneficiaryRepository {
    public static final String DEFAULT_STORAGE_PATH = "data/beneficiaries.dat";

    private final List<Beneficiary> beneficiaries;
    private final String storageFilePath;

    public BeneficiaryRepository() {
        this(DEFAULT_STORAGE_PATH);
    }

    public BeneficiaryRepository(String storageFilePath) {
        if (storageFilePath == null || storageFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Storage file path cannot be null or blank.");
        }
        this.beneficiaries = new ArrayList<>();
        this.storageFilePath = storageFilePath;
        loadFromFile();
    }

    public void addBeneficiary(Beneficiary beneficiary) {
        Objects.requireNonNull(beneficiary, "Beneficiary cannot be null.");
        if (existsById(beneficiary.getBeneficiaryId())) {
            throw new IllegalArgumentException(
                    "Beneficiary already exists with ID: " + beneficiary.getBeneficiaryId());
        }
        beneficiaries.add(copyBeneficiary(beneficiary));
        saveToFile();
    }

    public Optional<Beneficiary> findById(int beneficiaryId) {
        for (Beneficiary beneficiary : beneficiaries) {
            if (beneficiary.getBeneficiaryId() == beneficiaryId) {
                return Optional.of(copyBeneficiary(beneficiary));
            }
        }
        return Optional.empty();
    }

    public List<Beneficiary> findByCustomerId(int customerId) {
        List<Beneficiary> result = new ArrayList<>();
        for (Beneficiary beneficiary : beneficiaries) {
            if (beneficiary.getCustomerId() == customerId) {
                result.add(copyBeneficiary(beneficiary));
            }
        }
        return result;
    }

    public Optional<Beneficiary> findByCustomerIdAndAccountNumber(int customerId, long accountNumber) {
        for (Beneficiary beneficiary : beneficiaries) {
            if (beneficiary.getCustomerId() == customerId
                    && beneficiary.getBeneficiaryAccountNumber() == accountNumber) {
                return Optional.of(copyBeneficiary(beneficiary));
            }
        }
        return Optional.empty();
    }

    public boolean existsById(int beneficiaryId) {
        for (Beneficiary beneficiary : beneficiaries) {
            if (beneficiary.getBeneficiaryId() == beneficiaryId) {
                return true;
            }
        }
        return false;
    }

    public List<Beneficiary> findAll() {
        List<Beneficiary> result = new ArrayList<>(beneficiaries.size());
        for (Beneficiary beneficiary : beneficiaries) {
            result.add(copyBeneficiary(beneficiary));
        }
        return result;
    }

    public boolean updateBeneficiary(Beneficiary updatedBeneficiary) {
        Objects.requireNonNull(updatedBeneficiary, "Updated beneficiary cannot be null.");
        for (int i = 0; i < beneficiaries.size(); i++) {
            if (beneficiaries.get(i).getBeneficiaryId() == updatedBeneficiary.getBeneficiaryId()) {
                beneficiaries.set(i, copyBeneficiary(updatedBeneficiary));
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public boolean deleteBeneficiary(int beneficiaryId) {
        boolean removed = beneficiaries.removeIf(beneficiary -> beneficiary.getBeneficiaryId() == beneficiaryId);
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    public int getNextBeneficiaryId() {
        int maxId = 0;
        for (Beneficiary beneficiary : beneficiaries) {
            if (beneficiary.getBeneficiaryId() > maxId) {
                maxId = beneficiary.getBeneficiaryId();
            }
        }
        return maxId + 1;
    }

    public int count() {
        return beneficiaries.size();
    }

    private Beneficiary copyBeneficiary(Beneficiary beneficiary) {
        return new Beneficiary(
                beneficiary.getBeneficiaryId(),
                beneficiary.getBeneficiaryName(),
                beneficiary.getCustomerId(),
                beneficiary.getBeneficiaryAccountNumber(),
                beneficiary.getBankName(),
                beneficiary.getIfscCode()
        );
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
                    if (item instanceof Beneficiary) {
                        beneficiaries.add((Beneficiary) item);
                    }
                }
            }
        } catch (EOFException ignored) {
            // Treat an empty/incomplete initial file as empty storage.
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load beneficiaries from file: " + storageFilePath, e);
        }
    }

    private void saveToFile() {
        File file = new File(storageFilePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            throw new IllegalStateException("Failed to create storage directory: " + parentDir.getPath());
        }
        try (ObjectOutputStream outputStream = new ObjectOutputStream(new FileOutputStream(file))) {
            outputStream.writeObject(new ArrayList<>(beneficiaries));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to save beneficiaries to file: " + storageFilePath, e);
        }
    }
}
