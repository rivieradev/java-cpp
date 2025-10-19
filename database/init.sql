-- Create database
CREATE DATABASE IF NOT EXISTS booking_db;
USE booking_db;

-- Create customers table
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    address VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email)
);

-- Create bookings table
CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    service_type VARCHAR(100) NOT NULL,
    booking_datetime TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_price DOUBLE NOT NULL,
    processing_result VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status),
    INDEX idx_booking_datetime (booking_datetime)
);

-- Insert sample customers
INSERT INTO customers (first_name, last_name, email, phone, address) VALUES
('John', 'Doe', 'john.doe@example.com', '+1-555-0101', '123 Main St, New York, NY 10001'),
('Jane', 'Smith', 'jane.smith@example.com', '+1-555-0102', '456 Oak Ave, Los Angeles, CA 90001'),
('Michael', 'Johnson', 'michael.johnson@example.com', '+1-555-0103', '789 Pine Rd, Chicago, IL 60601'),
('Emily', 'Williams', 'emily.williams@example.com', '+1-555-0104', '321 Elm St, Houston, TX 77001'),
('David', 'Brown', 'david.brown@example.com', '+1-555-0105', '654 Maple Dr, Phoenix, AZ 85001');

-- Insert sample bookings (these will be in the past, so they won't pass C++ validation for new bookings)
INSERT INTO bookings (customer_id, service_type, booking_datetime, status, total_price, processing_result) VALUES
(1, 'Premium Consultation', '2025-11-01 10:00:00', 'COMPLETED', 125.50, 'SUCCESS: Service completed'),
(2, 'Standard Appointment', '2025-11-05 14:30:00', 'CONFIRMED', 75.00, 'SUCCESS: Booking confirmed'),
(3, 'Basic Service', '2025-11-10 09:00:00', 'PENDING', 50.00, NULL),
(4, 'Premium Package', '2025-11-15 16:00:00', 'CONFIRMED', 150.00, 'SUCCESS: Booking confirmed'),
(1, 'Standard Consultation', '2025-11-20 11:00:00', 'CANCELLED', 80.00, 'Cancelled by customer');

-- Grant privileges to application user
CREATE USER IF NOT EXISTS 'bookinguser'@'%' IDENTIFIED BY 'bookingpass';
GRANT ALL PRIVILEGES ON booking_db.* TO 'bookinguser'@'%';
FLUSH PRIVILEGES;
