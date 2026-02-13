package com.monnet.notification;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.kafka.consumer.enabled=false")
class NotificationApplicationTest {

    @Test
    void contextLoads() {
    }
}
