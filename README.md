# Achi Salon: Booking & Management System

A booking system for a small beauty salon: customers sign up, pick a service and book a time; the owner confirms bookings and records payments from one admin dashboard.

> **Portfolio version.** Built as a freelance client project in 2026. The salon's name, services, prices and all people shown here are demo data ("Achi Salon" is a placeholder brand).

| Home | Booking |
|---|---|
| ![Home page with services](docs/screenshots/1-home.png) | ![Book an appointment](docs/screenshots/2-booking.png) |
| **My bookings** | **Admin dashboard** |
| ![Customer's bookings with status](docs/screenshots/3-my-bookings.png) | ![Admin bookings with status and payments](docs/screenshots/4-admin.png) |

## What it does

**Customers**
- Sign up and log in (JWT, no server session)
- Browse services and prices
- Book a date and time (only future dates are accepted)
- See their bookings and status (Pending / Confirmed / Completed / Cancelled), and cancel one

**Admin (salon owner)**
- See every booking and change its status
- Record a manual payment against a booking: GCash, bank transfer or cash, with a reference number
- Add, edit, deactivate and delete services

**Planned for phase 2 (not built):** online payments (PayMongo), loyalty points and coupons. The `points_balance` column exists but nothing uses it yet.

## Stack

- Java 17, Spring Boot 3.3, Spring Data JPA, Spring Security with JWT
- MySQL 8
- Plain HTML, CSS and JavaScript, served by Spring Boot from the same JAR
- Lombok, Maven, Dockerfile for container hosts (it ran on Railway)

## Project structure

```
src/main/java/com/kirito/salonapp/
  config/       SecurityConfig, DataSeeder (creates the admin account and demo services on first run)
  security/     JWT util, filter, UserDetailsService
  entity/       User, ServiceItem, Booking, Payment (+ enums)
  repository/   Spring Data JPA repositories
  dto/          Request and response objects
  service/      Business logic
  controller/   REST endpoints
  exception/    Central error handling
src/main/resources/
  application.properties   every secret comes from environment variables
  static/                  index, login, register, booking, my-bookings, admin pages + css/js
```

## Run it locally

1. **Create a database and user** in MySQL (pick your own password):
   ```sql
   CREATE DATABASE salon_demo;
   CREATE USER 'salon_demo'@'localhost' IDENTIFIED BY '<your-db-password>';
   GRANT ALL PRIVILEGES ON salon_demo.* TO 'salon_demo'@'localhost';
   ```
2. **Set the environment variables.** The app will not start without the three required ones.

   | Variable | Required | Purpose |
   |---|---|---|
   | `SPRING_DATASOURCE_PASSWORD` | ✅ | Password of the database user above |
   | `JWT_SECRET` | ✅ | Secret for signing login tokens, 32+ random characters |
   | `ADMIN_SEED_PASSWORD` | ✅ | Password for the admin account created on first run |
   | `SPRING_DATASOURCE_URL` | | Default: `jdbc:mysql://localhost:3306/salon_demo` |
   | `SPRING_DATASOURCE_USERNAME` | | Default: `salon_demo` |
   | `ADMIN_SEED_EMAIL` | | Default: `admin@achisalon.demo` |
   | `CORS_ALLOWED_ORIGINS` | | Default: `*` (same origin) |
   | `PORT` | | Default: `8080` |

3. **Build and run:**
   ```bash
   mvn -DskipTests package
   java -jar target/salon-app.jar
   ```
   Or open the folder in IntelliJ as a Maven project and run `SalonAppApplication` with the variables in its Run Configuration.
4. Open `http://localhost:8080`. Tables are created automatically, and the first run adds the admin account and 5 demo services.

## API

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/services`, `/api/services/{id}` | Public (active services only) |
| POST | `/api/bookings` | Customer |
| GET | `/api/bookings/my` | Customer |
| DELETE | `/api/bookings/{id}` | Owner of the booking or admin |
| GET/POST/PUT/DELETE | `/api/admin/services/**` | Admin |
| GET | `/api/admin/bookings` | Admin |
| PUT | `/api/admin/bookings/{id}/status` | Admin |
| POST | `/api/admin/payments` | Admin (manual GCash/Bank/Cash payment) |
| GET | `/api/admin/payments/booking/{bookingId}` | Admin |

Authenticated requests need `Authorization: Bearer <token>` from the login or register response.

## What I did on this project

Client interview, quotation and contract, database design, a two-phase roadmap, the backend and frontend, and deployment to a cloud host.
