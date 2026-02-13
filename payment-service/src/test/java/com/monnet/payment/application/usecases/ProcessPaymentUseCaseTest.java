package com.monnet.payment.application.usecases;

import com.monnet.payment.domain.models.PaymentStatus;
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
    private EventPublisherPort eventPublisherPort;
    private PaymentRepositoryPort paymentRepositoryPort;
        private FxRatePort fxRatePort;
    private ProcessPaymentUseCase useCase;

    @BeforeEach
    void setUp() {
        idempotencyPort = Mockito.mock(IdempotencyPort.class);
        eventPublisherPort = Mockito.mock(EventPublisherPort.class);
        paymentRepositoryPort = Mockito.mock(PaymentRepositoryPort.class);
                fxRatePort = Mockito.mock(FxRatePort.class);
                useCase = new ProcessPaymentUseCase(idempotencyPort, eventPublisherPort, paymentRepositoryPort, fxRatePort);
    }

    @Test
    void shouldReturnConflictWhenIdempotencyKeyExists() {
        PaymentRequest request = sampleRequest();
        Mockito.when(idempotencyPort.checkAndLock(request.idempotencyKey()))
                .thenReturn(Mono.just(false));
        Mockito.when(fxRatePort.getUsdPenRate()).thenReturn(Mono.just(3.75));

        StepVerifier.create(useCase.execute(request))
                .expectError(IdempotencyConflictException.class)
                .verify();

        Mockito.verify(eventPublisherPort, Mockito.never())
                .publishPaymentCreated(Mockito.any(), Mockito.any());
        Mockito.verify(paymentRepositoryPort, Mockito.never())
                .savePayment(Mockito.any(), Mockito.any(), Mockito.any());
    }

    @Test
    void shouldPersistAndPublishWhenIdempotencyIsNew() {
        PaymentRequest request = sampleRequest();
        Mockito.when(idempotencyPort.checkAndLock(request.idempotencyKey()))
                .thenReturn(Mono.just(true));
        Mockito.when(fxRatePort.getUsdPenRate()).thenReturn(Mono.just(3.75));
        Mockito.when(paymentRepositoryPort.savePayment(Mockito.eq(request), Mockito.any(UUID.class), Mockito.eq(PaymentStatus.PENDING)))
                .thenReturn(Mono.empty());
        Mockito.when(eventPublisherPort.publishPaymentCreated(Mockito.eq(request), Mockito.any(UUID.class)))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute(request))
                .assertNext(result -> {
                    org.junit.jupiter.api.Assertions.assertNotNull(result.transactionId());
                })
                .verifyComplete();

        Mockito.verify(paymentRepositoryPort).savePayment(Mockito.eq(request), Mockito.any(UUID.class), Mockito.eq(PaymentStatus.PENDING));
        Mockito.verify(eventPublisherPort).publishPaymentCreated(Mockito.eq(request), Mockito.any(UUID.class));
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
