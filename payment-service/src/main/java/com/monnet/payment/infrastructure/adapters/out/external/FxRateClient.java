package com.monnet.payment.infrastructure.adapters.out.external;

import com.monnet.payment.domain.ports.out.FxRatePort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Adapter for consuming FX rates from external service.
 * Implements FxRatePort using WebClient for reactive HTTP calls.
 * Protected with Resilience4j Circuit Breaker and Retry patterns.
 */
@Component
public class FxRateClient implements FxRatePort {

    private static final Logger log = LoggerFactory.getLogger(FxRateClient.class);
    private static final double DEFAULT_RATE = 3.75;
    
    private final WebClient webClient;
    private final String baseUrl;

    public FxRateClient(
            @Value("${app.fx.base-url:http://localhost:8083}") String baseUrl
    ) {
        this.baseUrl = baseUrl;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    @CircuitBreaker(name = "fxRate", fallbackMethod = "fallbackGetUsdPenRate")
    @Retry(name = "fxRate")
    public Mono<Double> getUsdPenRate() {
        return webClient
                .get()
                .uri("/")
                .retrieve()
                .bodyToMono(FxRateResponse.class)
                .map(FxRateResponse::rate)
                .doOnNext(rate -> log.info("FX rate USD/PEN fetched: {}", rate))
                .doOnError(ex -> log.warn("Error fetching FX rate from {}: {}", baseUrl, ex.getMessage()))
                .timeout(java.time.Duration.ofSeconds(2));
    }

    /**
     * Fallback method when circuit breaker is open or retries exhausted.
     * Returns default rate for continuity.
     */
    public Mono<Double> fallbackGetUsdPenRate(Exception ex) {
        log.warn("FX rate service unavailable, using fallback rate: {}", DEFAULT_RATE, ex);
        return Mono.just(DEFAULT_RATE);
    }
}

