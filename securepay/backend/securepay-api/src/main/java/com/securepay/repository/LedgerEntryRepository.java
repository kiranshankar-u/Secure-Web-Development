package com.securepay.repository;

import com.securepay.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {
    List<LedgerEntry> findByTransaction_Id(UUID transactionId);
    Page<LedgerEntry> findByWallet_Id(UUID walletId, Pageable pageable);
    List<LedgerEntry> findByWallet_IdOrderByCreatedAtDesc(UUID walletId);
    Optional<LedgerEntry> findByTransaction_IdAndWallet_Id(
            UUID transactionId,
            UUID walletId
    );
}