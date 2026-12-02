package com.securepay.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LedgerEntryResponse(
        UUID entryId,
        UUID transactionId,
        String entryType,
        BigDecimal amount,
        Instant createdAt,
        BigDecimal balanceAfter
){

}