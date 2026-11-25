package com.securepay.repository;

import com.securepay.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findBySenderWallet_IdOrderByCreatedAtDesc(UUID walletId);

    List<Transaction> findByReceiverWallet_IdOrderByCreatedAtDesc(UUID walletId);
}