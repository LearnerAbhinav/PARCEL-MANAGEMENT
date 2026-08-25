package com.parcelmanagement.booking.client;

import com.parcelmanagement.booking.exception.ServiceIntegrationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class TrackingServiceClient {

    private static final Logger log = LoggerFactory.getLogger(TrackingServiceClient.class);

    private final RestClient restClient;

    public TrackingServiceClient(@Value("${services.tracking.url:http://localhost:8085}") String trackingServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(trackingServiceUrl)
                .build();
    }

    public void initializeTracking(String bookingId, String customerId, String receiverName,
                                   LocalDateTime bookingDate, String createdByUserId, String createdByRole,
                                   String jwtToken) {
        if (jwtToken == null || jwtToken.isBlank()) {
            throw new ServiceIntegrationException("Cannot initialize tracking: missing Authorization token");
        }

        try {
            Map<String, Object> request = new LinkedHashMap<>();
            request.put("bookingId", bookingId);
            request.put("customerId", customerId);
            request.put("receiverName", receiverName);
            request.put("bookingDate", bookingDate);
            request.put("createdByUserId", createdByUserId);
            request.put("createdByRole", createdByRole);

            String authHeader = jwtToken.startsWith("Bearer ") ? jwtToken : "Bearer " + jwtToken;

            restClient.post()
                    .uri("/api/tracking")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", authHeader)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Successfully initialized tracking for booking {} in tracking-service", bookingId);
        } catch (RestClientException ex) {
            log.error("Failed to initialize tracking in tracking-service for booking {}: {}", bookingId, ex.getMessage(), ex);
            throw new ServiceIntegrationException(
                    "Booking was not completed because tracking could not be initialized. Please try again.", ex);
        }
    }
}
