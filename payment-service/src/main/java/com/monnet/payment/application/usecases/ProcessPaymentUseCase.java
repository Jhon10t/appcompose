package com.monnet.payment.application.usecases;

import com.monnet.payment.application.exceptions.IdempotencyConflictException;
import com.monnet.payment.domain.model.Payment;
import com.monnet.payment.domain.ports.out.EventPublisherPort;
import com.monnet.payment.domain.ports.out.FxRatePort;
import com.monnet.payment.domain.ports.out.IdempotencyPort;
import com.monnet.payment.domain.ports.out.PaymentRepositoryPort;
import com.monnet.payment.infrastructure.adapters.in.web.dto.PaymentRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Use case for processing payment requests
 * Uses EventPublisherPort abstraction for better hexagonal architecture
 */
@Service
public class ProcessPaymentUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessPaymentUseCase.class);

    private final IdempotencyPort idempotencyPort;
    private final PaymentRepositoryPort paymentRepositoryPort;
    private final FxRatePort fxRatePort;
    private final EventPublisherPort eventPublisherPort;

    public ProcessPaymentUseCase(
            IdempotencyPort idempotencyPort,
            PaymentRepositoryPort paymentRepositoryPort,
            FxRatePort fxRatePort,
            EventPublisherPort eventPublisherPort
    ) {
        this.idempotencyPort = idempotencyPort;
        this.paymentRepositoryPort = paymentRepositoryPort;
        this.fxRatePort = fxRatePort;
        this.eventPublisherPort = eventPublisherPort;
    }

    public Mono<PaymentResult> execute(PaymentRequest request) {
        log.info("Processing payment for client={}, amount={}", request.clientId(), request.amount());

        // Step 1: Check idempotency
        return idempotencyPort.checkAndLock(request.idempotencyKey())
                .flatMap(isNew -> {
                    if (!isNew) {
                        return Mono.error(new IdempotencyConflictException("Transaction already in progress"));
                    }

                    // Step 2: Create domain Payment (with business rules)
                    Payment payment = Payment.createPending(
                            request.idempotencyKey(),
                            request.clientId(),
                            request.amount(),
                            request.currency()
                    );

                    // Step 3: Get FX rate (demonstrates Circuit Breaker + Retry patterns)
                    // NOTE: Rate retrieved for demo purposes - in production would be used for currency conversion
                    return fxRatePort.getUsdPenRate()
                            .doOnNext(rate -> log.info("FX rate USD/PEN={} retrieved (resilience demo)", rate))
                            // Step 4: Save payment
                            .then(paymentRepositoryPort.save(payment))
                            .flatMap(savedPayment -> {
                                // Step 5: Publish event via port (maintains hexagonal architecture)
                                return eventPublisherPort.publishPaymentCreated(savedPayment)
                                        .thenReturn(new PaymentResult(savedPayment.getId()));
                            });
                })
                .doOnError(ex -> log.error("Payment processing failed", ex));
    }
}
