package com.monnet.wallet.application.usecases;

import com.monnet.common.events.PaymentEvent;
import com.monnet.wallet.domain.ports.out.WalletEventPublisherPort;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletEntity;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletRepository;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletTransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class ProcessPaymentCreatedUseCaseTest {

    private WalletRepository walletRepository;
    private WalletTransactionRepository transactionRepository;
    private WalletEventPublisherPort eventPublisherPort;
    private ProcessPaymentCreatedUseCase useCase;

    @BeforeEach
    void setUp() {
        walletRepository = Mockito.mock(WalletRepository.class);
        transactionRepository = Mockito.mock(WalletTransactionRepository.class);
        eventPublisherPort = Mockito.mock(WalletEventPublisherPort.class);
        useCase = new ProcessPaymentCreatedUseCase(walletRepository, transactionRepository, eventPublisherPort);
    }



    @Test
    void shouldRejectWhenWalletNotFound() {
        PaymentEvent event = sampleEvent(new BigDecimal("10.00"));
        Mockito.when(walletRepository.findByClientId(event.clientId()))
                .thenReturn(Mono.empty());
        Mockito.when(eventPublisherPort.publishPaymentRejected(event))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute(event))
                .verifyComplete();

        Mockito.verify(eventPublisherPort).publishPaymentRejected(event);
        Mockito.verify(transactionRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldRejectWhenInsufficientBalance() {
        PaymentEvent event = sampleEvent(new BigDecimal("1000.00"));
        WalletEntity wallet = new WalletEntity(UUID.randomUUID(), event.clientId(), new BigDecimal("100.00"), Instant.now());
        Mockito.when(walletRepository.findByClientId(event.clientId()))
                .thenReturn(Mono.just(wallet));
        Mockito.when(eventPublisherPort.publishPaymentRejected(event))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute(event))
                .verifyComplete();

        Mockito.verify(eventPublisherPort).publishPaymentRejected(event);
        Mockito.verify(transactionRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldDebitAndConfirmWhenBalanceSufficient() {
        PaymentEvent event = sampleEvent(new BigDecimal("50.00"));
        WalletEntity wallet = new WalletEntity(UUID.randomUUID(), event.clientId(), new BigDecimal("100.00"), Instant.now());
        Mockito.when(walletRepository.findByClientId(event.clientId()))
                .thenReturn(Mono.just(wallet));
        Mockito.when(walletRepository.save(Mockito.any()))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        Mockito.when(transactionRepository.save(Mockito.any()))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        Mockito.when(eventPublisherPort.publishPaymentConfirmed(event))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.execute(event))
                .verifyComplete();

        Mockito.verify(transactionRepository).save(Mockito.any());
        Mockito.verify(eventPublisherPort).publishPaymentConfirmed(event);
    }

    private PaymentEvent sampleEvent(BigDecimal amount) {
        return new PaymentEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                amount,
                "USD",
                "PENDING",
                "idem-1"
        );
    }
}
