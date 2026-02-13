package com.monnet.payment.application.usecases;

import com.monnet.common.events.PaymentEvent;
import com.monnet.payment.domain.models.PaymentStatus;
import com.monnet.payment.domain.ports.out.PaymentRepositoryPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ProcessPaymentStatusUpdateUseCase {

    private final PaymentRepositoryPort paymentRepositoryPort;

    public ProcessPaymentStatusUpdateUseCase(PaymentRepositoryPort paymentRepositoryPort) {
        this.paymentRepositoryPort = paymentRepositoryPort;
    }

    public Mono<Void> handleStatusEvent(PaymentEvent event) {
        PaymentStatus status = mapStatus(event.status());
        return paymentRepositoryPort.updateStatus(event.transactionId(), status);
    }

    private PaymentStatus mapStatus(String status) {
        return switch (status) {
            case "CONFIRMED" -> PaymentStatus.SUCCESS;
            case "REJECTED" -> PaymentStatus.FAILED;
            default -> PaymentStatus.PENDING;
        };
    }
}
