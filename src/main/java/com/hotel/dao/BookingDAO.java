package com.hotel.dao;

import com.hotel.model.Booking;
import com.hotel.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;

public class BookingDAO {
    public int getAlreadyBookedRooms(Connection connection, int roomTypeId,
                                     LocalDate checkIn, LocalDate checkOut) throws SQLException {
        String sql = "SELECT COALESCE(SUM(number_of_rooms), 0) AS booked_rooms "
                + "FROM bookings "
                + "WHERE room_type_id = ? "
                + "AND booking_status = 'CONFIRMED' "
                + "AND check_in < ? "
                + "AND check_out > ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomTypeId);
            statement.setDate(2, Date.valueOf(checkOut));
            statement.setDate(3, Date.valueOf(checkIn));
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt("booked_rooms");
            }
        }
    }

    public void insertBooking(Connection connection, Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings "
                + "(booking_reference, customer_name, email, phone, check_in, check_out, guests, "
                + "number_of_rooms, room_type_id, special_requests, total_nights, total_amount, booking_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'CONFIRMED')";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, booking.getBookingReference());
            statement.setString(2, booking.getCustomerName());
            statement.setString(3, booking.getEmail());
            statement.setString(4, booking.getPhone());
            statement.setDate(5, Date.valueOf(booking.getCheckIn()));
            statement.setDate(6, Date.valueOf(booking.getCheckOut()));
            statement.setInt(7, booking.getGuests());
            statement.setInt(8, booking.getNumberOfRooms());
            statement.setInt(9, booking.getRoomTypeId());
            statement.setString(10, booking.getSpecialRequests());
            statement.setInt(11, booking.getTotalNights());
            statement.setBigDecimal(12, booking.getTotalAmount());
            statement.executeUpdate();
        }
    }

    public Booking findByReference(String bookingReference) throws SQLException {
        String sql = "SELECT b.id, b.booking_reference, b.customer_name, b.email, b.phone, "
                + "b.check_in, b.check_out, b.guests, b.number_of_rooms, b.room_type_id, "
                + "rt.room_name, b.special_requests, b.total_nights, b.total_amount, "
                + "b.booking_status, b.created_at "
                + "FROM bookings b JOIN room_types rt ON rt.id = b.room_type_id "
                + "WHERE b.booking_reference = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, bookingReference);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapBooking(result) : null;
            }
        }
    }

    private Booking mapBooking(ResultSet result) throws SQLException {
        Booking booking = new Booking();
        booking.setId(result.getInt("id"));
        booking.setBookingReference(result.getString("booking_reference"));
        booking.setCustomerName(result.getString("customer_name"));
        booking.setEmail(result.getString("email"));
        booking.setPhone(result.getString("phone"));
        booking.setCheckIn(result.getDate("check_in").toLocalDate());
        booking.setCheckOut(result.getDate("check_out").toLocalDate());
        booking.setGuests(result.getInt("guests"));
        booking.setNumberOfRooms(result.getInt("number_of_rooms"));
        booking.setRoomTypeId(result.getInt("room_type_id"));
        booking.setRoomName(result.getString("room_name"));
        booking.setSpecialRequests(result.getString("special_requests"));
        booking.setTotalNights(result.getInt("total_nights"));
        booking.setTotalAmount(result.getBigDecimal("total_amount"));
        booking.setBookingStatus(result.getString("booking_status"));
        Timestamp createdAt = result.getTimestamp("created_at");
        if (createdAt != null) {
            booking.setCreatedAt(createdAt.toLocalDateTime());
        }
        return booking;
    }
}
