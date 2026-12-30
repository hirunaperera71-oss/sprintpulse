package io.sprintpulse.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "server.port=0",
    "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false",
    "spring.data.redis.repositories.enabled=false",
    "spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8081",
    "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8081/.well-known/jwks.json"
})
class ApiGatewayApplicationTest {
    @Test
    void applicationContextLoads() {
    }
}
