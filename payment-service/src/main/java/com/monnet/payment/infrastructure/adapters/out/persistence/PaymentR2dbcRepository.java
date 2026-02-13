package com.monnet.payment.infrastructure.adapters.out.persistence;

import java.util.UUID;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface PaymentR2dbcRepository extends ReactiveCrudRepository<PaymentEntity, UUID> {
}
