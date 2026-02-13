package com.monnet.payment.infrastructure.adapters.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public record PaymentRequest(
        @NotBlank(message = "Idempotency key is required")
        String idempotencyKey,

        @Positive(message = "Amount must be greater than zero")
        BigDecimal amount,

        @NotBlank(message = "Currency is required")
        @Size(min = 3, max = 3)
        String currency,

        @NotBlank(message = "Destination account is required")
        String destinationAccount,

        @NotNull(message = "Client ID is required")
        UUID clientId
) {}
