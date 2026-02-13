package com.monnet.payment.infrastructure.adapters.out.messaging;

import com.monnet.common.events.PaymentEvent;
import com.monnet.payment.domain.ports.out.EventPublisherPort;
import com.monnet.payment.infrastructure.adapters.in.web.dto.PaymentRequest;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class KafkaEventPublisher implements EventPublisherPort {

    private final ReactiveKafkaProducerTemplate<String, PaymentEvent> producerTemplate;
    private final String paymentCreatedTopic;

    public KafkaEventPublisher(
            ReactiveKafkaProducerTemplate<String, PaymentEvent> producerTemplate,
            @Value("${app.kafka.topics.payment-created}") String paymentCreatedTopic
    ) {
        this.producerTemplate = producerTemplate;
        this.paymentCreatedTopic = paymentCreatedTopic;
    }

    @Override
    public Mono<Void> publishPaymentCreated(PaymentRequest request, UUID transactionId) {
        PaymentEvent event = new PaymentEvent(
                transactionId,
                request.clientId(),
                request.amount(),
                request.currency(),
                "PENDING",
                request.idempotencyKey()
        );

        return producerTemplate.send(paymentCreatedTopic, transactionId.toString(), event).then();
    }
}
