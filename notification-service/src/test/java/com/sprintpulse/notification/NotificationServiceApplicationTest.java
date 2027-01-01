package com.sprintpulse.notification;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
@SpringBootTest(properties = {"spring.rabbitmq.listener.simple.auto-startup=false", "sprintpulse.email.enabled=false"})
class NotificationServiceApplicationTest {
    @Test void contextLoads() { }
}
