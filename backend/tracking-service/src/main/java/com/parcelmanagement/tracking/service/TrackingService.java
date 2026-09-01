package com.parcelmanagement.tracking.service;

import com.parcelmanagement.tracking.dto.StatusUpdateRequest;
import com.parcelmanagement.tracking.dto.TrackingCreateRequest;
import com.parcelmanagement.tracking.dto.TrackingResponse;

import java.util.List;

public interface TrackingService {

    TrackingResponse createTrackingRecord(TrackingCreateRequest request);

    TrackingResponse getTrackingStatus(String bookingId, String userId, String role);

    List<TrackingResponse> getAllShippedPackages();

    List<TrackingResponse> searchTracking(String bookingId, String customerId);

    TrackingResponse updateDeliveryStatus(String bookingId, StatusUpdateRequest request, String officerUserId, String officerRole, String authorization);
}
