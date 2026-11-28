package com.securepay.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class WalletResponse{
    private UUID walletId;
    private BigDecimal balance;
    private String currency;
    private String walletStatus;
    private Instant createdAt;

    public WalletResponse(UUID walletId, BigDecimal balance,
                          String currency, String walletStatus, Instant createdAt){
        this.walletId = walletId;
        this.balance = balance;
        this.currency = currency;
        this.walletStatus = walletStatus;
        this.createdAt = createdAt;
    }

    public UUID getWalletId() {
        return walletId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getCurrency() {
        return currency;
    }

    public String getWalletStatus() {
        return walletStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}