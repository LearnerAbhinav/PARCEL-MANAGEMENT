package com.parcelmanagement.booking.repository;

import com.parcelmanagement.booking.model.PickupSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PickupScheduleRepository extends JpaRepository<PickupSchedule, Long> {

    Optional<PickupSchedule> findByBookingId(String bookingId);

    boolean existsByBookingId(String bookingId);
}
