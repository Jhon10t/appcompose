package com.monnet.wallet.infrastructure.adapters.out.persistence;

import java.util.UUID;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface WalletTransactionRepository extends ReactiveCrudRepository<WalletTransactionEntity, UUID> {
}
