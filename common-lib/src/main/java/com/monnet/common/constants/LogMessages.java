package com.monnet.common.constants;

/**
 * Log message templates for structured logging.
 * Using key=value format for ELK/DataDog parsing.
 */
public final class LogMessages {
    
    private LogMessages() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    
    // Payment events
    public static final String PAYMENT_STARTED = "event=payment_started clientId={} transactionId={}";
    public static final String PAYMENT_CREATED = "event=payment_created transactionId={} status=PENDING amount={}";
    public static final String PAYMENT_CONFIRMED = "event=payment_confirmed transactionId={} status=SUCCESS";
    public static final String PAYMENT_REJECTED = "event=payment_rejected transactionId={} status=FAILED reason={}";
    public static final String PAYMENT_FAILED = "event=payment_failed transactionId={} error={}";
    
    // Wallet events
    public static final String WALLET_DEBITED = "event=wallet_debited clientId={} amount={} balance={}";
    public static final String WALLET_INSUFFICIENT = "event=wallet_insufficient clientId={} required={} available={}";
    
    // Notification events
    public static final String WEBHOOK_SENT = "event=webhook_sent transactionId={} clientId={}";
    public static final String WEBHOOK_FAILED = "event=webhook_failed transactionId={} statusCode={} error={}";
    
    // Idempotency events
    public static final String IDEMPOTENCY_CONFLICT = "event=idempotency_conflict idempotencyKey={}";
    public static final String IDEMPOTENCY_LOCKED = "event=idempotency_locked idempotencyKey={}";
}
