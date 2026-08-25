package com.parcelmanagement.notification.controller;

import com.parcelmanagement.notification.dto.ApiResponse;
import com.parcelmanagement.notification.dto.NotificationRequest;
import com.parcelmanagement.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notification Service", description = "Internal notification trigger API")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/send")
    @Operation(summary = "Send Notification", description = "Dispatches internal notifications (service-to-service).")
    public ResponseEntity<ApiResponse<String>> sendNotification(@RequestBody NotificationRequest request) {
        notificationService.sendNotification(request);
        return ResponseEntity.ok(ApiResponse.success("Notification dispatched successfully"));
    }
}
