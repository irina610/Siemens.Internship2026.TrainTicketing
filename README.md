# 🚆 Train Ticketing Application

A Spring Boot REST API for train ticket booking, route management, and journey planning.

\---

## 📋 Table of Contents

1. [Technologies](#technologies)
2. [Getting Started](#getting-started)
3. [Configuration](#configuration)
4. [Architecture](#architecture)
5. [API Reference](#api-reference)
6. [Examples (Input/Output)](#examples)
7. [Problem 2 – Seat Preferences](#problem-2)

\---

## Technologies

|Component|Technology|
|-|-|
|Language|Java 21|
|Framework|Spring Boot 3.2|
|Database|H2 (in-memory)|
|Email|Spring Mail + Mailtrap|
|Build|Maven|
|Testing|JUnit 5 + Mockito|

\---

## Getting Started

### Prerequisites

* Java 21+
* Maven 3.8+
* \### 4. Interactive API Documentation (Swagger)
* Once the app is running, you can access the \*\*Swagger UI\*\* to test all functionalities (Client \& Admin) directly from your browser:
* 👉 \*\*http://localhost:8080/swagger-ui/index.html\*\*

### 1\. Clone / open the project in IntelliJ

Open IntelliJ → **File → Open** → select the `train-ticketing` folder.  
IntelliJ will auto-import the Maven project.

### 2\. Configure email (Mailtrap)

Register for a free account at [mailtrap.io](https://mailtrap.io), then open
`src/main/resources/application.properties` and fill in:

```properties
spring.mail.username=YOUR\_MAILTRAP\_USERNAME
spring.mail.password=YOUR\_MAILTRAP\_PASSWORD
```

> \*\*Note:\*\* The app still runs without valid credentials — mail errors are
> caught and logged; they do \*\*not\*\* crash the application.

### 3\. Run

```bash
mvn spring-boot:run
```

Or press the green ▶ button in IntelliJ on `TrainTicketingApplication`.

The server starts on **http://localhost:8080**.

### 4\. View the H2 console (optional)

Open http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:mem:traindb`  Username: `sa`  Password: *(empty)*

### 5\. Run tests

```bash
mvn test
```

\---

## Configuration

All settings are in `src/main/resources/application.properties`.

|Key|Default|Description|
|-|-|-|
|`server.port`|8080|HTTP port|
|`app.admin.username`|`admin`|Admin header username|
|`app.admin.password`|`admin123`|Admin header password|
|`app.mail.from`|`noreply@trainticket.com`|From address for emails|
|`spring.mail.\*`|—|Mailtrap SMTP settings|

\---

## Architecture

```
com.trainticket
├── algorithm/      BFS route-search graph algorithm
├── config/         Spring beans + sample data loader
├── controller/     REST endpoints
├── dto/            Request / Response DTOs
├── exception/      Custom exceptions + global handler
├── model/          JPA entities (Train, Station, Route, Booking)
├── repository/     Spring Data JPA repositories
└── service/        Business logic
```

### How the BFS works

The train network is modelled as a **directed graph**:

* **Nodes** = Stations
* **Edges** = Route legs (`Cluj → Brasov` on train IC 501)

`RouteSearchAlgorithm.findRoutes()` performs BFS starting at the origin
station. It explores all outgoing legs layer by layer (direct → 1 transfer
→ 2 transfers …) until it reaches the destination or exhausts the graph.
Results are sorted by number of legs (fewest first).

### Pre-loaded sample data

On startup `DataInitializer` creates:

```
Stations: Cluj-Napoca (1), Brasov (2), Bucuresti Nord (3), Sinaia (4), Timisoara Nord (5)

Trains:
  IC 501  Cluj → Brasov → Bucuresti  08:00–14:30  cap 120  €45
  IC 502  Timisoara → Cluj           07:00–10:00  cap 100  €35
  R 201   Brasov → Sinaia            09:00–09:45   cap  60  €18
```

\---

## API Reference

### Authentication for admin endpoints

All admin endpoints require two HTTP headers:

```
X-Admin-Username: admin
X-Admin-Password: admin123
```

### Endpoints overview

|Method|URL|Auth|Description|
|-|-|-|-|
|GET|`/api/stations`|—|List all stations|
|POST|`/api/stations`|Admin|Create station|
|PUT|`/api/stations/{id}`|Admin|Update station|
|DELETE|`/api/stations/{id}`|Admin|Delete station|
|GET|`/api/trains`|—|List all trains|
|POST|`/api/trains`|Admin|Create train|
|PUT|`/api/trains/{id}`|Admin|Update train|
|DELETE|`/api/trains/{id}`|Admin|Delete train|
|PATCH|`/api/trains/{id}/delay`|Admin|Set delay + notify customers|
|GET|`/api/trains/{id}/bookings`|Admin|View all bookings for a train|
|POST|`/api/bookings`|—|Book tickets|
|GET|`/api/bookings/reference/{ref}`|—|Get booking by reference|
|GET|`/api/bookings/customer?email=`|—|Get bookings by customer email|
|GET|`/api/journeys/search`|—|Find journeys between stations|
|POST|`/api/admin/routes`|Admin|Create/replace train route|
|GET|`/api/admin/routes`|Admin|List all route legs|
|DELETE|`/api/admin/routes/{id}`|Admin|Delete a route leg|
|DELETE|`/api/admin/routes/trains/{id}`|Admin|Delete all routes for a train|

\---

## Examples

All examples use `curl`. Replace IDs if your database differs.

\---

### 🚉 Station Management

#### Create a station (admin)

```bash
curl -X POST http://localhost:8080/api/stations \\
  -H "Content-Type: application/json" \\
  -H "X-Admin-Username: admin" \\
  -H "X-Admin-Password: admin123" \\
  -d '{"name": "Constanta", "city": "Constanta"}'
```

**Response 201:**

```json
{
  "id": 6,
  "name": "Constanta",
  "city": "Constanta"
}
```

#### List all stations

```bash
curl http://localhost:8080/api/stations
```

**Response 200:**

```json
\[
  { "id": 1, "name": "Cluj-Napoca",    "city": "Cluj-Napoca" },
  { "id": 2, "name": "Brasov",         "city": "Brasov" },
  { "id": 3, "name": "Bucuresti Nord", "city": "Bucuresti" },
  { "id": 4, "name": "Sinaia",         "city": "Sinaia" },
  { "id": 5, "name": "Timisoara Nord", "city": "Timisoara" }
]
```

\---

### 🚂 Train Management

#### Create a train (admin)

```bash
curl -X POST http://localhost:8080/api/trains \\
  -H "Content-Type: application/json" \\
  -H "X-Admin-Username: admin" \\
  -H "X-Admin-Password: admin123" \\
  -d '{
    "trainNumber": "IC 701",
    "trainName": "InterCity Dobrogea",
    "capacity": 150,
    "departureTime": "06:30:00",
    "arrivalTime": "12:45:00",
    "basePrice": 55.0,
    "windowSeats": 30,
    "aisleSeats": 30,
    "windowSeatSurcharge": 10.0,
    "aisleSeatSurcharge": 5.0
  }'
```

**Response 201:**

```json
{
  "id": 4,
  "trainNumber": "IC 701",
  "trainName": "InterCity Dobrogea",
  "capacity": 150,
  "availableSeats": 150,
  "departureTime": "06:30:00",
  "arrivalTime": "12:45:00",
  "delayed": false,
  "delayMinutes": 0,
  "delayReason": null,
  "basePrice": 55.0,
  "windowSeats": 30,
  "aisleSeats": 30,
  "windowSeatSurcharge": 10.0,
  "aisleSeatSurcharge": 5.0
}
```

#### Set a delay and notify customers (admin)

```bash
curl -X PATCH http://localhost:8080/api/trains/1/delay \\
  -H "Content-Type: application/json" \\
  -H "X-Admin-Username: admin" \\
  -H "X-Admin-Password: admin123" \\
  -d '{"delayMinutes": 45, "delayReason": "Technical issue at Brasov station"}'
```

**Response 200:** updated train JSON with `delayed: true`.  
**Email sent** to every customer who has a booking on this train.

\---

### 🗺 Route Management

#### Create a route (admin)

Assign the ordered stop sequence for a train.  
`stationIds` = \[departure, intermediate…, final]

```bash
curl -X POST http://localhost:8080/api/admin/routes \\
  -H "Content-Type: application/json" \\
  -H "X-Admin-Username: admin" \\
  -H "X-Admin-Password: admin123" \\
  -d '{"trainId": 4, "stationIds": \[3, 6]}'
```

**Response 201:**

```json
\[
  {
    "id": 5,
    "trainNumber": "IC 701",
    "departureStation": "Bucuresti Nord",
    "arrivalStation": "Constanta",
    "stopOrder": 0
  }
]
```

\---

### 🔍 Journey Search (BFS)

#### Direct journey — Cluj → Brasov

```bash
curl "http://localhost:8080/api/journeys/search?departureStationId=1\&arrivalStationId=2"
```

**Response 200:**

```json
\[
  {
    "legs": \[
      {
        "trainNumber": "IC 501",
        "trainName": "InterCity Ardeal",
        "fromStation": "Cluj-Napoca",
        "toStation": "Brasov",
        "departureTime": "08:00:00",
        "arrivalTime": "14:30:00",
        "delayed": false,
        "delayMinutes": 0
      }
    ],
    "requiresTransfer": false,
    "totalLegs": 1,
    "originStation": "Cluj-Napoca",
    "destinationStation": "Brasov",
    "overallDeparture": "08:00:00",
    "overallArrival": "14:30:00"
  }
]
```

#### Journey with transfer — Timisoara → Bucuresti (2 transfers)

```bash
curl "http://localhost:8080/api/journeys/search?departureStationId=5\&arrivalStationId=3"
```

**Response 200:**

```json
\[
  {
    "legs": \[
      {
        "trainNumber": "IC 502",
        "fromStation": "Timisoara Nord",
        "toStation": "Cluj-Napoca",
        "departureTime": "07:00:00",
        "arrivalTime": "10:00:00",
        "delayed": false,
        "delayMinutes": 0
      },
      {
        "trainNumber": "IC 501",
        "fromStation": "Cluj-Napoca",
        "toStation": "Brasov",
        "departureTime": "08:00:00",
        "arrivalTime": "14:30:00",
        "delayed": false,
        "delayMinutes": 0
      },
      {
        "trainNumber": "IC 501",
        "fromStation": "Brasov",
        "toStation": "Bucuresti Nord",
        "departureTime": "08:00:00",
        "arrivalTime": "14:30:00",
        "delayed": false,
        "delayMinutes": 0
      }
    ],
    "requiresTransfer": true,
    "totalLegs": 3,
    "originStation": "Timisoara Nord",
    "destinationStation": "Bucuresti Nord"
  }
]
```

#### No route exists

```bash
curl "http://localhost:8080/api/journeys/search?departureStationId=2\&arrivalStationId=5"
```

**Response 404:**

```json
{
  "status": 404,
  "message": "No route found between 'Brasov' and 'Timisoara Nord'. Stations may not be connected, even with transfers.",
  "timestamp": "2024-01-15T10:30:00"
}
```

\---

### 🎫 Booking Tickets

#### Book 2 standard tickets

```bash
curl -X POST http://localhost:8080/api/bookings \\
  -H "Content-Type: application/json" \\
  -d '{
    "customerName": "Ion Popescu",
    "customerEmail": "ion@example.com",
    "numberOfTickets": 2,
    "trainId": 1,
    "departureStationId": 1,
    "arrivalStationId": 3,
    "seatType": "STANDARD"
  }'
```

**Response 201:**

```json
{
  "id": 1,
  "bookingReference": "BK-1705312345678",
  "customerName": "Ion Popescu",
  "customerEmail": "ion@example.com",
  "numberOfTickets": 2,
  "trainNumber": "IC 501",
  "trainName": "InterCity Ardeal",
  "departureStation": "Cluj-Napoca",
  "arrivalStation": "Bucuresti Nord",
  "departureTime": "08:00:00",
  "arrivalTime": "14:30:00",
  "seatType": "STANDARD",
  "totalPrice": 90.0,
  "bookingTime": "2024-01-15T10:31:00"
}
```

**Email sent** to `ion@example.com` with booking details.

#### Attempt to overbook (error case)

```bash
curl -X POST http://localhost:8080/api/bookings \\
  -H "Content-Type: application/json" \\
  -d '{
    "customerName": "Maria Ionescu",
    "customerEmail": "maria@example.com",
    "numberOfTickets": 200,
    "trainId": 1,
    "departureStationId": 1,
    "arrivalStationId": 3,
    "seatType": "STANDARD"
  }'
```

**Response 409:**

```json
{
  "status": 409,
  "message": "Cannot book 200 tickets. Only 118 seats available on train IC 501.",
  "timestamp": "2024-01-15T10:32:00"
}
```

#### Get booking by reference

```bash
curl http://localhost:8080/api/bookings/reference/BK-1705312345678
```

#### Get all bookings by customer email

```bash
curl "http://localhost:8080/api/bookings/customer?email=ion@example.com"
```

\---

### 👑 Admin: View all bookings for a train

```bash
curl http://localhost:8080/api/trains/1/bookings \\
  -H "X-Admin-Username: admin" \\
  -H "X-Admin-Password: admin123"
```

**Response 200:** array of BookingResponse objects.

\---

### ❌ Unauthorized access

```bash
curl http://localhost:8080/api/trains/1/bookings
```

**Response 401:**

```json
{
  "status": 401,
  "message": "Invalid or missing admin credentials. Provide X-Admin-Username and X-Admin-Password headers.",
  "timestamp": "2024-01-15T10:35:00"
}
```

\---

## Problem 2 — Seat Preferences

Customers can choose their **seat type** when booking, paying a surcharge:

|Seat Type|Extra Cost|
|-|-|
|STANDARD|€0|
|WINDOW|configurable per train (default +€5)|
|AISLE|configurable per train (default +€2)|

The system tracks how many window/aisle seats each train has and prevents
over-booking of each type independently.

#### Book a window seat (Problem 2)

```bash
curl -X POST http://localhost:8080/api/bookings \\
  -H "Content-Type: application/json" \\
  -d '{
    "customerName": "Elena Popa",
    "customerEmail": "elena@example.com",
    "numberOfTickets": 1,
    "trainId": 1,
    "departureStationId": 1,
    "arrivalStationId": 2,
    "seatType": "WINDOW"
  }'
```

**Response 201:**

```json
{
  "bookingReference": "BK-1705312345999",
  "customerName": "Elena Popa",
  "numberOfTickets": 1,
  "seatType": "WINDOW",
  "totalPrice": 53.0
}
```

Price = base €45 + window surcharge €8 = **€53**.

\---

## Error Codes Summary

|HTTP|Meaning|
|-|-|
|200|OK|
|201|Created|
|204|No Content (delete)|
|400|Bad Request / Validation error|
|401|Missing or wrong admin credentials|
|404|Resource or route not found|
|409|Overbooking conflict|
|500|Unexpected server error|



