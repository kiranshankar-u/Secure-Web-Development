package com.securepay.service;

import com.securepay.dto.request.PaymentRequest;
import com.securepay.dto.response.PaymentResponse;
import com.securepay.entity.LedgerEntry;
import com.securepay.entity.EntryType;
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
//import java.util.regex.Pattern;

@Service
public class PaymentService{
//    private static final Pattern KEY_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{8,64}$");

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public PaymentService(WalletRepository walletRepository,
                          TransactionRepository transactionRepository,
                          LedgerEntryRepository ledgerEntryRepository){
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public PaymentResponse pay(String authenticatedEmail, UUID idempotencyKey, PaymentRequest request){
        if(idempotencyKey == null ){
            throw new InvalidPaymentException("Invalid Idempotency-Key header.");
        }

        UUID senderId = walletRepository
                .findWalletIdByUserEmail(
                        authenticatedEmail.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found."));

        UUID receiverId = request.receiverWalletId();

        if(senderId.equals(receiverId)){
            throw new InvalidPaymentException("You cannot pay your own wallet.");
        }

        BigDecimal amount = request.amount().setScale(2, RoundingMode.UNNECESSARY);

        UUID firstId = senderId.compareTo(receiverId) < 0 ? senderId: receiverId;
        UUID secondId = firstId.equals(senderId) ? receiverId : senderId;
        Wallet first = lock(firstId);
        Wallet second = lock(secondId);
        Wallet sender = first.getId().equals(senderId)? first:second;
        Wallet receiver = first.getId().equals(senderId) ? second:first;

        Optional<Transaction> existing = transactionRepository.findBySenderWallet_IdAndIdempotencyKey(senderId, idempotencyKey);
        if(existing.isPresent()){
            Transaction t = existing.get();
            boolean same = t.getReceiverWallet().getId().equals(receiverId)
                    && t.getAmount().compareTo(amount) == 0;

            if(!same){
                throw new IdempotencyConflictException();
            }
            return toResponse(t);
        }
        if(sender.getWalletStatus() != WalletStatus.ACTIVE || receiver.getWalletStatus() != WalletStatus.ACTIVE){
            throw new InvalidPaymentException("Payment cannot be completed");
        }
        if(!sender.getCurrency().equals(receiver.getCurrency())){
            throw new InvalidPaymentException("Payment cannot be completed");
        }
        if(sender.getBalance().compareTo(amount) < 0){
            throw new InsufficientFundsException();
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        Transaction tx = new Transaction();
        tx.setSenderWallet(sender);
        tx.setReceiverWallet(receiver);
        tx.setAmount(amount);
        tx.setCurrency(sender.getCurrency());
        tx.setTransactionStatus(TransactionStatus.COMPLETED);
        tx.setTransactionType(TransactionType.PAYMENT);
        tx.setIdempotencyKey(idempotencyKey);
        String description = request.description() == null ? null : request.description().trim();
        tx.setDescription(description == null || description.isEmpty() ? null : description);
        tx= transactionRepository.save(tx);

        ledgerEntryRepository.save(entry(tx,sender, EntryType.DEBIT, amount));
        ledgerEntryRepository.save(entry(tx,receiver,EntryType.CREDIT, amount));

        return toResponse(tx);
    }

    private Wallet lock(UUID walletId){
        return walletRepository.findByIdForUpdate(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found."));
    }

    private LedgerEntry entry(Transaction tx, Wallet wallet, EntryType type, BigDecimal amount){
        LedgerEntry e = new LedgerEntry();
        e.setTransaction(tx);
        e.setWallet(wallet);
        e.setEntryType(type);
        e.setAmount(amount);
        e.setCurrency(wallet.getCurrency());
        e.setBalanceAfter(wallet.getBalance());
        return e;
    }

    private PaymentResponse toResponse(Transaction t){
        return new PaymentResponse(
                t.getId(),
                t.getSenderWallet().getId(),
                t.getReceiverWallet().getId(),
                t.getAmount(),
                t.getCurrency(),
                t.getTransactionStatus().name(),
                t.getDescription(),
                t.getCreatedAt());
    }
}




