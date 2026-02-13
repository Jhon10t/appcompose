package com.monnet.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.cloud.gateway.enabled=true")
class GatewayApplicationTest {

    @Test
    void contextLoads() {
    }
}
