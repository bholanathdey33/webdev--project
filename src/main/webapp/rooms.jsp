<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ page import="com.hotel.dao.RoomDAO" %>
<%
    try {
        pageContext.setAttribute("rooms", new RoomDAO().getAllRoomTypes());
    } catch (java.sql.SQLException exception) {
        application.log("Unable to load room types for the rooms page.", exception);
        pageContext.setAttribute("roomError",
                "Room information is unavailable. Start PostgreSQL and verify DB_URL, DB_USER, and DB_PASSWORD.");
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rooms | Grand Horizon Hotel</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="navbar">
    <a class="brand" href="${pageContext.request.contextPath}/index.jsp"><span class="brand-mark">GH</span><span><strong>GRAND HORIZON</strong><small>HOTEL</small></span></a>
    <nav><a href="${pageContext.request.contextPath}/index.jsp">Home</a><a class="active" href="${pageContext.request.contextPath}/rooms.jsp">Rooms</a><a href="${pageContext.request.contextPath}/my-booking.jsp">My Booking</a></nav>
    <a class="nav-button" href="${pageContext.request.contextPath}/booking.jsp">Book Your Stay</a>
</header>
<main>
    <section class="page-banner"><p class="eyebrow">Exceptional comfort</p><h1>Rooms &amp; Suites</h1></section>
    <section class="section">
        <c:if test="${not empty roomError}"><p class="alert error"><c:out value="${roomError}"/></p></c:if>
        <div class="room-grid">
            <c:forEach var="room" items="${rooms}">
                <article class="room-card">
                    <div class="room-visual"><span><c:out value="${room.roomName}"/></span></div>
                    <div class="room-card-body">
                        <h3><c:out value="${room.roomName}"/></h3>
                        <p><c:out value="${room.description}"/></p>
                        <div class="room-meta"><strong>₹<fmt:formatNumber value="${room.pricePerNight}" maxFractionDigits="0"/> <small>/ night</small></strong><span>Up to <c:out value="${room.maxGuests}"/> guests</span></div>
                        <p class="inventory"><c:out value="${room.totalRooms}"/> rooms available in inventory</p>
                        <a class="primary-button small" href="${pageContext.request.contextPath}/booking.jsp?roomType=${room.id}">Book Now</a>
                    </div>
                </article>
            </c:forEach>
        </div>
    </section>
</main>
<footer><div class="brand footer-brand"><span class="brand-mark">GH</span><span><strong>GRAND HORIZON</strong><small>HOTEL</small></span></div><p>&copy; 2026 Grand Horizon Hotel. All rights reserved.</p></footer>
</body>
</html>
