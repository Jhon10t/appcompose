package com.monnet.payment.domain.ports.out;

import reactor.core.publisher.Mono;

/**
 * Port for fetching FX rates from external service.
 * Adapter pattern: allows payment service to consume external FX rate data.
 */
public interface FxRatePort {
    Mono<Double> getUsdPenRate();
}
