package com.monnet.payment.application.usecases;

import com.monnet.payment.application.exceptions.IdempotencyConflictException;
import com.monnet.payment.domain.model.Payment;
import com.monnet.payment.domain.ports.out.EventPublisherPort;
import com.monnet.payment.domain.ports.out.FxRatePort;
import com.monnet.payment.domain.ports.out.IdempotencyPort;
import com.monnet.payment.domain.ports.out.PaymentRepositoryPort;
import com.monnet.payment.infrastructure.adapters.in.web.dto.PaymentRequest;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class ProcessPaymentUseCaseTest {

    private IdempotencyPort idempotencyPort;
    private PaymentRepositoryPort paymentRepositoryPort;
    private FxRatePort fxRatePort;
    private EventPublisherPort eventPublisherPort;
    private ProcessPaymentUseCase useCase;

    @BeforeEach
    void setUp() {
        idempotencyPort = Mockito.mock(IdempotencyPort.class);
        paymentRepositoryPort = Mockito.mock(PaymentRepositoryPort.class);
        fxRatePort = Mockito.mock(FxRatePort.class);
        eventPublisherPort = Mockito.mock(EventPublisherPort.class);
        useCase = new ProcessPaymentUseCase(idempotencyPort, paymentRepositoryPort, fxRatePort, eventPublisherPort);
    }

    @Test
    void shouldReturnConflictWhenIdempotencyKeyExists() {
        PaymentRequest request = sampleRequest();
        Mockito.when(idempotencyPort.checkAndLock(request.idempotencyKey()))
                .thenReturn(Mono.just(false));

        StepVerifier.create(useCase.execute(request))
                .expectError(IdempotencyConflictException.class)
                .verify();

        Mockito.verify(paymentRepositoryPort, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldProcessPaymentWhenIdempotencyIsNew() {
        PaymentRequest request = sampleRequest();
        Payment mockPayment = Payment.createPending(
                request.idempotencyKey(),
                request.clientId(),
                request.amount(),
                request.currency()
        );

        Mockito.when(idempotencyPort.checkAndLock(request.idempotencyKey()))
                .thenReturn(Mono.just(true));
        Mockito.when(fxRatePort.getUsdPenRate()).thenReturn(Mono.just(3.75));
        Mockito.when(paymentRepositoryPort.save(Mockito.any(Payment.class)))
                .thenReturn(Mono.just(mockPayment));
        Mockito.when(eventPublisherPort.publishPaymentCreated(Mockito.any(Payment.class)))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute(request))
                .assertNext(result -> {
                    org.junit.jupiter.api.Assertions.assertNotNull(result.transactionId());
                })
                .verifyComplete();

        Mockito.verify(paymentRepositoryPort).save(Mockito.any(Payment.class));
        Mockito.verify(eventPublisherPort).publishPaymentCreated(Mockito.any(Payment.class));
    }

    private PaymentRequest sampleRequest() {
        return new PaymentRequest(
                "idem-123",
                new BigDecimal("100.00"),
                "USD",
                "dest-acc",
                UUID.randomUUID()
        );
    }
}

