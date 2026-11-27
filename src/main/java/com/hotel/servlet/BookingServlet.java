package com.hotel.servlet;

import com.hotel.dao.BookingDAO;
import com.hotel.dao.RoomDAO;
import com.hotel.model.Booking;
import com.hotel.model.RoomType;
import com.hotel.util.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

@WebServlet("/booking")
public class BookingServlet extends HttpServlet {
    private final RoomDAO roomDAO = new RoomDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final SecureRandom random = new SecureRandom();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String customerName = trim(request.getParameter("customerName"));
        String email = trim(request.getParameter("email"));
        String phone = trim(request.getParameter("phone"));
        String checkInText = trim(request.getParameter("checkIn"));
        String checkOutText = trim(request.getParameter("checkOut"));
        String guestsText = trim(request.getParameter("guests"));
        String roomsText = trim(request.getParameter("numberOfRooms"));
        String roomTypeText = trim(request.getParameter("roomType"));
        String specialRequests = trim(request.getParameter("specialRequests"));

        if (customerName.isEmpty()) {
            forwardWithError(request, response, "Customer name is required.");
            return;
        }
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            forwardWithError(request, response, "Please enter a valid email address.");
            return;
        }
        if (!phone.matches("\\d{10}")) {
            forwardWithError(request, response, "Phone number must contain exactly 10 digits.");
            return;
        }

        LocalDate checkIn;
        LocalDate checkOut;
        int guests;
        int numberOfRooms;
        int roomTypeId;
        try {
            checkIn = LocalDate.parse(checkInText);
            checkOut = LocalDate.parse(checkOutText);
            guests = Integer.parseInt(guestsText);
            numberOfRooms = Integer.parseInt(roomsText);
            roomTypeId = Integer.parseInt(roomTypeText);
        } catch (DateTimeParseException | NumberFormatException exception) {
            forwardWithError(request, response, "Please enter valid dates, room type, guests, and room count.");
            return;
        }

        LocalDate today = LocalDate.now();
        if (checkIn.isBefore(today)) {
            forwardWithError(request, response, "Check-in date cannot be in the past.");
            return;
        }
        if (!checkOut.isAfter(checkIn)) {
            forwardWithError(request, response, "Check-out date must be later than check-in date.");
            return;
        }
        if (guests < 1) {
            forwardWithError(request, response, "Number of guests must be at least 1.");
            return;
        }
        if (numberOfRooms < 1) {
            forwardWithError(request, response, "Number of rooms must be at least 1.");
            return;
        }

        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            connection.setAutoCommit(false);

            RoomType room = roomDAO.getRoomTypeForUpdate(connection, roomTypeId);
            if (room == null) {
                connection.rollback();
                forwardWithError(request, response, "The selected room type does not exist.");
                return;
            }
            if (guests > room.getMaxGuests() * numberOfRooms) {
                connection.rollback();
                forwardWithError(request, response,
                        "This booking exceeds the maximum guest capacity of "
                                + room.getMaxGuests() + " guests per room.");
                return;
            }

            int alreadyBooked = bookingDAO.getAlreadyBookedRooms(
                    connection, roomTypeId, checkIn, checkOut);
            int availableRooms = room.getTotalRooms() - alreadyBooked;
            if (availableRooms < numberOfRooms) {
                connection.rollback();
                forwardWithError(request, response,
                        "Only " + Math.max(availableRooms, 0)
                                + " room(s) are available for the selected dates.");
                return;
            }

            int totalNights = (int) ChronoUnit.DAYS.between(checkIn, checkOut);
            BigDecimal totalAmount = room.getPricePerNight()
                    .multiply(BigDecimal.valueOf(numberOfRooms))
                    .multiply(BigDecimal.valueOf(totalNights));

            Booking booking = new Booking();
            booking.setCustomerName(customerName);
            booking.setEmail(email);
            booking.setPhone(phone);
            booking.setCheckIn(checkIn);
            booking.setCheckOut(checkOut);
            booking.setGuests(guests);
            booking.setNumberOfRooms(numberOfRooms);
            booking.setRoomTypeId(roomTypeId);
            booking.setRoomName(room.getRoomName());
            booking.setSpecialRequests(specialRequests);
            booking.setTotalNights(totalNights);
            booking.setTotalAmount(totalAmount);
            booking.setBookingStatus("CONFIRMED");

            for (int attempt = 0; attempt < 5; attempt++) {
                booking.setBookingReference(generateReference(checkIn));
                Savepoint savepoint = null;
                try {
                    savepoint = connection.setSavepoint("booking_insert_" + attempt);
                    bookingDAO.insertBooking(connection, booking);
                    connection.commit();
                    request.setAttribute("booking", booking);
                    request.getRequestDispatcher("/confirmation.jsp").forward(request, response);
                    return;
                } catch (SQLException exception) {
                    if (!"23505".equals(exception.getSQLState())) {
                        throw exception;
                    }
                    if (savepoint != null) {
                        connection.rollback(savepoint);
                    }
                }
            }
            connection.rollback();
            forwardWithError(request, response,
                    "A unique booking reference could not be generated. Please try again.");
        } catch (SQLException exception) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
            }
            getServletContext().log("Booking could not be completed due to a database error.", exception);
            forwardWithError(request, response,
                    "Booking could not be completed due to a database error. Please try again.");
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException exception) {
                    getServletContext().log("Failed to close the booking database connection.", exception);
                }
            }
        }
    }

    private String generateReference(LocalDate checkIn) {
        int suffix = random.nextInt(10000);
        return String.format("HBM-%s-%04d", checkIn.toString().replace("-", ""), suffix);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private void forwardWithError(HttpServletRequest request, HttpServletResponse response,
                                  String message) throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/booking.jsp").forward(request, response);
    }
}
