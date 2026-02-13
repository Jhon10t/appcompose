package com.monnet.payment.infrastructure.adapters.out.persistence;

import com.monnet.payment.domain.models.PaymentStatus;
import com.monnet.payment.domain.ports.out.PaymentRepositoryPort;
import com.monnet.payment.infrastructure.adapters.in.web.dto.PaymentRequest;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class PaymentPersistenceAdapter implements PaymentRepositoryPort {

    private final PaymentR2dbcRepository repository;

    public PaymentPersistenceAdapter(PaymentR2dbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Void> savePayment(PaymentRequest request, UUID transactionId, PaymentStatus status) {
        PaymentEntity entity = new PaymentEntity(
                transactionId,
                request.idempotencyKey(),
                request.clientId(),
                request.amount(),
                request.currency(),
                status.name(),
                Instant.now(),
                Instant.now()
        );
            entity.markNew();
        return repository.save(entity).then();
    }

    @Override
    public Mono<Void> updateStatus(UUID transactionId, PaymentStatus status) {
        return repository.findById(transactionId)
                .flatMap(entity -> {
                    entity.setStatus(status.name());
                    entity.setUpdatedAt(Instant.now());
                    return repository.save(entity);
                })
                .then();
    }
}
