CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_id VARCHAR(36) NOT NULL UNIQUE,
    booking_id VARCHAR(12) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_mode VARCHAR(10) NOT NULL,
    card_last_four_digits VARCHAR(4),
    card_holder_name VARCHAR(100),
    status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    idempotency_key VARCHAR(64) NOT NULL UNIQUE,
    payment_timestamp TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_payment_mode CHECK (payment_mode IN ('DEBIT', 'CREDIT')),
    CONSTRAINT chk_payment_status CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED'))
);

-- CVV is NEVER stored. Full card number is NEVER stored.
-- card_last_four_digits is the only card identifier retained, for display reference only.

CREATE INDEX idx_payments_booking_id ON payments(booking_id);
CREATE INDEX idx_payments_payment_id ON payments(payment_id);
