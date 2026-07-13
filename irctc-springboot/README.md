# IRCTC Railway Reservation System - Spring Boot

A complete Spring Boot web application for railway ticket booking with REST API backend and modern HTML/JS frontend.

## Features

- **User Authentication**: Login with captcha, registration with auto-generated User ID
- **Train Search**: Search trains by source and destination stations
- **Seat Availability**: Real-time availability check (Available, RAC, WL, Regret)
- **Booking**: Multi-passenger booking with class selection, quota, meal options
- **Payment**: Payment processing with summary
- **E-Ticket**: Generate and display electronic tickets
- **PNR Status**: Check booking status by PNR number
- **Cancellation**: Cancel tickets with refund calculation
- **Train Schedule**: View complete train routes and timings
- **User Profile**: View profile and booking history

## Tech Stack

- **Backend**: Spring Boot 3.2, JDBC Template, MySQL
- **Frontend**: HTML5, CSS3, Vanilla JavaScript (SPA)
- **Database**: MySQL 8.0
- **Connection Pool**: HikariCP
- **Template Engine**: Thymeleaf

## Project Structure

```
irctc-springboot/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/example/irctc/
│   │   │   ├── IrctcApplication.java
│   │   │   ├── config/
│   │   │   │   ├── DatabaseConfig.java
│   │   │   │   └── DatabaseInitializer.java
│   │   │   ├── controller/
│   │   │   │   ├── MainController.java
│   │   │   │   └── ApiController.java
│   │   │   ├── model/
│   │   │   │   ├── User.java
│   │   │   │   ├── Train.java
│   │   │   │   ├── Route.java
│   │   │   │   ├── Booking.java
│   │   │   │   ├── Passenger.java
│   │   │   │   └── SeatAvailability.java
│   │   │   ├── dto/
│   │   │   │   ├── LoginRequest.java
│   │   │   │   ├── RegisterRequest.java
│   │   │   │   ├── TrainSearchRequest.java
│   │   │   │   ├── BookingRequest.java
│   │   │   │   ├── PassengerRequest.java
│   │   │   │   ├── PaymentRequest.java
│   │   │   │   └── PnrRequest.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── TrainRepository.java
│   │   │   │   └── BookingRepository.java
│   │   │   └── service/
│   │   │       ├── UserService.java
│   │   │       ├── TrainService.java
│   │   │       └── BookingService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── templates/
│   │       │   └── index.html
│   │       └── static/
│   │           ├── css/
│   │           │   └── style.css
│   │           └── js/
│   │               └── app.js
```

## Prerequisites

1. Java 17 or higher
2. Maven 3.6+
3. MySQL 8.0+ running on localhost:3306
4. MySQL user `root` with password `tiger` (or update `application.properties`)

## Setup Instructions

### 1. Create MySQL Database

```sql
CREATE DATABASE irctc_db;
```

### 2. Update Database Credentials (if needed)

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/irctc_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=tiger
```

### 3. Build and Run

```bash
# Navigate to project directory
cd irctc-springboot

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

### 4. Access the Application

Open your browser and navigate to: **http://localhost:8080**

## API Endpoints

### Authentication
- `POST /api/captcha` - Generate captcha
- `POST /api/login` - User login
- `POST /api/register` - User registration
- `GET /api/generate-userid` - Generate random user ID

### Trains
- `GET /api/stations` - Get all stations
- `POST /api/trains/search` - Search trains by route
- `GET /api/trains` - Get all trains
- `GET /api/trains/{trainId}/schedule` - Get train schedule
- `GET /api/trains/{trainId}/availability` - Check seat availability

### Booking
- `POST /api/booking` - Create booking (requires X-User-Id header)
- `GET /api/booking/{pnr}` - Get booking details
- `GET /api/user/bookings` - Get user's bookings (requires X-User-Id header)
- `DELETE /api/booking/{pnr}` - Cancel booking (requires X-User-Id header)

### User
- `GET /api/user/profile` - Get user profile (requires X-User-Id header)

## Default Train Data

The application auto-populates 10 trains with routes:
1. Rewanchal Express (12186) - Rewa to Bhopal
2. Vande Bharat Express (20171) - Rani Kamlapati to Hazrat Nizamuddin
3. Shatabdi Express (12001) - Rani Kamlapati to New Delhi
4. Avantika Express (12962) - Indore to Mumbai Central
5. Punjab Mail (12137) - Mumbai CSMT to Firozpur
6. Dakshin Express (12721) - Hyderabad to Hazrat Nizamuddin
7. Grand Trunk Express (12615) - Chennai Central to New Delhi
8. Karnataka Express (12627) - Bengaluru to New Delhi
9. Shiv Ganga Express (12559) - Banaras to New Delhi
10. Jabalpur Intercity (11702) - Rewa to Jabalpur

## Key Features Implemented

### Fare Calculation
- Distance-based fare calculation
- Class-based rates (AC, Sleeper, General)
- Quota surcharges (Tatkal, Premium Tatkal)
- Concessions (Divyangjan 50%, Ladies 25%, Senior Citizen 40-60%)
- Minimum fare enforcement

### Seat Allocation
- Automatic seat allocation (CNF, RAC, WL)
- Coach-based numbering (A1-1, S2-5, etc.)
- RAC and WL limits (10 RAC, 20 WL per class)
- Real-time availability tracking

### Booking Flow
1. Search trains by route and date
2. Select train, class, quota, preferences
3. Enter passenger details (up to 6 passengers)
4. Review payment summary
5. Confirm booking and generate PNR
6. Display E-Ticket

## Notes

- The application uses session-based user tracking via `X-User-Id` header
- All database operations use JDBC Template with RowMappers
- Transaction management is enabled for booking operations
- Sample data is auto-inserted on first run
- The frontend is a Single Page Application (SPA) using vanilla JavaScript
