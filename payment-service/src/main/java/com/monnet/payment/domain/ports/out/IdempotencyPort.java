package com.monnet.payment.domain.ports.out;

import reactor.core.publisher.Mono;

public interface IdempotencyPort {
    Mono<Boolean> checkAndLock(String idempotencyKey);
}
