package com.securepay.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentRequest(
        @NotNull
        UUID receiverWalletId,

        @NotNull
        @DecimalMin(value="0.00", inclusive = false)
        @DecimalMax(value = "10000.00")
        @Digits(integer=8, fraction=2)
        BigDecimal amount,

        @Size(max=255)
        String description
){

}