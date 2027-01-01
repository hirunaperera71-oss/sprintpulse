package com.sprintpulse.notification.messaging;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sprintpulse.notification.event.NotificationEvent;
import com.sprintpulse.notification.service.EmailNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
@Component
public class NotificationEventListener {
    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);
    private final ObjectMapper objectMapper;
    private final EmailNotificationService emailService;
    public NotificationEventListener(ObjectMapper objectMapper, EmailNotificationService emailService) {
        this.objectMapper = objectMapper; this.emailService = emailService;
    }
    @RabbitListener(queues = "${sprintpulse.messaging.queue}")
    public void receive(String payload) throws Exception {
        NotificationEvent event = objectMapper.readValue(payload, NotificationEvent.class);
        if (blank(event.eventId()) || blank(event.recipientEmail()) || blank(event.subject()) || blank(event.message())) {
            throw new IllegalArgumentException("Notification event is missing a required field");
        }
        log.info("Received notification event: id={}, type={}", event.eventId(), event.eventType());
        emailService.send(event);
    }
    private boolean blank(String value) { return value == null || value.isBlank(); }
}
