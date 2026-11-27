CREATE TABLE IF NOT EXISTS room_types (
    id SERIAL PRIMARY KEY,
    room_name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    price_per_night NUMERIC(10,2) NOT NULL CHECK (price_per_night > 0),
    max_guests INT NOT NULL CHECK (max_guests > 0),
    total_rooms INT NOT NULL CHECK (total_rooms >= 0)
);

CREATE TABLE IF NOT EXISTS bookings (
    id SERIAL PRIMARY KEY,
    booking_reference VARCHAR(25) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    guests INT NOT NULL CHECK (guests > 0),
    number_of_rooms INT NOT NULL CHECK (number_of_rooms > 0),
    room_type_id INT NOT NULL REFERENCES room_types(id),
    special_requests TEXT,
    total_nights INT NOT NULL CHECK (total_nights > 0),
    total_amount NUMERIC(12,2) NOT NULL CHECK (total_amount >= 0),
    booking_status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED'
        CHECK (booking_status IN ('CONFIRMED', 'CANCELLED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (check_out > check_in)
);
