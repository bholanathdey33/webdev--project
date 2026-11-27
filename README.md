# Grand Horizon Hotel - Hotel Booking Management System

A complete Maven WAR application for a hotel booking mini-project using Java 25 LTS, Jakarta Servlets, JSP, JDBC, PostgreSQL, and Apache Tomcat 10.1.

## Features

- Dynamic room categories loaded from PostgreSQL
- Server-side and client-side booking validation
- Date, guest, room, and inventory validation
- Overlapping-date room availability calculation
- Transactional booking inserts with room-row locking
- Unique `HBM-YYYYMMDD-XXXX` booking references
- Booking confirmation and booking reference retrieval
- Responsive navy, white, and gold hotel interface

## Prerequisites

- Java 25 LTS
- Apache Maven
- PostgreSQL
- Apache Tomcat 10.1
- Docker (optional)

## PostgreSQL Setup

Create a dedicated database role and database, then apply the schema and seed data:

```text
psql -U postgres -d postgres
CREATE ROLE hotel_app LOGIN;
\password hotel_app
CREATE DATABASE hotel_booking_db OWNER hotel_app;
\q
```

```bash
psql -U hotel_app -d hotel_booking_db -f database/schema.sql
psql -U hotel_app -d hotel_booking_db -f database/seed.sql
```

You can use another PostgreSQL server if you set the environment variables below.

## Database Configuration

Do not commit credentials. Configure these environment variables:

```text
DB_URL=jdbc:postgresql://localhost:5432/hotel_booking_db
DB_USER=your_postgresql_user
DB_PASSWORD=your_postgresql_password
```

PostgreSQL must be running, and the schema and seed data must be applied before room listings and bookings are available. If the database cannot be reached, the room pages display a setup message and booking submission is disabled.

Local defaults use `localhost:5432/hotel_booking_db` and PostgreSQL user `postgres`. The password variable is required for an account that needs one.

PowerShell example:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/hotel_booking_db"
$env:DB_USER="hotel_app"
$env:DB_PASSWORD="your_password"
```

## Build and Run

Build the WAR:

```bash
mvn clean package
```

The deployable artifact is `target/hotel-booking.war`.

Copy it to Tomcat:

```text
<TOMCAT_HOME>\webapps\ROOT.war
```

Set the database environment variables for the Tomcat process, start Tomcat, and open:

```text
http://localhost:8080/
```

Alternatively, copy the WAR to `<TOMCAT_HOME>\webapps\hotel-booking.war` and open `http://localhost:8080/hotel-booking/`.

## Docker

Build and run:

```bash
docker build -t grand-horizon-hotel .
docker run -p 8080:8080 ^
  -e DB_URL="jdbc:postgresql://host.docker.internal:5432/hotel_booking_db" ^
  -e DB_USER="postgres" ^
  -e DB_PASSWORD="your_password" ^
  grand-horizon-hotel
```

Open `http://localhost:8080/`.

## Render Deployment

1. Create a PostgreSQL database in Render.
2. Create a Docker Web Service from this repository.
3. Set `DB_URL`, `DB_USER`, and `DB_PASSWORD` in Render environment variables.
4. Run `database/schema.sql` and `database/seed.sql` against the Render PostgreSQL database.
5. Deploy the Docker service.

The application's Docker image expects environment variables and does not contain database credentials.
