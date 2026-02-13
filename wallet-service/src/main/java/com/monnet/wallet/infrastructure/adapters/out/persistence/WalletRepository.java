package com.monnet.wallet.infrastructure.adapters.out.persistence;

import java.util.UUID;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface WalletRepository extends ReactiveCrudRepository<WalletEntity, UUID> {
    Mono<WalletEntity> findByClientId(UUID clientId);
}
