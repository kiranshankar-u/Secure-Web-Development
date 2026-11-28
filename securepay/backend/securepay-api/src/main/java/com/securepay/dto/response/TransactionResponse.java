package com.securepay.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID transactionId,
        String direction,
        BigDecimal amount,
        String currency,
        String status,
        String description,
        Instant createdAt){
}