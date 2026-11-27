<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Booking Details | Grand Horizon Hotel</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="navbar">
    <a class="brand" href="${pageContext.request.contextPath}/index.jsp"><span class="brand-mark">GH</span><span><strong>GRAND HORIZON</strong><small>HOTEL</small></span></a>
</header>
<main class="details-page">
    <section class="confirmation-card">
        <p class="eyebrow">Reservation details</p><h1>Your Booking</h1>
        <p class="reference">Booking Reference: <strong><c:out value="${booking.bookingReference}"/></strong></p>
        <dl class="details-grid">
            <div><dt>Customer Name</dt><dd><c:out value="${booking.customerName}"/></dd></div>
            <div><dt>Email</dt><dd><c:out value="${booking.email}"/></dd></div>
            <div><dt>Phone</dt><dd><c:out value="${booking.phone}"/></dd></div>
            <div><dt>Room Type</dt><dd><c:out value="${booking.roomName}"/></dd></div>
            <div><dt>Check-in</dt><dd><c:out value="${booking.checkIn}"/></dd></div>
            <div><dt>Check-out</dt><dd><c:out value="${booking.checkOut}"/></dd></div>
            <div><dt>Guests</dt><dd><c:out value="${booking.guests}"/></dd></div>
            <div><dt>Number of Rooms</dt><dd><c:out value="${booking.numberOfRooms}"/></dd></div>
            <div><dt>Total Nights</dt><dd><c:out value="${booking.totalNights}"/></dd></div>
            <div><dt>Total Amount</dt><dd>₹<fmt:formatNumber value="${booking.totalAmount}" minFractionDigits="2"/></dd></div>
            <div><dt>Status</dt><dd><span class="status"><c:out value="${booking.bookingStatus}"/></span></dd></div>
            <div><dt>Special Requests</dt><dd><c:out value="${empty booking.specialRequests ? 'None' : booking.specialRequests}"/></dd></div>
        </dl>
        <a class="primary-button" href="${pageContext.request.contextPath}/my-booking.jsp">Search Another Booking</a>
    </section>
</main>
</body>
</html>
