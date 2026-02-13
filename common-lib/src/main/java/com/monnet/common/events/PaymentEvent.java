package com.monnet.common.events;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Este es el evento que viaja por Kafka y orquesta la SAGA.
 */
public record PaymentEvent(
        UUID transactionId,
        UUID clientId,
        BigDecimal amount,
        String currency,
        String status,
        String idempotencyKey
) {}
