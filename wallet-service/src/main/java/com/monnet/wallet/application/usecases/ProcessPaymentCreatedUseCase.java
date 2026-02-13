package com.monnet.wallet.application.usecases;

import com.monnet.common.events.PaymentEvent;
import com.monnet.wallet.domain.models.WalletTransactionType;
import com.monnet.wallet.domain.ports.out.WalletEventPublisherPort;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletEntity;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletRepository;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletTransactionEntity;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletTransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ProcessPaymentCreatedUseCase {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final WalletEventPublisherPort eventPublisherPort;

    public ProcessPaymentCreatedUseCase(
            WalletRepository walletRepository,
            WalletTransactionRepository transactionRepository,
            WalletEventPublisherPort eventPublisherPort
    ) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.eventPublisherPort = eventPublisherPort;
    }

    public Mono<Void> execute(PaymentEvent event) {
        return walletRepository.findByClientId(event.clientId())
            .flatMap(wallet -> handleDebit(wallet, event).thenReturn(true))
            .defaultIfEmpty(false)
            .flatMap(foundAndHandled -> foundAndHandled
                ? Mono.empty()
                : eventPublisherPort.publishPaymentRejected(event));
    }

    private Mono<Void> handleDebit(WalletEntity wallet, PaymentEvent event) {
        BigDecimal newBalance = wallet.getBalance().subtract(event.amount());
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            return eventPublisherPort.publishPaymentRejected(event);
        }

        wallet.setBalance(newBalance);
        wallet.setLastUpdate(Instant.now());

        WalletTransactionEntity tx = new WalletTransactionEntity(
                UUID.randomUUID(),
                wallet.getId(),
                event.transactionId(),
                event.amount(),
                WalletTransactionType.DEBIT.name(),
                Instant.now()
        );
        tx.markNew();

        return walletRepository.save(wallet)
                .then(transactionRepository.save(tx))
                .then(eventPublisherPort.publishPaymentConfirmed(event));
    }
}
