package com.parcelmanagement.booking.service;

import com.parcelmanagement.booking.dto.PickupScheduleRequest;
import com.parcelmanagement.booking.dto.PickupScheduleResponse;
import com.parcelmanagement.booking.exception.BadRequestException;
import com.parcelmanagement.booking.exception.ResourceNotFoundException;
import com.parcelmanagement.booking.model.PickupSchedule;
import com.parcelmanagement.booking.repository.BookingRepository;
import com.parcelmanagement.booking.repository.PickupScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PickupServiceImpl implements PickupService {

    private static final Logger log = LoggerFactory.getLogger(PickupServiceImpl.class);

    private final PickupScheduleRepository pickupRepository;
    private final BookingRepository bookingRepository;

    public PickupServiceImpl(PickupScheduleRepository pickupRepository, BookingRepository bookingRepository) {
        this.pickupRepository = pickupRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional
    public PickupScheduleResponse schedulePickup(PickupScheduleRequest request, String officerUserId) {
        // Verify the booking exists
        if (!bookingRepository.existsByBookingId(request.getBookingId())) {
            throw new ResourceNotFoundException("Booking not found with ID: " + request.getBookingId());
        }

        // Check if pickup already scheduled — update if exists
        PickupSchedule schedule = pickupRepository.findByBookingId(request.getBookingId())
                .orElse(new PickupSchedule());

        schedule.setBookingId(request.getBookingId());
        schedule.setScheduledDate(request.getScheduledDate());
        schedule.setScheduledTime(request.getScheduledTime());
        schedule.setScheduledByOfficerUserId(officerUserId);

        PickupSchedule saved = pickupRepository.save(schedule);
        log.info("Pickup scheduled: bookingId={}, date={}, time={}, officer={}",
                request.getBookingId(), request.getScheduledDate(), request.getScheduledTime(), officerUserId);

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PickupScheduleResponse getPickupSchedule(String bookingId) {
        PickupSchedule schedule = pickupRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No pickup schedule found for booking ID: " + bookingId));
        return mapToResponse(schedule);
    }

    private PickupScheduleResponse mapToResponse(PickupSchedule schedule) {
        PickupScheduleResponse response = new PickupScheduleResponse();
        response.setId(schedule.getId());
        response.setBookingId(schedule.getBookingId());
        response.setScheduledDate(schedule.getScheduledDate());
        response.setScheduledTime(schedule.getScheduledTime());
        response.setScheduledByOfficerUserId(schedule.getScheduledByOfficerUserId());
        response.setCreatedAt(schedule.getCreatedAt());
        response.setUpdatedAt(schedule.getUpdatedAt());
        return response;
    }
}
