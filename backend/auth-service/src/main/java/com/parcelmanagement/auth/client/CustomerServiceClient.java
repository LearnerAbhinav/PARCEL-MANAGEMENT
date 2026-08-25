package com.parcelmanagement.auth.client;

import com.parcelmanagement.auth.dto.RegisterRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class CustomerServiceClient {

    private static final Logger log = LoggerFactory.getLogger(CustomerServiceClient.class);

    private final RestClient restClient;

    public CustomerServiceClient(
            @Value("${services.customer-service.url:http://localhost:8082}") String customerServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(customerServiceUrl)
                .build();
    }

    public void createCustomerProfile(RegisterRequest request) {
        try {
            Map<String, Object> payload = Map.of(
                    "userId", request.getUserId(),
                    "customerName", request.getCustomerName(),
                    "email", request.getEmail(),
                    "countryCode", request.getCountryCode(),
                    "mobileNumber", request.getMobileNumber(),
                    "address", request.getAddress(),
                    "zipCode", request.getZipCode(),
                    "postalCode", request.getPostalCode(),
                    "preferences", request.getPreferences() != null ? request.getPreferences() : Map.of()
            );

            restClient.post()
                    .uri("/api/customers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Successfully created customer profile in customer-service for userId: {}", request.getUserId());
        } catch (Exception e) {
            log.error("Failed to propagate customer profile to customer-service for userId: {}. Error: {}", 
                    request.getUserId(), e.getMessage());
            // In microservices without distributed transactions, we log and can retry / let customer service populate profile lazily
        }
    }
}
