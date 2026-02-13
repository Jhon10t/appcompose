package com.monnet.wallet.infrastructure.adapters.in.messaging;

import com.monnet.common.events.PaymentEvent;
import com.monnet.wallet.application.usecases.ProcessPaymentCreatedUseCase;
import jakarta.annotation.PostConstruct;
import java.util.Collections;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;

@Component
public class PaymentCreatedConsumer {

    private final ReceiverOptions<String, PaymentEvent> receiverOptions;
    private final ProcessPaymentCreatedUseCase useCase;
    private final String paymentCreatedTopic;

    public PaymentCreatedConsumer(
            ReceiverOptions<String, PaymentEvent> receiverOptions,
            ProcessPaymentCreatedUseCase useCase,
            @Value("${app.kafka.topics.payment-created}") String paymentCreatedTopic
    ) {
        this.receiverOptions = receiverOptions;
        this.useCase = useCase;
        this.paymentCreatedTopic = paymentCreatedTopic;
    }

    @PostConstruct
    public void subscribe() {
        ReceiverOptions<String, PaymentEvent> options = receiverOptions
                .subscription(Collections.singleton(paymentCreatedTopic));

        KafkaReceiver.create(options)
                .receive()
                .concatMap(record -> useCase.execute(record.value())
                        .then(record.receiverOffset().commit()))
                .subscribe();
    }
}
