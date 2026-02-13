package com.monnet.wallet.infrastructure.adapters.out.messaging;

import com.monnet.common.events.PaymentEvent;
import com.monnet.wallet.domain.ports.out.WalletEventPublisherPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class KafkaWalletEventPublisher implements WalletEventPublisherPort {

    private final ReactiveKafkaProducerTemplate<String, PaymentEvent> producerTemplate;
    private final String confirmedTopic;
    private final String rejectedTopic;

    public KafkaWalletEventPublisher(
            ReactiveKafkaProducerTemplate<String, PaymentEvent> producerTemplate,
            @Value("${app.kafka.topics.payment-confirmed}") String confirmedTopic,
            @Value("${app.kafka.topics.payment-rejected}") String rejectedTopic
    ) {
        this.producerTemplate = producerTemplate;
        this.confirmedTopic = confirmedTopic;
        this.rejectedTopic = rejectedTopic;
    }

    @Override
    public Mono<Void> publishPaymentConfirmed(PaymentEvent event) {
        PaymentEvent confirmed = new PaymentEvent(
                event.transactionId(),
                event.clientId(),
                event.amount(),
                event.currency(),
                "CONFIRMED",
                event.idempotencyKey()
        );
        return producerTemplate.send(confirmedTopic, event.transactionId().toString(), confirmed).then();
    }

    @Override
    public Mono<Void> publishPaymentRejected(PaymentEvent event) {
        PaymentEvent rejected = new PaymentEvent(
                event.transactionId(),
                event.clientId(),
                event.amount(),
                event.currency(),
                "REJECTED",
                event.idempotencyKey()
        );
        return producerTemplate.send(rejectedTopic, event.transactionId().toString(), rejected).then();
    }
}
