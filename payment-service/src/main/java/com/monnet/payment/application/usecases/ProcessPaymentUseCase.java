package com.monnet.payment.application.usecases;

import com.monnet.payment.domain.models.PaymentStatus;
import com.monnet.payment.domain.ports.out.EventPublisherPort;
import com.monnet.payment.domain.ports.out.FxRatePort;
import com.monnet.payment.domain.ports.out.IdempotencyPort;
import com.monnet.payment.domain.ports.out.PaymentRepositoryPort;
import com.monnet.payment.infrastructure.adapters.in.web.dto.PaymentRequest;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ProcessPaymentUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessPaymentUseCase.class);

    private final IdempotencyPort idempotencyPort;
    private final EventPublisherPort eventPublisherPort;
    private final PaymentRepositoryPort paymentRepositoryPort;
    private final FxRatePort fxRatePort;

    public ProcessPaymentUseCase(
            IdempotencyPort idempotencyPort,
            EventPublisherPort eventPublisherPort,
            PaymentRepositoryPort paymentRepositoryPort,
            FxRatePort fxRatePort
    ) {
        this.idempotencyPort = idempotencyPort;
        this.eventPublisherPort = eventPublisherPort;
        this.paymentRepositoryPort = paymentRepositoryPort;
        this.fxRatePort = fxRatePort;
    }

    public Mono<PaymentResult> execute(PaymentRequest request) {
        return idempotencyPort.checkAndLock(request.idempotencyKey())
                .flatMap(isNew -> {
                    if (!isNew) {
                        return Mono.error(new IdempotencyConflictException("Transaction already in progress"));
                    }

                    UUID transactionId = UUID.randomUUID();

                        return fxRatePort.getUsdPenRate()
                                .doOnNext(rate -> log.info("FX rate USD/PEN={}", rate))
                                .onErrorResume(ex -> {
                                    log.warn("FX rate unavailable, continuing without rate", ex);
                                    return Mono.empty();
                                })
                                .then(paymentRepositoryPort.savePayment(request, transactionId, PaymentStatus.PENDING))
                                .then(eventPublisherPort.publishPaymentCreated(request, transactionId))
                                .thenReturn(new PaymentResult(transactionId));
                });
    }
}
