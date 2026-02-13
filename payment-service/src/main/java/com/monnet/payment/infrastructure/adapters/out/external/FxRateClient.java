package com.monnet.payment.infrastructure.adapters.out.external;

import com.monnet.payment.domain.ports.out.FxRatePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class FxRateClient implements FxRatePort {

    private final WebClient webClient;

    public FxRateClient(@Value("${app.fx.base-url}") String baseUrl) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public Mono<Double> getUsdPenRate() {
        return webClient.get()
                .retrieve()
                .bodyToMono(FxRateResponse.class)
                .map(FxRateResponse::rate);
    }
}
