package com.monnet.payment.infrastructure.adapters.out.messaging;

import com.monnet.common.events.PaymentEvent;
import com.monnet.payment.domain.model.Payment;
import com.monnet.payment.domain.ports.out.EventPublisherPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Kafka adapter for publishing payment events
 * Translates domain Payment to PaymentEvent (Kafka message)
 */
@Component
public class KafkaEventPublisher implements EventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventPublisher.class);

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
    public Mono<Void> publishPaymentCreated(Payment payment) {
        PaymentEvent event = new PaymentEvent(
                payment.getId(),
                payment.getClientId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus().toString(),
                payment.getIdempotencyKey()
        );

        return producerTemplate.send(paymentCreatedTopic, payment.getId().toString(), event)
                .doOnSuccess(v -> log.info("Payment event published: transactionId={}", payment.getId()))
                .then();
    }
}
