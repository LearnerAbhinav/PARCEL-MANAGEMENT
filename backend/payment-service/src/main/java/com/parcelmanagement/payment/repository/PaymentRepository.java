package com.parcelmanagement.payment.repository;

import com.parcelmanagement.payment.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingId(String bookingId);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    boolean existsByBookingId(String bookingId);

    boolean existsByIdempotencyKey(String idempotencyKey);
}
