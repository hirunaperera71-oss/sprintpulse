package com.sprintpulse.notification.event;
public record NotificationEvent(String eventId, String eventType, String recipientEmail,
                                String recipientName, String subject, String message) { }
