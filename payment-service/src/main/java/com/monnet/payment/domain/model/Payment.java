package com.monnet.payment.domain.model;

import com.monnet.payment.domain.models.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Payment Aggregate Root - Rich Domain Model
 * Contains business logic and invariants
 */
public class Payment {
    
    private final UUID id;
    private final String idempotencyKey;
    private final UUID clientId;
    private final BigDecimal amount;
    private final String currency;
    private PaymentStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    private Payment(UUID id, String idempotencyKey, UUID clientId, BigDecimal amount, 
                    String currency, PaymentStatus status, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.clientId = clientId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory method to create a new pending payment
     */
    public static Payment createPending(String idempotencyKey, UUID clientId, 
                                       BigDecimal amount, String currency) {
        validateBusinessRules(amount, currency);
        
        return new Payment(
            UUID.randomUUID(),
            idempotencyKey,
            clientId,
            amount,
            currency,
            PaymentStatus.PENDING,
            Instant.now(),
            null
        );
    }

    /**
     * Factory method to reconstitute payment from database
     */
    public static Payment reconstitute(UUID id, String idempotencyKey, UUID clientId,
                                      BigDecimal amount, String currency, PaymentStatus status,
                                      Instant createdAt, Instant updatedAt) {
        return new Payment(id, idempotencyKey, clientId, amount, currency, status, createdAt, updatedAt);
    }

    /**
     * Business rule: Confirm payment
     * Can only confirm if status is PENDING
     */
    public void confirm() {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Cannot confirm payment in status %s. Must be PENDING", status)
            );
        }
        this.status = PaymentStatus.SUCCESS;
        this.updatedAt = Instant.now();
    }

    /**
     * Business rule: Reject payment
     * Can only reject if status is PENDING
     */
    public void reject(String reason) {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Cannot reject payment in status %s. Must be PENDING", status)
            );
        }
        this.status = PaymentStatus.FAILED;
        this.updatedAt = Instant.now();
    }

    /**
     * Business rule: Check if payment can be processed
     */
    public boolean canBeProcessed() {
        return status == PaymentStatus.PENDING;
    }

    /**
     * Business rule: Check if payment is completed
     */
    public boolean isCompleted() {
        return status == PaymentStatus.SUCCESS || status == PaymentStatus.FAILED;
    }

    /**
     * Business rules validation
     */
    private static void validateBusinessRules(BigDecimal amount, String currency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        
        if (currency == null || currency.length() != 3) {
            throw new IllegalArgumentException("Currency must be a 3-letter ISO code");
        }
        
        // Business rule: Maximum transaction amount
        if (amount.compareTo(new BigDecimal("1000000")) > 0) {
            throw new IllegalArgumentException("Amount exceeds maximum transaction limit");
        }
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public UUID getClientId() {
        return clientId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return String.format("Payment[id=%s, amount=%s %s, status=%s]", 
                           id, amount, currency, status);
    }
}
