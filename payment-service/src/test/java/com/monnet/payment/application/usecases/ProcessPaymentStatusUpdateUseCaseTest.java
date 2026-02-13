package com.monnet.payment.application.usecases;

import com.monnet.common.events.PaymentEvent;
import com.monnet.payment.domain.models.PaymentStatus;
import com.monnet.payment.domain.ports.out.PaymentRepositoryPort;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class ProcessPaymentStatusUpdateUseCaseTest {

    private PaymentRepositoryPort paymentRepositoryPort;
    private ProcessPaymentStatusUpdateUseCase useCase;

    @BeforeEach
    void setUp() {
        paymentRepositoryPort = Mockito.mock(PaymentRepositoryPort.class);
        useCase = new ProcessPaymentStatusUpdateUseCase(paymentRepositoryPort);
    }

    @Test
    void shouldMapConfirmedToSuccess() {
        PaymentEvent event = new PaymentEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("10.00"),
                "USD",
                "CONFIRMED",
                "idem-1"
        );

        Mockito.when(paymentRepositoryPort.updateStatus(event.transactionId(), PaymentStatus.SUCCESS))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.handleStatusEvent(event))
                .verifyComplete();

        Mockito.verify(paymentRepositoryPort).updateStatus(event.transactionId(), PaymentStatus.SUCCESS);
    }

    @Test
    void shouldMapRejectedToFailed() {
        PaymentEvent event = new PaymentEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("10.00"),
                "USD",
                "REJECTED",
                "idem-2"
        );

        Mockito.when(paymentRepositoryPort.updateStatus(event.transactionId(), PaymentStatus.FAILED))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.handleStatusEvent(event))
                .verifyComplete();

        Mockito.verify(paymentRepositoryPort).updateStatus(event.transactionId(), PaymentStatus.FAILED);
    }
}
