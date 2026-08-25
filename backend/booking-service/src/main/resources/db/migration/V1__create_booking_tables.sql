CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id VARCHAR(12) NOT NULL UNIQUE,
    booked_by_user_id VARCHAR(20) NOT NULL,
    booked_by_role VARCHAR(20) NOT NULL,
    customer_user_id VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_booking_role CHECK (booked_by_role IN ('CUSTOMER', 'OFFICER')),
    CONSTRAINT chk_booking_status CHECK (status IN ('BOOKED', 'PICKED_UP', 'IN_TRANSIT', 'DELIVERED', 'RETURNED', 'CANCELLED'))
);

CREATE TABLE sender_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    address TEXT NOT NULL,
    contact_details VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sender_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

CREATE TABLE receiver_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    address TEXT NOT NULL,
    pin_code VARCHAR(10) NOT NULL,
    contact_details VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_receiver_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

CREATE TABLE parcel_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    size VARCHAR(20) NOT NULL,
    weight DECIMAL(10,2) NOT NULL,
    contents_description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_parcel_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT chk_parcel_size CHECK (size IN ('SMALL', 'MEDIUM', 'LARGE', 'EXTRA_LARGE')),
    CONSTRAINT chk_weight_positive CHECK (weight > 0)
);

CREATE TABLE shipping_options (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    delivery_speed VARCHAR(20) NOT NULL,
    packaging_preference VARCHAR(30) NOT NULL,
    pickup_date DATE,
    pickup_time TIME,
    dropoff_date DATE,
    dropoff_time TIME,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_shipping_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT chk_delivery_speed CHECK (delivery_speed IN ('STANDARD', 'EXPRESS')),
    CONSTRAINT chk_packaging CHECK (packaging_preference IN ('STANDARD', 'CUSTOM', 'ECO_FRIENDLY', 'FRAGILE'))
);

CREATE TABLE booking_prices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    base_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
    size_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
    weight_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
    shipping_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
    packaging_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
    insurance_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
    tracking_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
    total_cost DECIMAL(10,2) NOT NULL DEFAULT 0,
    calculated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_price_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

CREATE TABLE additional_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    insurance_opted_in BOOLEAN DEFAULT FALSE,
    tracking_opted_in BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_addl_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

CREATE TABLE pickup_schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id VARCHAR(12) NOT NULL,
    scheduled_date DATE NOT NULL,
    scheduled_time TIME NOT NULL,
    scheduled_by_officer_user_id VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_bookings_booking_id ON bookings(booking_id);
CREATE INDEX idx_bookings_customer ON bookings(customer_user_id);
CREATE INDEX idx_bookings_booked_by ON bookings(booked_by_user_id);
CREATE INDEX idx_bookings_date ON bookings(booking_date);
CREATE INDEX idx_pickup_booking ON pickup_schedules(booking_id);
