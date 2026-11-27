<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ page import="com.hotel.dao.RoomDAO" %>
<%@ page import="com.hotel.model.RoomType" %>
<%@ page import="java.util.List" %>
<%
    try {
        pageContext.setAttribute("rooms", new RoomDAO().getAllRoomTypes());
    } catch (java.sql.SQLException exception) {
        application.log("Unable to load room types for the home page.", exception);
        pageContext.setAttribute("roomError",
                "Room information is unavailable. Start PostgreSQL and verify DB_URL, DB_USER, and DB_PASSWORD.");
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Grand Horizon Hotel</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="navbar">
    <a class="brand" href="${pageContext.request.contextPath}/index.jsp">
        <span class="brand-mark">GH</span>
        <span><strong>GRAND HORIZON</strong><small>HOTEL</small></span>
    </a>
    <nav>
        <a class="active" href="${pageContext.request.contextPath}/index.jsp">Home</a>
        <a href="${pageContext.request.contextPath}/rooms.jsp">Rooms</a>
        <a href="${pageContext.request.contextPath}/my-booking.jsp">My Booking</a>
    </nav>
    <a class="nav-button" href="${pageContext.request.contextPath}/booking.jsp">Book Your Stay</a>
</header>

<main>
    <section class="hero">
        <div class="hero-content">
            <p class="eyebrow">A refined stay in every moment</p>
            <h1>Experience elevated hospitality</h1>
            <p>Discover spacious comfort, thoughtful service, and timeless elegance at Grand Horizon Hotel.</p>
            <a class="primary-button" href="${pageContext.request.contextPath}/booking.jsp">Book Your Stay</a>
        </div>
    </section>

    <section class="section">
        <div class="section-heading">
            <p class="eyebrow">Stay with distinction</p>
            <h2>Our Rooms &amp; Suites</h2>
        </div>
        <c:if test="${not empty roomError}">
            <p class="alert error"><c:out value="${roomError}"/></p>
        </c:if>
        <div class="room-grid">
            <c:forEach var="room" items="${rooms}" begin="0" end="2">
                <article class="room-card">
                    <div class="room-visual ${room.id % 3 == 1 ? 'room-standard' : (room.id % 3 == 2 ? 'room-deluxe' : 'room-suite')}">
                        <span><c:out value="${room.roomName}"/></span>
                    </div>
                    <div class="room-card-body">
                        <h3><c:out value="${room.roomName}"/></h3>
                        <p><c:out value="${room.description}"/></p>
                        <div class="room-meta">
                            <strong>₹<fmt:formatNumber value="${room.pricePerNight}" maxFractionDigits="0"/></strong>
                            <span>Up to <c:out value="${room.maxGuests}"/> guests</span>
                        </div>
                        <a class="text-link" href="${pageContext.request.contextPath}/booking.jsp?roomType=${room.id}">Book Now &rarr;</a>
                    </div>
                </article>
            </c:forEach>
        </div>
    </section>

    <section class="amenities">
        <div class="section-heading">
            <p class="eyebrow">Everything you need</p>
            <h2>Hotel Facilities</h2>
        </div>
        <div class="amenity-grid">
            <article><span>24</span><h3>Front Desk</h3><p>Assistance available around the clock.</p></article>
            <article><span>Wi</span><h3>High-Speed Wi-Fi</h3><p>Stay connected throughout the hotel.</p></article>
            <article><span>24</span><h3>Room Service</h3><p>Comfort and dining delivered to your door.</p></article>
            <article><span>CC</span><h3>Concierge</h3><p>Personal support for a seamless stay.</p></article>
        </div>
    </section>
</main>

<footer>
    <div class="brand footer-brand"><span class="brand-mark">GH</span><span><strong>GRAND HORIZON</strong><small>HOTEL</small></span></div>
    <p>&copy; 2026 Grand Horizon Hotel. All rights reserved.</p>
</footer>
</body>
</html>
