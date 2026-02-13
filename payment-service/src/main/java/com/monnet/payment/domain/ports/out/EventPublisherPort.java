package com.monnet.payment.domain.ports.out;

import com.monnet.payment.domain.model.Payment;
import reactor.core.publisher.Mono;

/**
 * Port for publishing domain events
 * Abstracts Kafka implementation details from use cases
 */
public interface EventPublisherPort {
    Mono<Void> publishPaymentCreated(Payment payment);
}
