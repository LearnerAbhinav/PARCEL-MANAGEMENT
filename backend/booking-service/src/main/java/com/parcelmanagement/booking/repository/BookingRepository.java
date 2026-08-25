package com.parcelmanagement.booking.repository;

import com.parcelmanagement.booking.model.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingId(String bookingId);

    boolean existsByBookingId(String bookingId);

    /**
     * Customer booking history — own bookings only (US-15).
     * Uses bookedByUserId for CUSTOMER role, or customerUserId for bookings linked to the customer.
     */
    @Query("SELECT b FROM Booking b WHERE b.bookedByUserId = :userId OR b.customerUserId = :userId ORDER BY b.bookingDate DESC")
    Page<Booking> findCustomerBookingHistory(@Param("userId") String userId, Pageable pageable);

    /**
     * Officer booking history — search by Customer ID and Date Range (US-16).
     */
    @Query("SELECT b FROM Booking b WHERE " +
           "(b.customerUserId = :customerId OR b.bookedByUserId = :customerId) " +
           "AND b.bookingDate >= :startDate AND b.bookingDate <= :endDate " +
           "ORDER BY b.bookingDate DESC")
    Page<Booking> findOfficerBookingHistory(
            @Param("customerId") String customerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
}
