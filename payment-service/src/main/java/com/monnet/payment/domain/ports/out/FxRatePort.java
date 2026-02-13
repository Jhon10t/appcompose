package com.monnet.payment.domain.ports.out;

import reactor.core.publisher.Mono;

public interface FxRatePort {
    Mono<Double> getUsdPenRate();
}
