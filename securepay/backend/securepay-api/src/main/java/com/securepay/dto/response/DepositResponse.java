package com.securepay.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record DepositResponse(
        UUID transactionId,
        UUID walletId,
        BigDecimal amount,
        String currency,
        String status,
        String description,
        BigDecimal newBalance,
        Instant createdAt
) {
}