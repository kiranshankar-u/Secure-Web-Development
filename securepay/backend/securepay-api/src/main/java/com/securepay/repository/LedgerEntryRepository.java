package com.securepay.repository;

import com.securepay.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import java.util.List;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {
    List<LedgerEntry> findByTransaction_Id(UUID transactionId);
    Page<LedgerEntry> findByWallet_Id(UUID walletId, Pageable pageable);
    List<LedgerEntry> findByWallet_IdOrderByCreatedAtDesc(UUID walletId);
}