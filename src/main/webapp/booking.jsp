<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ page import="com.hotel.dao.RoomDAO" %>
<%
    java.time.LocalDate minimumCheckIn = java.time.LocalDate.now();
    pageContext.setAttribute("minimumCheckIn", minimumCheckIn.toString());
    pageContext.setAttribute("minimumCheckOut", minimumCheckIn.plusDays(1).toString());
    try {
        pageContext.setAttribute("rooms", new RoomDAO().getAllRoomTypes());
    } catch (java.sql.SQLException exception) {
        application.log("Unable to load room types for the booking page.", exception);
        pageContext.setAttribute("roomError",
                "Room options are unavailable. Start PostgreSQL and verify DB_URL, DB_USER, and DB_PASSWORD.");
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Book Your Stay | Grand Horizon Hotel</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="navbar">
    <a class="brand" href="${pageContext.request.contextPath}/index.jsp"><span class="brand-mark">GH</span><span><strong>GRAND HORIZON</strong><small>HOTEL</small></span></a>
    <nav><a href="${pageContext.request.contextPath}/index.jsp">Home</a><a href="${pageContext.request.contextPath}/rooms.jsp">Rooms</a><a href="${pageContext.request.contextPath}/my-booking.jsp">My Booking</a></nav>
</header>
<main class="form-page">
    <section class="booking-panel">
        <div class="booking-heading"><p class="eyebrow">Reserve your stay</p><h1>Booking Request</h1><p>Select your preferred room and travel dates.</p></div>
        <c:if test="${not empty errorMessage}">
            <p class="alert error" role="alert"><c:out value="${errorMessage}"/></p>
        </c:if>
        <c:if test="${not empty roomError}">
            <p class="alert error" role="alert"><c:out value="${roomError}"/></p>
        </c:if>
        <form id="bookingForm" action="${pageContext.request.contextPath}/booking" method="post" novalidate>
            <div class="form-grid">
                <label>Customer Name<input type="text" name="customerName" value="<c:out value='${param.customerName}'/>" required></label>
                <label>Email Address<input type="email" name="email" value="<c:out value='${param.email}'/>" required></label>
                <label>Phone Number<input type="tel" name="phone" value="<c:out value='${param.phone}'/>" pattern="[0-9]{10}" maxlength="10" required></label>
                <label>Room Type
                    <select name="roomType" required>
                        <option value="">Select a room</option>
                        <c:forEach var="room" items="${rooms}">
                            <option value="${room.id}" <c:if test="${param.roomType == room.id}">selected</c:if>>
                                <c:out value="${room.roomName}"/> - ₹<fmt:formatNumber value="${room.pricePerNight}" maxFractionDigits="0"/> / night
                            </option>
                        </c:forEach>
                    </select>
                </label>
                <label>Check-in Date<input type="date" name="checkIn" id="checkIn" min="${minimumCheckIn}" value="<c:out value='${param.checkIn}'/>" required></label>
                <label>Check-out Date<input type="date" name="checkOut" id="checkOut" min="${minimumCheckOut}" value="<c:out value='${param.checkOut}'/>" required></label>
                <label>Number of Guests<input type="number" name="guests" min="1" value="<c:out value='${empty param.guests ? 1 : param.guests}'/>" required></label>
                <label>Number of Rooms<input type="number" name="numberOfRooms" min="1" value="<c:out value='${empty param.numberOfRooms ? 1 : param.numberOfRooms}'/>" required></label>
                <label class="full-width">Special Requests<textarea name="specialRequests" rows="4" placeholder="Any requests or preferences?"><c:out value="${param.specialRequests}"/></textarea></label>
            </div>
            <p id="formError" class="alert error" role="alert" hidden></p>
            <button class="primary-button submit-button" type="submit" <c:if test="${not empty roomError}">disabled</c:if>>Submit Booking</button>
        </form>
    </section>
</main>
<footer><p>&copy; 2026 Grand Horizon Hotel</p></footer>
<script src="${pageContext.request.contextPath}/js/validate.js"></script>
</body>
</html>
