package com.securepay.repository;

import com.securepay.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findBySenderWallet_IdOrderByCreatedAtDesc(UUID walletId);
    List<Transaction> findByReceiverWallet_IdOrderByCreatedAtDesc(UUID walletId);
    Optional<Transaction> findBySenderWallet_IdAndIdempotencyKey(UUID senderWalletId, UUID idempotencyKey);
    @Query("""
    SELECT t FROM Transaction t
    WHERE t.senderWallet.id = :walletId
       OR t.receiverWallet.id = :walletId
    """)
    Page<Transaction> findByWalletId(
            @Param("walletId") UUID walletId,
            Pageable pageable
    );
}