# Sports Equipment Rental & Playground Booking System

A full-stack web application for renting sports equipment and booking playgrounds/courts,
built with **Spring Boot 3**, **Spring Data JPA**, **MySQL**, a **REST API**, and a
**HTML5 / CSS3 / Bootstrap 5 / Vanilla JavaScript** frontend. Built as a university
Computer Science group project to demonstrate clean architecture and full OOP principles
(Abstraction, Inheritance, Polymorphism, Encapsulation).

---

## Table of Contents

1. [Features](#features)
2. [Technology Stack](#technology-stack)
3. [Project Structure](#project-structure)
4. [Database Setup](#database-setup)
5. [Configuration](#configuration)
6. [Installation](#installation)
7. [Running the Backend](#running-the-backend)
8. [Running the Frontend](#running-the-frontend)
9. [API Documentation](#api-documentation)
10. [OOP Design Notes](#oop-design-notes)
11. [Screenshots](#screenshots)

---

## Features

- Customer details captured once on the Home Page and carried through the booking flow via `sessionStorage`.
- Two booking flows: **Equipment Rental** and **Playground/Court Booking**.
- A unified **My Bookings** dashboard showing every booking with a status badge and dynamically generated, state-aware action buttons.
- Action buttons are never hard-coded - they are generated from `GET /api/bookings/{id}/valid-transitions`, so an invalid action can never be shown.
- Polymorphic booking lifecycle engine built on an abstract `Booking` entity with two concrete subclasses.
- Centralised REST error handling with consistent JSON error responses.
- Responsive Bootstrap 5 UI with cards, badges, a loading spinner, and toast notifications for success/error feedback.

---

## Technology Stack

**Backend**
- Java 17
- Spring Boot 3
- Spring Data JPA (Hibernate)
- Maven
- Jackson
- REST API

**Database**
- MySQL
- Hibernate (auto schema generation via `ddl-auto=update`)

**Frontend**
- HTML5
- CSS3
- Bootstrap 5
- Vanilla JavaScript (`fetch()`, `async`/`await`)
- No frontend frameworks

---

## Project Structure

```
sports-booking-system/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/sportsbooking/
│       │   ├── SportsBookingApplication.java
│       │   ├── config/
│       │   │   └── CorsConfig.java
│       │   ├── controller/
│       │   │   └── BookingController.java
│       │   ├── dto/
│       │   │   ├── BookingRequestDTO.java
│       │   │   ├── BookingResponseDTO.java
│       │   │   ├── StatusUpdateDTO.java
│       │   │   └── ErrorResponseDTO.java
│       │   ├── entity/
│       │   │   ├── Booking.java            (abstract)
│       │   │   ├── EquipmentRental.java
│       │   │   ├── PlaygroundBooking.java
│       │   │   ├── BookingStatus.java      (enum)
│       │   │   ├── PaymentStatus.java      (enum)
│       │   │   └── BookingType.java        (enum)
│       │   ├── exception/
│       │   │   ├── InvalidTransitionException.java
│       │   │   ├── ResourceNotFoundException.java
│       │   │   ├── BookingValidationException.java
│       │   │   └── GlobalExceptionHandler.java
│       │   ├── repository/
│       │   │   └── TrackerRepository.java
│       │   ├── service/
│       │   │   └── BookingService.java
│       │   └── util/
│       │       ├── BookingMapper.java
│       │       └── AppConstants.java
│       └── resources/
│           └── application.properties
├── frontend/
│   ├── index.html
│   ├── select.html
│   ├── equipment-form.html
│   ├── playground-form.html
│   ├── my-bookings.html
│   ├── css/
│   │   └── style.css
│   ├── js/
│   │   ├── api.js
│   │   ├── customer.js
│   │   ├── equipment.js
│   │   ├── playground.js
│   │   ├── bookings.js
│   │   └── validation.js
│   └── assets/
└── README.md
```

---

## Database Setup

1. Install and start **MySQL** (8.0+ recommended).
2. No manual table creation is required - Hibernate generates the schema automatically
   (`spring.jpa.hibernate.ddl-auto=update`) using **Single Table Inheritance**:
   - Table: `bookings`
   - Discriminator column: `type` with values `EQUIPMENT` / `PLAYGROUND`
3. The datasource URL uses `createDatabaseIfNotExist=true`, so the `sports_booking_db`
   database itself will be created automatically on first run **as long as the MySQL
   user has permission to create databases**.

If you prefer to create the database manually:

```sql
CREATE DATABASE sports_booking_db;
```

---

## Configuration

Edit `backend/src/main/resources/application.properties` and update the datasource
credentials to match your local MySQL setup:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/sports_booking_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```

The backend runs on port `8080` by default (`server.port=8080`).

---

## Installation

### Prerequisites
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- A modern web browser
- (Optional) VS Code with the "Live Server" extension, or any static file server, to serve the frontend

### Clone / Extract
Extract the project zip, then you will have the `backend/` and `frontend/` folders described above.

---

## Running the Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

The API will start at `http://localhost:8080`. Confirm it's running by visiting:

```
http://localhost:8080/api/bookings
```

which should return `[]` on a fresh database.

---

## Running the Frontend

The frontend is a static HTML/CSS/JS site with no build step. Serve it with any static
file server, for example:

**Using VS Code Live Server**
1. Open the `frontend/` folder in VS Code.
2. Right-click `index.html` → "Open with Live Server".

**Using Python's built-in server**
```bash
cd frontend
python3 -m http.server 5500
```
Then open `http://localhost:5500` in your browser.

> **Note:** If your frontend runs on a different host/port than `http://localhost:8080`,
> the backend already allows cross-origin requests to `/api/**` from any origin (see
> `CorsConfig.java`), so no further changes are required. If you change the backend's
> port, update `API_BASE_URL` at the top of `frontend/js/api.js` accordingly.

---

## API Documentation

All endpoints are prefixed with `/api/bookings` and return JSON via `ResponseEntity`.

| Method | Endpoint                              | Description                                              |
|--------|----------------------------------------|------------------------------------------------------------|
| POST   | `/api/bookings`                       | Create a new booking (`bookingType`: `EQUIPMENT` or `PLAYGROUND`) |
| GET    | `/api/bookings`                       | List all bookings (optional `status` / `bookingType` query filters) |
| GET    | `/api/bookings/equipment`             | List only equipment rental bookings                        |
| GET    | `/api/bookings/playground`            | List only playground bookings                              |
| GET    | `/api/bookings/{id}`                  | Get a single booking by id                                  |
| GET    | `/api/bookings/{id}/valid-transitions`| Get the list of statuses this booking can legally move to next |
| PATCH  | `/api/bookings/{id}/status`           | Transition a booking to a new status (`{ "status": "..." }`) |
| PUT    | `/api/bookings/{id}`                  | Update a booking's mutable details                          |
| DELETE | `/api/bookings/{id}`                  | Permanently delete a booking record                         |

### Sample request - create an Equipment Rental

```http
POST /api/bookings
Content-Type: application/json

{
  "bookingType": "EQUIPMENT",
  "customerName": "John Smith",
  "customerContact": "john@example.com",
  "paymentStatus": "PENDING",
  "equipmentType": "Badminton Racket",
  "quantity": 2,
  "securityDeposit": 20.00,
  "expectedReturnDate": "2026-08-01"
}
```

### Sample request - create a Playground Booking

```http
POST /api/bookings
Content-Type: application/json

{
  "bookingType": "PLAYGROUND",
  "customerName": "Jane Doe",
  "customerContact": "+1 555 0100",
  "paymentStatus": "PENDING",
  "courtType": "Tennis Court",
  "timeSlot": "18:00",
  "durationHours": 2,
  "lightingCharges": 5.00
}
```

### Error response shape

Every error (validation, not-found, invalid transition, or unexpected) is returned in the
same consistent shape by `GlobalExceptionHandler`:

```json
{
  "timestamp": "2026-07-25T10:15:30",
  "status": 409,
  "error": "Conflict",
  "message": "Cannot transition booking [id=4] from status RESERVED to COMPLETED. Valid next states are: [CONFIRMED, CANCELLED]",
  "path": "/api/bookings/4/status"
}
```

---

## OOP Design Notes

- **Abstraction** - `Booking` is an abstract class that can never be instantiated directly; it defines the contract (`nextValidStates()`, `transitionTo()`) every booking must fulfil.
- **Inheritance** - `EquipmentRental` and `PlaygroundBooking` both extend `Booking` and share its persistence mapping via `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)` with `@DiscriminatorColumn(name = "type")`.
- **Polymorphism** - `nextValidStates()` is overridden differently by each subclass to encode its own lifecycle. `Booking.transitionTo()` calls this polymorphically and never uses `instanceof` to decide whether a transition is legal.
- **Encapsulation** - `status` has no public setter anywhere in the codebase. The only way to change it is `transitionTo(BookingStatus)`, which validates against `nextValidStates()` first and throws `InvalidTransitionException` if the move is illegal.

### Lifecycles

**Equipment Rental**
```
RESERVED -> PICKED_UP -> RETURNED_INSPECTED -> CLOSED
   |            |
   +--------> CANCELLED
```

**Playground Booking**
```
RESERVED -> CONFIRMED -> IN_PROGRESS -> COMPLETED
   |            |
   +--------> CANCELLED
```

---

## Screenshots

> Add screenshots of your running application here once available.

- `docs/screenshots/home-page.png` - Home Page (customer details form)
- `docs/screenshots/select-page.png` - Selection Page
- `docs/screenshots/equipment-form.png` - Equipment Rental form
- `docs/screenshots/playground-form.png` - Playground Booking form
- `docs/screenshots/my-bookings.png` - My Bookings dashboard with dynamic action buttons

---

## License

This project was built for educational purposes as part of a university Computer Science
group project.
