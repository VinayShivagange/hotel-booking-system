# Hotel Booking System

A Spring Boot application for hotel room booking with hold and booking functionality.

Build a hold and Booking API that allows to book a room in hotel , A SQL database and ORM can be used postgres . 
The booking API would take in a hotelId , RoomId, and number of occupants . Every room can take a maximum of 4 occupants . 
the Hold API would block the room for 10 min . The book API converts the hold to a booking if the book API is not call in 10 mins the hold has to be released

## Features

- **Hold API**: Blocks a room for 10 minutes
- **Booking API**: Converts a hold to a confirmed booking
- **Automatic Hold Expiration**: Expired holds are automatically released
- **Validation**: Maximum 4 occupants per room
- **PostgreSQL Database**: Uses JPA/Hibernate ORM

## Prerequisites

- Java 17+
- Maven 3.6+
- PostgreSQL 12+

## Setup

### 1. Database Setup

```sql
CREATE DATABASE hotel_booking;
```

### 2. Configuration

Update `application.yml` with your PostgreSQL credentials:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/hotel_booking
    username: your_username
    password: your_password
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

## API Endpoints

### Hold API

#### Create Hold
```http
POST /api/holds
Content-Type: application/json

{
  "hotelId": 1,
  "roomId": 1,
  "numberOfOccupants": 2
}
```

**Response:**
```json
{
  "holdId": 1,
  "hotelId": 1,
  "roomId": 1,
  "roomNumber": "101",
  "numberOfOccupants": 2,
  "holdStartTime": "2024-01-15T10:00:00",
  "holdExpiryTime": "2024-01-15T10:10:00",
  "status": "ACTIVE",
  "message": "Hold is active. 10 minutes remaining"
}
```

#### Get Hold
```http
GET /api/holds/{holdId}
```

### Booking API

#### Create Booking
```http
POST /api/bookings
Content-Type: application/json

{
  "holdId": 1
}
```

**Response:**
```json
{
  "bookingId": 1,
  "holdId": 1,
  "hotelId": 1,
  "roomId": 1,
  "roomNumber": "101",
  "numberOfOccupants": 2,
  "bookingTime": "2024-01-15T10:05:00",
  "status": "CONFIRMED",
  "message": "Booking confirmed successfully"
}
```

#### Get Booking
```http
GET /api/bookings/{bookingId}
```

## Database Schema

### Hotels
- id (PK)
- name
- address
- city

### Rooms
- id (PK)
- room_number
- max_occupants (default: 4)
- hotel_id (FK)

### Room Holds
- id (PK)
- room_id (FK)
- number_of_occupants
- hold_start_time
- hold_expiry_time
- status (ACTIVE, EXPIRED, CONVERTED_TO_BOOKING)

### Bookings
- id (PK)
- room_id (FK)
- number_of_occupants
- booking_time
- hold_id (FK)
- status (CONFIRMED, CANCELLED)

## Business Rules

1. **Maximum Occupants**: Each room can accommodate maximum 4 occupants
2. **Hold Duration**: Holds expire after 10 minutes
3. **Hold to Booking**: A hold must be converted to booking within 10 minutes
4. **Room Availability**: A room cannot have multiple active holds simultaneously
5. **Automatic Cleanup**: Expired holds are automatically released every minute

## Testing

### Sample Test Flow

1. **Create Hold:**
```bash
curl -X POST http://localhost:8080/api/holds \
  -H "Content-Type: application/json" \
  -d '{
    "hotelId": 1,
    "roomId": 1,
    "numberOfOccupants": 2
  }'
```

2. **Convert Hold to Booking:**
```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "holdId": 1
  }'
```

3. **Check Hold Status:**
```bash
curl http://localhost:8080/api/holds/1
```

## Error Handling

The API returns appropriate HTTP status codes:
- `200 OK`: Successful GET request
- `201 CREATED`: Successful POST request
- `400 BAD_REQUEST`: Validation errors or business rule violations
- `500 INTERNAL_SERVER_ERROR`: Server errors

## Scheduled Tasks

The application includes a scheduled task that runs every minute to:
- Find expired holds
- Update their status to EXPIRED
- Release the room for new holds/bookings

## Future Enhancements

- Add check-in/check-out dates
- Room availability checking based on dates
- Payment integration
- Email notifications
- Cancellation API
- Booking history
