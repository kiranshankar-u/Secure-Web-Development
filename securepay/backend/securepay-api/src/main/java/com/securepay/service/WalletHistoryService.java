package com.securepay.service;

import com.securepay.dto.response.LedgerEntryResponse;
import com.securepay.dto.response.PageResponse;
import com.securepay.dto.response.TransactionResponse;
import com.securepay.entity.LedgerEntry;
import com.securepay.entity.Transaction;
import com.securepay.entity.TransactionType;
import com.securepay.entity.Wallet;
import com.securepay.exception.ResourceNotFoundException;
import com.securepay.repository.LedgerEntryRepository;
import com.securepay.repository.TransactionRepository;
import com.securepay.repository.WalletRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class WalletHistoryService{
    private static final int MAX_PAGE_SIZE=100;

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public WalletHistoryService(WalletRepository walletRepository,
                                TransactionRepository transactionRepository,
                                LedgerEntryRepository ledgerEntryRepository){
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> getMyTransactions(String authenticatedEmail, int page, int size){
        UUID walletId=findMyWallet(authenticatedEmail).getId();
        Page<Transaction> result = transactionRepository.findByWalletId(walletId, pageable(page,size));
        return toPage(result.map(t -> new TransactionResponse(
                t.getId(),
                t.getTransactionType() == TransactionType.DEPOSIT
                        ? "TOP_UP"
                        : t.getSenderWallet().getId().equals(walletId)
                        ? "SENT"
                        : "RECEIVED",
                t.getAmount(),
                t.getCurrency(),
                t.getTransactionStatus().name(),
                t.getDescription(),
                t.getCreatedAt()
        )));
    }

    @Transactional(readOnly = true)
    public PageResponse<LedgerEntryResponse> getMyLedger(String authenticatedEmail, int page, int size){
        UUID walletId = findMyWallet(authenticatedEmail).getId();

        Page<LedgerEntry> result = ledgerEntryRepository.findByWallet_Id(walletId, pageable(page, size));

        return toPage(result.map(e -> new LedgerEntryResponse(
                e.getId(),
                e.getTransaction().getId(),
                e.getEntryType().name(),
                e.getAmount(),
                e.getCreatedAt(),
                e.getBalanceAfter())));
    }

    private Wallet findMyWallet(String authenticatedEmail){
        return walletRepository.findByUser_Email(authenticatedEmail.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found."));
    }

    private Pageable pageable(int page, int size){
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private <T> PageResponse<T> toPage(Page<T> p){
        return new PageResponse<>(p.getContent(),p.getNumber(), p.getSize(),p.getTotalElements(), p.getTotalPages());
    }
}
