package com.parcelmanagement.payment.service;

import com.parcelmanagement.payment.dto.PaymentRequest;
import com.parcelmanagement.payment.dto.PaymentResponse;
import com.parcelmanagement.payment.exception.BadRequestException;
import com.parcelmanagement.payment.exception.DuplicatePaymentException;
import com.parcelmanagement.payment.exception.ResourceNotFoundException;
import com.parcelmanagement.payment.model.Payment;
import com.parcelmanagement.payment.model.PaymentStatus;
import com.parcelmanagement.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request, String userId) {
        // Idempotency check — if same idempotency key already exists, return existing result
        Optional<Payment> existingByKey = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existingByKey.isPresent()) {
            Payment existing = existingByKey.get();
            log.info("Duplicate payment detected by idempotency key: {}, returning existing payment: {}",
                    request.getIdempotencyKey(), existing.getPaymentId());
            return mapToResponse(existing);
        }

        // Check if booking already has a successful payment
        Optional<Payment> existingByBooking = paymentRepository.findByBookingId(request.getBookingId());
        if (existingByBooking.isPresent() && existingByBooking.get().getStatus() == PaymentStatus.SUCCESS) {
            throw new DuplicatePaymentException(
                    "Payment has already been completed for booking ID: " + request.getBookingId());
        }

        // Extract last 4 digits of card — NEVER store full card number
        String cardLastFour = request.getCardNumber().substring(request.getCardNumber().length() - 4);

        // Create payment record
        Payment payment = new Payment();
        payment.setPaymentId(UUID.randomUUID().toString());
        payment.setBookingId(request.getBookingId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMode(request.getPaymentMode());
        payment.setCardLastFourDigits(cardLastFour);
        payment.setCardHolderName(request.getCardHolderName());
        payment.setIdempotencyKey(request.getIdempotencyKey());

        // Mock payment processing — always succeeds
        // In production, this would integrate with a real payment gateway
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaymentTimestamp(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        log.info("Payment processed successfully: paymentId={}, bookingId={}, amount={}, userId={}",
                savedPayment.getPaymentId(), savedPayment.getBookingId(),
                savedPayment.getAmount(), userId);

        // NOTE: CVV from request is intentionally NOT stored, logged, or persisted anywhere

        return mapToResponse(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBookingId(String bookingId, String userId, String role) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No payment found for booking ID: " + bookingId));

        // Note: Ownership enforcement (Customer can only access own payments)
        // would require cross-service call to booking-service to verify ownership.
        // For now, we rely on the booking-service ownership check at the API Gateway level.

        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(payment.getPaymentId());
        response.setBookingId(payment.getBookingId());
        response.setAmount(payment.getAmount());
        response.setPaymentMode(payment.getPaymentMode());
        response.setCardLastFourDigits(payment.getCardLastFourDigits());
        response.setCardHolderName(payment.getCardHolderName());
        response.setStatus(payment.getStatus());
        response.setPaymentTimestamp(payment.getPaymentTimestamp());
        response.setCreatedAt(payment.getCreatedAt());
        return response;
    }
}
