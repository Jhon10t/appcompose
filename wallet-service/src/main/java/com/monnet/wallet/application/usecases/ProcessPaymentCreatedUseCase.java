package com.monnet.wallet.application.usecases;

import com.monnet.common.events.PaymentEvent;
import com.monnet.wallet.domain.model.Wallet;
import com.monnet.wallet.domain.model.InsufficientBalanceException;
import com.monnet.wallet.domain.models.WalletTransactionType;
import com.monnet.wallet.domain.ports.out.WalletEventPublisherPort;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletEntity;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletRepository;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletTransactionEntity;
import com.monnet.wallet.infrastructure.adapters.out.persistence.WalletTransactionRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Use case for processing payment.created events
 * Simplified: Removed consumer-side idempotency (Kafka already guarantees delivery)
 */
@Service
public class ProcessPaymentCreatedUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessPaymentCreatedUseCase.class);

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
        log.info("Processing payment.created event: transactionId={}", event.transactionId());

        return walletRepository.findByClientId(event.clientId())
                .flatMap(walletEntity -> processDebit(walletEntity, event))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Wallet not found for client: {}", event.clientId());
                    return eventPublisherPort.publishPaymentRejected(event);
                }));
    }

    private Mono<Void> processDebit(WalletEntity walletEntity, PaymentEvent event) {
        // Reconstitute domain Wallet from entity
        Wallet wallet = Wallet.reconstitute(
                walletEntity.getId(),
                walletEntity.getClientId(),
                walletEntity.getBalance(),
                walletEntity.getLastUpdate()
        );

        try {
            // Use domain logic to debit (with business rules validation)
            wallet.debit(event.amount());
            log.info("Payment processed: transactionId={}, newBalance={}", 
                    event.transactionId(), wallet.getBalance());

            // Update entity from domain
            walletEntity.setBalance(wallet.getBalance());
            walletEntity.setLastUpdate(wallet.getLastUpdate());

            // Create transaction record
            WalletTransactionEntity tx = new WalletTransactionEntity(
                    UUID.randomUUID(),
                    wallet.getId(),
                    event.transactionId(),
                    event.amount(),
                    WalletTransactionType.DEBIT.name(),
                    Instant.now()
            );
            tx.markNew();

            // Save and publish confirmation
            return walletRepository.save(walletEntity)
                    .then(transactionRepository.save(tx))
                    .then(eventPublisherPort.publishPaymentConfirmed(event))
                    .doOnSuccess(v -> log.info("Payment confirmed: transactionId={}", event.transactionId()));

        } catch (InsufficientBalanceException ex) {
            log.warn("Insufficient balance for payment: transactionId={}, error={}", 
                    event.transactionId(), ex.getMessage());
            return eventPublisherPort.publishPaymentRejected(event);
        }
    }
}
