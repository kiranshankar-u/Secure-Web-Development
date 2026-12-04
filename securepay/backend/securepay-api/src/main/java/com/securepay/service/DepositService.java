
package com.securepay.service;

import com.securepay.dto.request.DepositRequest;
import com.securepay.dto.response.DepositResponse;
import com.securepay.entity.EntryType;
import com.securepay.entity.LedgerEntry;
import com.securepay.entity.Transaction;
import com.securepay.entity.TransactionStatus;
import com.securepay.entity.TransactionType;
import com.securepay.entity.Wallet;
import com.securepay.entity.WalletStatus;
import com.securepay.exception.ResourceNotFoundException;
import com.securepay.repository.LedgerEntryRepository;
import com.securepay.repository.TransactionRepository;
import com.securepay.repository.WalletRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class DepositService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public DepositService(
            WalletRepository walletRepository,
            TransactionRepository transactionRepository,
            LedgerEntryRepository ledgerEntryRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public DepositResponse deposit(
            String authenticatedEmail,
            UUID idempotencyKey,
            DepositRequest request) {

        if (idempotencyKey == null) {
            throw new InvalidPaymentException("Invalid Idempotency-Key header.");
        }

        UUID walletId = walletRepository
                .findWalletIdByUserEmail(
                        authenticatedEmail.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                        new ResourceNotFoundException("Wallet not found."));

        Wallet wallet = walletRepository.findByIdForUpdate(walletId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Wallet not found."));

        if (request == null || request.amount() == null) {
            throw new InvalidPaymentException("Deposit amount is required.");
        }

        BigDecimal amount = request.amount().setScale(2, RoundingMode.UNNECESSARY);

        try {
            amount = request.amount().setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new InvalidPaymentException(
                    "Deposit amount cannot have more than two decimal places.");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0
                || amount.compareTo(new BigDecimal("10000.00")) > 0) {
            throw new InvalidPaymentException(
                    "Deposit amount must be between 0.01 and 10000.00.");
        }

        Optional<Transaction> existing =
                transactionRepository.findByIdempotencyKey(idempotencyKey);

        if (existing.isPresent()) {
            Transaction transaction = existing.get();

            boolean sameRequest =
                    transaction.getTransactionType() == TransactionType.DEPOSIT
                            && transaction.getReceiverWallet().getId().equals(walletId)
                            && transaction.getAmount().compareTo(amount) == 0
                            && java.util.Objects.equals(
                            transaction.getDescription(),
                            normalizeDescription(request.description()));

            if (!sameRequest) {
                throw new IdempotencyConflictException();
            }

            LedgerEntry originalEntry = ledgerEntryRepository
                    .findByTransaction_IdAndWallet_Id(transaction.getId(), walletId)
                    .orElseThrow(() -> new IllegalStateException(
                            "Deposit ledger entry not found."));

            return toResponse(transaction, originalEntry.getBalanceAfter());
        }

        if (wallet.getWalletStatus() != WalletStatus.ACTIVE) {
            throw new InvalidPaymentException(
                    "Wallet is not active. Deposit cannot be completed.");
        }

        BigDecimal newBalance = wallet.getBalance().add(amount);

        wallet.setBalance(newBalance);

        Transaction tx = new Transaction();
        tx.setSenderWallet(null);
        tx.setReceiverWallet(wallet);
        tx.setAmount(amount);
        tx.setCurrency(wallet.getCurrency());
        tx.setTransactionStatus(TransactionStatus.COMPLETED);
        tx.setTransactionType(TransactionType.DEPOSIT);
        tx.setIdempotencyKey(idempotencyKey);
        tx.setDescription(normalizeDescription(request.description()));

        tx = transactionRepository.save(tx);

        LedgerEntry le = new LedgerEntry();
        le.setTransaction(tx);
        le.setWallet(wallet);
        le.setEntryType(EntryType.CREDIT);
        le.setAmount(amount);
        le.setCurrency(wallet.getCurrency());
        le.setBalanceAfter(newBalance);

        ledgerEntryRepository.save(le);

        return toResponse(tx, newBalance);
    }

    private String normalizeDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            return "Demo wallet top-up";
        }
        return description.trim();
    }

    private DepositResponse toResponse(
            Transaction transaction,
            BigDecimal newBalance) {

        return new DepositResponse(
                transaction.getId(),
                transaction.getReceiverWallet().getId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getTransactionStatus().name(),
                transaction.getDescription(),
                newBalance,
                transaction.getCreatedAt());
    }
}
