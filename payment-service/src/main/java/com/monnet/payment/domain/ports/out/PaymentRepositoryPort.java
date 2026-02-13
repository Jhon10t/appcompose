package com.monnet.payment.domain.ports.out;

import com.monnet.payment.domain.model.Payment;
import com.monnet.payment.domain.models.PaymentStatus;
import reactor.core.publisher.Mono;
import java.util.UUID;

/**
 * Port for payment persistence operations
 */
public interface PaymentRepositoryPort {
    
    Mono<Payment> save(Payment payment);
    
    Mono<Payment> findById(UUID id);
    
    Mono<Payment> findByIdempotencyKey(String idempotencyKey);
    
    /**
     * Update payment status (for saga choreography pattern)
     * Called when wallet confirms or rejects payment
     */
    Mono<Void> updateStatus(UUID paymentId, PaymentStatus status);
}
