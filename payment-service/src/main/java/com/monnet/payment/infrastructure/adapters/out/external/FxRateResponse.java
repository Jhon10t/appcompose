package com.monnet.payment.infrastructure.adapters.out.external;

public record FxRateResponse(
        String pair,
        double rate,
        String timestamp
) {}
