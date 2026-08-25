package com.parcelmanagement.booking.service;

import com.parcelmanagement.booking.dto.*;
import com.parcelmanagement.booking.model.BookingPrice;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface BookingService {

    /**
     * Create a new booking (US-6 for Customer, US-7 for Officer).
     */
    BookingResponse createBooking(BookingRequest request, String userId, String role, String authorizationHeader);

    BookingResponse updateStatus(String bookingId, String status, String officerUserId);

    /**
     * Get booking by 12-digit booking ID.
     */
    BookingResponse getBookingByBookingId(String bookingId, String userId, String role);

    /**
     * Calculate price without creating a booking (US-6§6, US-7§6).
     */
    BookingPrice calculatePrice(PriceCalculationRequest request);

    /**
     * Get invoice data for a booking (US-9).
     */
    InvoiceResponse getInvoice(String bookingId, String userId, String role);

    /**
     * Customer booking history — own bookings, paginated (US-15).
     */
    PagedResponse<BookingHistoryRow> getCustomerHistory(String userId, Pageable pageable);

    /**
     * Officer booking history — search by Customer ID + Date Range (US-16).
     */
    PagedResponse<BookingHistoryRow> getOfficerHistory(String customerId,
                                                        LocalDateTime startDate,
                                                        LocalDateTime endDate,
                                                        Pageable pageable);
}
