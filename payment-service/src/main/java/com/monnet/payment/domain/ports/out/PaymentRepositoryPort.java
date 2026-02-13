package com.monnet.payment.domain.ports.out;

import com.monnet.payment.domain.models.PaymentStatus;
import com.monnet.payment.infrastructure.adapters.in.web.dto.PaymentRequest;
import java.util.UUID;
import reactor.core.publisher.Mono;

public interface PaymentRepositoryPort {
    Mono<Void> savePayment(PaymentRequest request, UUID transactionId, PaymentStatus status);
    Mono<Void> updateStatus(UUID transactionId, PaymentStatus status);
}
