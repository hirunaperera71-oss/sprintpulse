package com.sprintpulse.notification.service;
import com.sprintpulse.notification.event.NotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service
public class EmailNotificationService {
    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);
    private final ObjectProvider<JavaMailSender> senderProvider;
    private final boolean enabled;
    private final String from;
    public EmailNotificationService(ObjectProvider<JavaMailSender> senderProvider, Environment env) {
        this.senderProvider = senderProvider;
        this.enabled = env.getProperty("sprintpulse.email.enabled", Boolean.class, false);
        this.from = env.getProperty("spring.mail.username", "no-reply@sprintpulse.local");
    }
    public void send(NotificationEvent event) {
        if (!enabled) {
            log.info("EMAIL_DISABLED: eventId={}, recipient={}, subject={}", event.eventId(), event.recipientEmail(), event.subject());
            return;
        }
        JavaMailSender sender = senderProvider.getIfAvailable();
        if (sender == null) throw new IllegalStateException("Email enabled but JavaMailSender is unavailable; check SMTP configuration.");
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from); mail.setTo(event.recipientEmail()); mail.setSubject(event.subject()); mail.setText(event.message());
        sender.send(mail);
        log.info("Email notification sent: eventId={}", event.eventId());
    }
}
