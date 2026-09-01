package com.parcelmanagement.payment.dto;

import com.parcelmanagement.payment.model.PaymentMode;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Payment request DTO — matches US-8 acceptance criteria.
 * SECURITY: CVV is accepted for mock validation but NEVER stored, logged, or persisted.
 */
public class PaymentRequest {

    @NotBlank(message = "Booking ID is required")
    @Pattern(regexp = "\\d{12}", message = "Booking ID must be a 12-digit number")
    private String bookingId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotNull(message = "Payment mode is required (DEBIT or CREDIT)")
    private PaymentMode paymentMode;

    @NotBlank(message = "Card number is required")
    @Pattern(regexp = "^(?!([0-9])\\1{15})[0-9]{16}$", message = "Card number must be exactly 16 digits and not fake")
    private String cardNumber;

    @NotBlank(message = "Card holder name is required")
    @Size(max = 100, message = "Card holder name cannot exceed 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Card holder name must contain only letters and spaces")
    private String cardHolderName;

    @NotBlank(message = "Expiry date is required")
    @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "Expiry date must be in MM/YY format")
    private String expiryDate;

    @NotBlank(message = "CVV is required")
    @Pattern(regexp = "\\d{3}", message = "CVV must be exactly 3 digits")
    private String cvv;

    @NotBlank(message = "Idempotency key is required")
    @Size(max = 64, message = "Idempotency key cannot exceed 64 characters")
    private String idempotencyKey;

    // Getters and Setters
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public PaymentMode getPaymentMode() { return paymentMode; }
    public void setPaymentMode(PaymentMode paymentMode) { this.paymentMode = paymentMode; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getCardHolderName() { return cardHolderName; }
    public void setCardHolderName(String cardHolderName) { this.cardHolderName = cardHolderName; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
}
