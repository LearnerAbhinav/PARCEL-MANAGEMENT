package com.parcelmanagement.notification.service;

import com.parcelmanagement.notification.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public void sendNotification(NotificationRequest request) {
        log.info("[NOTIFICATION DISPATCH] Type: {}, Recipient: {} ({}), Subject: '{}', Body: '{}'",
                request.getNotificationType(),
                request.getRecipientUserId(),
                request.getRecipientEmail() != null ? request.getRecipientEmail() : request.getRecipientPhone(),
                request.getSubject(),
                request.getMessage());
    }
}
