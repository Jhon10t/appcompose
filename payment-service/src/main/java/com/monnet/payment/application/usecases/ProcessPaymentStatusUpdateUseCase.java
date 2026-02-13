package com.monnet.payment.application.usecases;

import com.monnet.common.events.PaymentEvent;
import com.monnet.payment.domain.models.PaymentStatus;
import com.monnet.payment.domain.ports.out.PaymentRepositoryPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Use case for updating payment status based on wallet confirmation/rejection
 */
@Service
public class ProcessPaymentStatusUpdateUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessPaymentStatusUpdateUseCase.class);
    private final PaymentRepositoryPort paymentRepositoryPort;

    public ProcessPaymentStatusUpdateUseCase(PaymentRepositoryPort paymentRepositoryPort) {
        this.paymentRepositoryPort = paymentRepositoryPort;
    }

    public Mono<Void> handleStatusEvent(PaymentEvent event) {
        PaymentStatus newStatus = "CONFIRMED".equals(event.status()) 
            ? PaymentStatus.SUCCESS 
            : PaymentStatus.FAILED;
        
        return paymentRepositoryPort.updateStatus(event.transactionId(), newStatus)
                .doOnSuccess(v -> {
                    if (PaymentStatus.SUCCESS.equals(newStatus)) {
                        log.info("Payment confirmed: transactionId={}", event.transactionId());
                    } else {
                        log.info("Payment rejected: transactionId={}", event.transactionId());
                    }
                })
                .doOnError(ex -> log.error("Failed to update payment status for transactionId={}", 
                                          event.transactionId(), ex));
    }
}
