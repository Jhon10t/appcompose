package com.monnet.notification.infrastructure.config;

import com.monnet.common.events.PaymentEvent;
import java.util.Map;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.kafka.receiver.ReceiverOptions;

@Configuration
public class KafkaConfig {

    @Bean
    public ReceiverOptions<String, PaymentEvent> kafkaReceiverOptions(KafkaProperties kafkaProperties) {
        Map<String, Object> props = kafkaProperties.buildConsumerProperties(null);
        return ReceiverOptions.create(props);
    }
}
