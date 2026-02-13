package com.monnet.payment.infrastructure.adapters.out.external;

/**
 * DTO for FX rate response from external service.
 */
public record FxRateResponse(String pair, Double rate, String timestamp) {}
