package com.securepay.repository;

import com.securepay.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    Optional<Wallet> findByUser_Id(UUID userId);
    Optional<Wallet> findByUser_Email(String email);
}