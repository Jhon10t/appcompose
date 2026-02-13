package com.monnet.payment.infrastructure.adapters.in.web.dto;

import java.util.UUID;

public record PaymentResponse(
        UUID transactionId,
        String status,
        String message
) {}
