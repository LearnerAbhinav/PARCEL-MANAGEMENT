package com.parcelmanagement.tracking.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class BookingServiceClient {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceClient.class);
    private final RestClient restClient;

    public BookingServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public void updateBookingStatus(String bookingId, String newStatus, String jwtToken) {
        try {
            log.info("Syncing tracking status '{}' back to booking-service for booking {}", newStatus, bookingId);
            
            // Build request body matching StatusUpdateDto { status: "NEW_STATUS" }
            Map<String, String> requestBody = Map.of("status", newStatus);

            restClient.patch()
                    .uri("http://booking-service/api/bookings/{bookingId}/status", bookingId)
                    .header("Authorization", jwtToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .toBodilessEntity();
                    
            log.info("Successfully synced tracking status to booking-service for booking {}", bookingId);
        } catch (Exception ex) {
            log.error("Failed to sync status to booking-service for booking {}: {}", bookingId, ex.getMessage());
            // We don't throw an exception here because we don't want to fail the tracking update
            // if the booking-service is temporarily unreachable, but in a real system we'd use a dead-letter queue.
        }
    }
}
