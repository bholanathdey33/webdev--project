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
DB_URL=jdbc:postgresql://<database-host>:5432/hotel_booking_db
DB_USER=your_postgresql_user
DB_PASSWORD=your_postgresql_password
```

PostgreSQL must be running, and the schema and seed data must be applied before room listings and bookings are available. If the database cannot be reached, the room pages display a setup message and booking submission is disabled.

All three variables are required; the application does not fall back to a local database. For local PostgreSQL, set the host in `DB_URL` to `localhost` explicitly.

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
docker run -p 8080:10000 ^
  -e DB_URL="jdbc:postgresql://host.docker.internal:5432/hotel_booking_db" ^
  -e DB_USER="postgres" ^
  -e DB_PASSWORD="your_password" ^
  grand-horizon-hotel
```

Open `http://localhost:8080/`.

## Render Deployment

The root `render.yaml` defines a Docker web service and a private Render PostgreSQL database. The database connection values are injected by Render; no credentials are stored in the repository. `DB_URL` accepts Render's `postgres://` or `postgresql://` connection string as well as a JDBC URL used for local development. For PostgreSQL connection strings, the app converts the URL to JDBC format and uses `DB_USER` and `DB_PASSWORD` for authentication.

1. Push this repository to a Git provider and create a Blueprint in Render from that repository. This workspace has not been published or connected to Render.
2. Render supplies `PORT` to the web service (default `10000`); the Tomcat HTTP connector binds to that port. Do not set `PORT` to the Tomcat shutdown port. `DB_URL`, `DB_USER`, and `DB_PASSWORD` are wired to the private Render database by the Blueprint.
3. The application does not create database tables or room data automatically. Before using it, add your current IP temporarily to the database's IP allow list in Render, then use the database's **External Database URL** to apply the schema and seed data from a machine with `psql` installed:

   ```powershell
   $env:EXTERNAL_DATABASE_URL = "postgresql://user:password@host:port/database"
   psql $env:EXTERNAL_DATABASE_URL -f database/schema.sql
   psql $env:EXTERNAL_DATABASE_URL -f database/seed.sql
   Remove-Item Env:EXTERNAL_DATABASE_URL
   ```

4. Remove the temporary IP allow-list entry. The app connects to PostgreSQL over Render's private network. Keep the Render-provided `DB_URL`, `DB_USER`, and `DB_PASSWORD`; do not replace `DB_URL` with a localhost URL.

The Blueprint uses Render's free plans for evaluation. Free web services spin down when idle, and free PostgreSQL databases expire after 30 days. Upgrade both services to suitable paid plans before using this deployment for persistent or production data.
