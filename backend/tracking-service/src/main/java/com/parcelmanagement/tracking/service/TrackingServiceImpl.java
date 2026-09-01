package com.parcelmanagement.tracking.service;

import com.parcelmanagement.tracking.dto.StatusUpdateRequest;
import com.parcelmanagement.tracking.dto.TrackingCreateRequest;
import com.parcelmanagement.tracking.dto.TrackingResponse;
import com.parcelmanagement.tracking.exception.InvalidStatusTransitionException;
import com.parcelmanagement.tracking.exception.ResourceNotFoundException;
import com.parcelmanagement.tracking.model.TrackingRecord;
import com.parcelmanagement.tracking.model.TrackingStatus;
import com.parcelmanagement.tracking.model.TrackingStatusHistory;
import com.parcelmanagement.tracking.repository.TrackingRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.parcelmanagement.tracking.client.BookingServiceClient;

@Service
public class TrackingServiceImpl implements TrackingService {

    private static final Logger log = LoggerFactory.getLogger(TrackingServiceImpl.class);

    private final TrackingRecordRepository trackingRecordRepository;
    private final BookingServiceClient bookingServiceClient;

    public TrackingServiceImpl(TrackingRecordRepository trackingRecordRepository, BookingServiceClient bookingServiceClient) {
        this.trackingRecordRepository = trackingRecordRepository;
        this.bookingServiceClient = bookingServiceClient;
    }

    @Override
    @Transactional
    public TrackingResponse createTrackingRecord(TrackingCreateRequest request) {
        Optional<TrackingRecord> existing = trackingRecordRepository.findByBookingId(request.getBookingId());
        if (existing.isPresent()) {
            return mapToResponse(existing.get());
        }

        TrackingRecord record = new TrackingRecord();
        record.setBookingId(request.getBookingId());
        record.setCustomerId(request.getCustomerId());
        record.setReceiverName(request.getReceiverName());
        record.setBookingDate(request.getBookingDate() != null ? request.getBookingDate() : LocalDateTime.now());
        record.setCurrentStatus(TrackingStatus.BOOKED);
        record.setUpdatedByUserId(request.getCreatedByUserId() != null ? request.getCreatedByUserId() : request.getCustomerId());
        record.setLastUpdatedAt(LocalDateTime.now());

        TrackingStatusHistory initialHistory = new TrackingStatusHistory();
        initialHistory.setTrackingRecord(record);
        initialHistory.setBookingId(request.getBookingId());
        initialHistory.setPreviousStatus(null);
        initialHistory.setNewStatus(TrackingStatus.BOOKED);
        initialHistory.setUpdatedByUserId(request.getCreatedByUserId() != null ? request.getCreatedByUserId() : request.getCustomerId());
        initialHistory.setUpdatedByRole(request.getCreatedByRole() != null ? request.getCreatedByRole() : "CUSTOMER");
        initialHistory.setRemarks("Parcel booked and registration recorded");
        initialHistory.setEventTimestamp(LocalDateTime.now());

        List<TrackingStatusHistory> historyList = new ArrayList<>();
        historyList.add(initialHistory);
        record.setStatusHistory(historyList);

        TrackingRecord saved = trackingRecordRepository.save(record);
        log.info("Tracking record initialized for booking {}: customerId={}, status=BOOKED",
                request.getBookingId(), request.getCustomerId());

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TrackingResponse getTrackingStatus(String bookingId, String userId, String role) {
        TrackingRecord record = trackingRecordRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking record not found for booking ID: " + bookingId));

        // Ownership enforcement: Customers can only track their own shipments
        if ("CUSTOMER".equals(role)) {
            if (!userId.equals(record.getCustomerId())) {
                log.warn("Unauthorized tracking attempt: user {} attempted to view booking {} belonging to {}",
                        userId, bookingId, record.getCustomerId());
                throw new AccessDeniedException("You do not have permission to view tracking for this booking");
            }
        }

        return mapToResponse(record);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackingResponse> getAllShippedPackages() {
        List<TrackingRecord> records = trackingRecordRepository.findAll(Sort.by(Sort.Direction.DESC, "lastUpdatedAt"));
        return records.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackingResponse> searchTracking(String bookingId, String customerId) {
        boolean hasBookingId = bookingId != null && !bookingId.trim().isEmpty();
        boolean hasCustomerId = customerId != null && !customerId.trim().isEmpty();

        if (hasBookingId && hasCustomerId) {
            return trackingRecordRepository.findByBookingIdAndCustomerId(bookingId.trim(), customerId.trim())
                    .stream().map(this::mapToResponse).collect(Collectors.toList());
        } else if (hasBookingId) {
            return trackingRecordRepository.findByBookingId(bookingId.trim())
                    .map(r -> Collections.singletonList(mapToResponse(r)))
                    .orElse(Collections.emptyList());
        } else if (hasCustomerId) {
            return trackingRecordRepository.findByCustomerId(customerId.trim(), Sort.by(Sort.Direction.DESC, "lastUpdatedAt"))
                    .stream().map(this::mapToResponse).collect(Collectors.toList());
        } else {
            return getAllShippedPackages();
        }
    }

    @Override
    @Transactional
    public TrackingResponse updateDeliveryStatus(String bookingId, StatusUpdateRequest request, String officerUserId, String officerRole, String authorization) {
        TrackingRecord record = trackingRecordRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot update status: No tracking record exists for booking ID: " + bookingId));

        TrackingStatus currentStatus = record.getCurrentStatus();
        TrackingStatus newStatus = request.getNewStatus();

        validateTransition(currentStatus, newStatus);

        record.setCurrentStatus(newStatus);
        record.setUpdatedByUserId(officerUserId);
        record.setLastUpdatedAt(LocalDateTime.now());

        TrackingStatusHistory history = new TrackingStatusHistory();
        history.setTrackingRecord(record);
        history.setBookingId(bookingId);
        history.setPreviousStatus(currentStatus);
        history.setNewStatus(newStatus);
        history.setUpdatedByUserId(officerUserId);
        history.setUpdatedByRole(officerRole);
        history.setRemarks(request.getRemarks() != null && !request.getRemarks().trim().isEmpty() ?
                request.getRemarks().trim() : ("Status transitioned to " + newStatus.name()));
        history.setEventTimestamp(LocalDateTime.now());

        record.getStatusHistory().add(history);

        TrackingRecord saved = trackingRecordRepository.save(record);
        log.info("Delivery status updated for booking {}: {} -> {} by {} ({})",
                bookingId, currentStatus, newStatus, officerUserId, officerRole);

        // Sync status to booking-service
        if (authorization != null) {
            bookingServiceClient.updateBookingStatus(bookingId, newStatus.name(), authorization);
        }

        return mapToResponse(saved);
    }

    /**
     * Validates state transitions per Section 11 state machine:
     * BOOKED -> PICKED_UP
     * PICKED_UP -> IN_TRANSIT
     * IN_TRANSIT -> DELIVERED
     * IN_TRANSIT -> RETURNED
     */
    private void validateTransition(TrackingStatus current, TrackingStatus next) {
        if (current == next) {
            return;
        }

        boolean valid = false;
        switch (current) {
            case BOOKED:
                valid = (next == TrackingStatus.PICKED_UP);
                break;
            case PICKED_UP:
                valid = (next == TrackingStatus.IN_TRANSIT);
                break;
            case IN_TRANSIT:
                valid = (next == TrackingStatus.DELIVERED || next == TrackingStatus.RETURNED);
                break;
            case DELIVERED:
            case RETURNED:
                valid = false;
                break;
        }

        if (!valid) {
            throw new InvalidStatusTransitionException(
                    String.format("Invalid status transition from %s to %s. State machine rules: BOOKED -> PICKED_UP -> IN_TRANSIT -> (DELIVERED | RETURNED)",
                            current, next));
        }
    }

    private TrackingResponse mapToResponse(TrackingRecord record) {
        TrackingResponse response = new TrackingResponse();
        response.setBookingId(record.getBookingId());
        response.setCustomerId(record.getCustomerId());
        response.setReceiverName(record.getReceiverName());
        response.setBookingDate(record.getBookingDate());
        response.setCurrentStatus(record.getCurrentStatus());
        response.setUpdatedByUserId(record.getUpdatedByUserId());
        response.setLastUpdatedAt(record.getLastUpdatedAt());

        if (record.getStatusHistory() != null) {
            List<TrackingResponse.StatusHistoryEntry> historyEntries = record.getStatusHistory().stream()
                    .map(h -> {
                        TrackingResponse.StatusHistoryEntry entry = new TrackingResponse.StatusHistoryEntry();
                        entry.setPreviousStatus(h.getPreviousStatus());
                        entry.setNewStatus(h.getNewStatus());
                        entry.setUpdatedByUserId(h.getUpdatedByUserId());
                        entry.setUpdatedByRole(h.getUpdatedByRole());
                        entry.setRemarks(h.getRemarks());
                        entry.setEventTimestamp(h.getEventTimestamp());
                        return entry;
                    }).collect(Collectors.toList());
            response.setHistory(historyEntries);
        } else {
            response.setHistory(Collections.emptyList());
        }

        return response;
    }
}
