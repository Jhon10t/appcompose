package com.monnet.payment.infrastructure.adapters.in.web;

import com.monnet.payment.application.usecases.ProcessPaymentUseCase;
import com.monnet.payment.infrastructure.adapters.in.web.dto.PaymentRequest;
import com.monnet.payment.infrastructure.adapters.in.web.dto.PaymentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Payments", description = "Endpoints para la orquestación de pagos regionales")
public class PaymentController {

    private final ProcessPaymentUseCase processPaymentUseCase;

    public PaymentController(ProcessPaymentUseCase processPaymentUseCase) {
        this.processPaymentUseCase = processPaymentUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Inicia un proceso de pago con validación de idempotencia")
    @ApiResponse(responseCode = "202", description = "Pago aceptado para procesamiento asíncrono")
    @ApiResponse(responseCode = "409", description = "Conflicto: La llave de idempotencia ya fue procesada")
    public Mono<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        return processPaymentUseCase.execute(request)
                .map(result -> new PaymentResponse(result.transactionId(), "PENDING", "Procesando transacción"));
    }
}
