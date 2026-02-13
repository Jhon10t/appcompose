package com.monnet.payment.domain.ports.out;

import com.monnet.payment.infrastructure.adapters.in.web.dto.PaymentRequest;
import java.util.UUID;
import reactor.core.publisher.Mono;

public interface EventPublisherPort {
    Mono<Void> publishPaymentCreated(PaymentRequest request, UUID transactionId);
}
