package com.monnet.payment.infrastructure.adapters.out.persistence;

import com.monnet.payment.domain.model.Payment;
import com.monnet.payment.domain.models.PaymentStatus;
import com.monnet.payment.domain.ports.out.PaymentRepositoryPort;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import java.util.UUID;

/**
 * Adapter that maps between domain Payment and database PaymentEntity
 */
@Component
public class PaymentPersistenceAdapter implements PaymentRepositoryPort {

    private final PaymentR2dbcRepository repository;

    public PaymentPersistenceAdapter(PaymentR2dbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Payment> save(Payment payment) {
        PaymentEntity entity = toEntity(payment);
        entity.markNew();
        
        return repository.save(entity)
                .map(this::toDomain);
    }

    @Override
    public Mono<Payment> findById(UUID id) {
        return repository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Mono<Payment> findByIdempotencyKey(String idempotencyKey) {
        return repository.findByIdempotencyKey(idempotencyKey)
                .map(this::toDomain);
    }

    @Override
    public Mono<Void> updateStatus(UUID paymentId, PaymentStatus status) {
        return repository.findById(paymentId)
                .flatMap(entity -> {
                    entity.setStatus(status.toString());
                    entity.setUpdatedAt(java.time.Instant.now());
                    return repository.save(entity);
                })
                .then();
    }

    /**
     * Map domain Payment to database PaymentEntity
     */
    private PaymentEntity toEntity(Payment payment) {
        return new PaymentEntity(
                payment.getId(),
                payment.getIdempotencyKey(),
                payment.getClientId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus().toString(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }

    /**
     * Map database PaymentEntity to domain Payment (reconstitution)
     */
    private Payment toDomain(PaymentEntity entity) {
        return Payment.reconstitute(
                entity.getId(),
                entity.getIdempotencyKey(),
                entity.getClientId(),
                entity.getAmount(),
                entity.getCurrency(),
                PaymentStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
