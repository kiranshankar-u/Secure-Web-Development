package com.securepay.repository;

import com.securepay.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.List;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {
    List<LedgerEntry> findByTransaction_Id(UUID transactionId);

    List<LedgerEntry> findByWallet_IdOrderByCreatedAtDesc(UUID walletId);
}