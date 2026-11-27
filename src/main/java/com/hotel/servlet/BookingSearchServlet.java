package com.hotel.servlet;

import com.hotel.dao.BookingDAO;
import com.hotel.model.Booking;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/search-booking")
public class BookingSearchServlet extends HttpServlet {
    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String reference = request.getParameter("bookingReference");
        if (reference == null || reference.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Please enter a booking reference.");
            request.getRequestDispatcher("/my-booking.jsp").forward(request, response);
            return;
        }

        try {
            Booking booking = bookingDAO.findByReference(reference.trim());
            if (booking == null) {
                request.setAttribute("errorMessage",
                        "No booking was found for reference: " + reference.trim());
                request.getRequestDispatcher("/my-booking.jsp").forward(request, response);
            } else {
                request.setAttribute("booking", booking);
                request.getRequestDispatcher("/booking-details.jsp").forward(request, response);
            }
        } catch (SQLException exception) {
            getServletContext().log("Unable to retrieve booking details from the database.", exception);
            request.setAttribute("errorMessage",
                    "Booking details could not be retrieved due to a database error.");
            request.getRequestDispatcher("/my-booking.jsp").forward(request, response);
        }
    }
}
