package com.parcelmanagement.payment.service;

import com.parcelmanagement.payment.dto.PaymentRequest;
import com.parcelmanagement.payment.dto.PaymentResponse;

public interface PaymentService {

    /**
     * Process a mock payment (US-8 — Customer only).
     * Returns "Payment Successful" message with Booking ID.
     */
    PaymentResponse processPayment(PaymentRequest request, String userId, String authorizationHeader);

    /**
     * Get payment details by Booking ID.
     * Customer can only view own payments, Officer can view any.
     */
    PaymentResponse getPaymentByBookingId(String bookingId, String userId, String role);
}
