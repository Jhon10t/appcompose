package com.monnet.payment.infrastructure.adapters.in.messaging;

import com.monnet.common.events.PaymentEvent;
import com.monnet.payment.application.usecases.ProcessPaymentStatusUpdateUseCase;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;

@Component
public class PaymentStatusConsumer {

    private final ReceiverOptions<String, PaymentEvent> receiverOptions;
    private final ProcessPaymentStatusUpdateUseCase useCase;
    private final List<String> topics;

    public PaymentStatusConsumer(
            ReceiverOptions<String, PaymentEvent> receiverOptions,
            ProcessPaymentStatusUpdateUseCase useCase,
            @Value("${app.kafka.topics.payment-confirmed}") String confirmedTopic,
            @Value("${app.kafka.topics.payment-rejected}") String rejectedTopic
    ) {
        this.receiverOptions = receiverOptions;
        this.useCase = useCase;
        this.topics = Arrays.asList(confirmedTopic, rejectedTopic);
    }

    @PostConstruct
    public void subscribe() {
        ReceiverOptions<String, PaymentEvent> options = receiverOptions.subscription(topics);

        KafkaReceiver.create(options)
                .receive()
                .concatMap(record -> useCase.handleStatusEvent(record.value())
                        .then(record.receiverOffset().commit()))
                .subscribe();
    }
}
