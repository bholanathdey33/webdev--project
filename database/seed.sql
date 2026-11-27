INSERT INTO room_types (room_name, description, price_per_night, max_guests, total_rooms)
VALUES
    ('Standard Room', 'A comfortable room with elegant furnishings and all essential amenities.', 2500.00, 2, 10),
    ('Deluxe Room', 'A spacious room with premium comfort, refined interiors, and elevated views.', 4000.00, 3, 10),
    ('Executive Suite', 'A luxurious suite offering generous space, premium facilities, and exceptional privacy.', 7500.00, 4, 5)
ON CONFLICT (room_name) DO UPDATE SET
    description = EXCLUDED.description,
    price_per_night = EXCLUDED.price_per_night,
    max_guests = EXCLUDED.max_guests,
    total_rooms = EXCLUDED.total_rooms;
