package com.monnet.notification.infrastructure.adapters.in.messaging;

import com.monnet.common.events.PaymentEvent;
import jakarta.annotation.PostConstruct;
import java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;

@Component
@ConditionalOnProperty(prefix = "app.kafka.consumer", name = "enabled", havingValue = "true", matchIfMissing = true)
public class PaymentNotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentNotificationConsumer.class);

    private final ReceiverOptions<String, PaymentEvent> receiverOptions;
    private final String paymentConfirmedTopic;

    public PaymentNotificationConsumer(
            ReceiverOptions<String, PaymentEvent> receiverOptions,
            @Value("${app.kafka.topics.payment-confirmed}") String paymentConfirmedTopic
    ) {
        this.receiverOptions = receiverOptions;
        this.paymentConfirmedTopic = paymentConfirmedTopic;
    }

    @PostConstruct
    public void subscribe() {
        ReceiverOptions<String, PaymentEvent> options = receiverOptions
                .subscription(Collections.singleton(paymentConfirmedTopic));

        KafkaReceiver.create(options)
                .receive()
                .doOnNext(record -> log.info("Webhook: payment {} confirmed for client {}", record.value().transactionId(), record.value().clientId()))
                .concatMap(record -> record.receiverOffset().commit())
                .subscribe();
    }
}
