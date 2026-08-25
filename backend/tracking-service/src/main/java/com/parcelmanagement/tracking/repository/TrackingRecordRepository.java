package com.parcelmanagement.tracking.repository;

import com.parcelmanagement.tracking.model.TrackingRecord;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrackingRecordRepository extends JpaRepository<TrackingRecord, Long> {

    Optional<TrackingRecord> findByBookingId(String bookingId);

    boolean existsByBookingId(String bookingId);

    List<TrackingRecord> findByCustomerId(String customerId, Sort sort);

    List<TrackingRecord> findByBookingIdAndCustomerId(String bookingId, String customerId);
}
