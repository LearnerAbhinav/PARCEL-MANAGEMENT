CREATE TABLE tracking_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id VARCHAR(12) NOT NULL UNIQUE,
    customer_id VARCHAR(20) NOT NULL,
    receiver_name VARCHAR(100),
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    current_status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
    updated_by_user_id VARCHAR(20),
    last_updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_tracking_status CHECK (current_status IN ('BOOKED','PICKED_UP','IN_TRANSIT','DELIVERED','RETURNED'))
);

CREATE TABLE tracking_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tracking_record_id BIGINT NOT NULL,
    booking_id VARCHAR(12) NOT NULL,
    previous_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    updated_by_user_id VARCHAR(20) NOT NULL,
    updated_by_role VARCHAR(20) NOT NULL,
    remarks VARCHAR(255),
    event_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_tracking FOREIGN KEY (tracking_record_id) REFERENCES tracking_records(id),
    CONSTRAINT chk_hist_new_status CHECK (new_status IN ('BOOKED','PICKED_UP','IN_TRANSIT','DELIVERED','RETURNED')),
    CONSTRAINT chk_hist_role CHECK (updated_by_role IN ('CUSTOMER','OFFICER','SYSTEM'))
);

CREATE INDEX idx_tracking_booking_id ON tracking_records(booking_id);
CREATE INDEX idx_tracking_customer_id ON tracking_records(customer_id);
CREATE INDEX idx_tracking_status ON tracking_records(current_status);
CREATE INDEX idx_history_tracking_id ON tracking_status_history(tracking_record_id);
CREATE INDEX idx_history_booking_id ON tracking_status_history(booking_id);
