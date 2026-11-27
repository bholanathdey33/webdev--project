<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Booking | Grand Horizon Hotel</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="navbar">
    <a class="brand" href="${pageContext.request.contextPath}/index.jsp"><span class="brand-mark">GH</span><span><strong>GRAND HORIZON</strong><small>HOTEL</small></span></a>
    <nav><a href="${pageContext.request.contextPath}/index.jsp">Home</a><a href="${pageContext.request.contextPath}/rooms.jsp">Rooms</a><a class="active" href="${pageContext.request.contextPath}/my-booking.jsp">My Booking</a></nav>
</header>
<main class="form-page">
    <section class="retrieval-card">
        <p class="eyebrow">Guest services</p><h1>Retrieve Your Booking</h1>
        <p>Enter the booking reference provided after reservation.</p>
        <c:if test="${not empty errorMessage}">
            <p class="alert error" role="alert"><c:out value="${errorMessage}"/></p>
        </c:if>
        <form action="${pageContext.request.contextPath}/search-booking" method="post">
            <label>Booking Reference<input type="text" name="bookingReference" placeholder="HBM-YYYYMMDD-XXXX" required></label>
            <button class="primary-button" type="submit">Find Booking</button>
        </form>
    </section>
</main>
<footer><p>&copy; 2026 Grand Horizon Hotel</p></footer>
</body>
</html>
