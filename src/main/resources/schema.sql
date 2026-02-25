-- This file is optional - JPA will create tables automatically with ddl-auto: update
-- Use this if you want to create tables manually

CREATE TABLE IF NOT EXISTS hotels (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS rooms (
    id BIGSERIAL PRIMARY KEY,
    room_number VARCHAR(50) NOT NULL,
    max_occupants INTEGER NOT NULL DEFAULT 4,
    hotel_id BIGINT NOT NULL,
    FOREIGN KEY (hotel_id) REFERENCES hotels(id)
);

CREATE TABLE IF NOT EXISTS room_holds (
    id BIGSERIAL PRIMARY KEY,
    room_id BIGINT NOT NULL,
    number_of_occupants INTEGER NOT NULL,
    hold_start_time TIMESTAMP NOT NULL,
    hold_expiry_time TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (room_id) REFERENCES rooms(id)
);

CREATE TABLE IF NOT EXISTS bookings (
    id BIGSERIAL PRIMARY KEY,
    room_id BIGINT NOT NULL,
    number_of_occupants INTEGER NOT NULL,
    booking_time TIMESTAMP NOT NULL,
    hold_id BIGINT,
    status VARCHAR(50) NOT NULL DEFAULT 'CONFIRMED',
    FOREIGN KEY (room_id) REFERENCES rooms(id),
    FOREIGN KEY (hold_id) REFERENCES room_holds(id)
);

-- Indexes for better performance
CREATE INDEX IF NOT EXISTS idx_room_hotel ON rooms(hotel_id);
CREATE INDEX IF NOT EXISTS idx_hold_room ON room_holds(room_id);
CREATE INDEX IF NOT EXISTS idx_hold_status_expiry ON room_holds(status, hold_expiry_time);
CREATE INDEX IF NOT EXISTS idx_booking_room ON bookings(room_id);
CREATE INDEX IF NOT EXISTS idx_booking_hold ON bookings(hold_id);
