# 🚆 IRCTC Clone - Railway Reservation System

A full stack Railway Reservation System inspired by IRCTC, developed during my Java Full Stack Internship. Users can register, search trains, book tickets with multiple passengers, choose add-on facilities and track bookings using a PNR number. The application is backed by a normalized MySQL database (3NF) with realistic Indian railway data.

## 🚀 Features

- 🔐 User registration and login
- 🔍 Search trains by source, destination and date
- 🎫 Ticket booking with multiple passenger details
- 🧾 PNR generation and PNR status tracking
- 💺 Seat availability tracking (coach and seat-wise)
- 🏷️ Multiple classes: AC, Sleeper and General
- 🎟️ Quota support: General, Tatkal, Ladies and Senior Citizen
- 🛏️ Berth preference and meal option selection
- 🛡️ Travel insurance option
- ♿ Add-on facilities: extra baggage, WiFi, bedding, wheelchair assistance, retiring room
- ❌ Booking status management: Confirmed, Waitlist and Cancelled
- 💰 Distance-based fare calculation per class

## 🛠️ Tech Stack

**Backend**
- Java
- Spring Boot
- Spring Data JPA
- Maven

**Frontend**
- HTML5
- CSS3
- JavaScript

**Database**
- MySQL 8.x
- MySQL Connector/J

**Tools**
- Git and GitHub
- Postman
- MySQL Workbench
- VS Code

## 📸 Screenshots

### Home / Train Search
screenshots/Module_page.png

### Search Results
screenshots/Payment.png

### Ticket Booking
screenshots/Ticket_confirm.png

### My Bookings / PNR Status
screenshots/PNR_Check.png

## 🗄️ Database Design

**Database name:** `irctc_db` | **Tables:** 7 | **Sample records:** 190 | **Normalization:** 3NF

| # | Table | Purpose | Records |
|---|-------|---------|---------|
| 1 | `users` | Registered passenger accounts | 10 |
| 2 | `trains` | Train master data and fare per km | 12 |
| 3 | `routes` | Station-wise route of each train | 93 |
| 4 | `bookings` | Ticket bookings (PNR records) | 15 |
| 5 | `passengers` | Passenger details per booking | 25 |
| 6 | `seat_availability` | Coach and seat inventory | 20 |
| 7 | `facilities` | Add-on services and extra charges | 15 |

### 🔗 Table Relationships

```
users ────────< bookings >──────── trains ────────< routes
                  │                   │
          ┌───────┼────────┐          └────────< seat_availability
          │       │        │
     passengers facilities seat_availability
```

- One user can have many bookings
- One booking can have many passengers and many facilities
- One train has many routes (stations) and many seat records
- All foreign keys use `RESTRICT` on delete to avoid orphaned data

### 📊 Sample Data Highlights

- 🚄 Real trains: Rajdhani, Shatabdi, Duronto, Coromandel, Kerala Express and more
- 🗺️ Routes: New Delhi - Chennai, Howrah - Mumbai CST, Mumbai - Delhi, Yesvantpur - Delhi
- 📋 Bookings: 11 Confirmed, 2 Waitlist, 1 Cancelled

## 📂 Project Structure

```
IRCTC-Clone
│
├── src
│   └── main
│       ├── java/com/example/irctc
│       │   ├── controller    → handles web requests
│       │   ├── service       → business logic
│       │   ├── repository    → database access (JPA)
│       │   └── model         → entity classes
│       └── resources
│           └── application.properties
│
├── database
│   └── irctc_complete_insert.sql
│
├── screenshots
├── pom.xml
├── README.md
└── .gitignore
```

## ⚙️ Installation

**Prerequisites:** Java 17, Maven, MySQL 8.0+

**1. Clone the repository**

```
git clone https://github.com/adiid2395-ctrl/IRCTC-Clone.git
cd IRCTC-Clone
```

**2. Create the database**

```
CREATE DATABASE IF NOT EXISTS irctc_db;
USE irctc_db;
```

**3. Import schema and sample data**

```
mysql -u root -p irctc_db < database/irctc_complete_insert.sql
```

**4. Verify the setup**

```
SHOW TABLES;
SELECT COUNT(*) FROM trains;
```

**5. Configure `application.properties`**

```
spring.datasource.url=jdbc:mysql://localhost:3306/irctc_db
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

**6. Run the project**

```
mvn spring-boot:run
```

**7. Open in browser**

```
http://localhost:8080
```

## 🔎 Sample SQL Queries

**Bookings of a user with passenger details**

```
SELECT b.pnr, b.class_type, b.status, b.total_amount,
       p.name, p.age, p.gender, p.seat_number
FROM bookings b
JOIN passengers p ON b.pnr = p.pnr
WHERE b.user_id = 'USR001';
```

**Revenue per train**

```
SELECT t.train_name, SUM(b.total_amount) AS total_revenue,
       COUNT(b.pnr) AS total_bookings
FROM trains t
LEFT JOIN bookings b ON t.train_id = b.train_id
GROUP BY t.train_id;
```

## 📌 Main Modules

- User Authentication
- Train Search
- Ticket Booking
- Passenger Management
- PNR Status
- Seat Availability
- Add-on Facilities

## 🔮 Future Enhancements

- 💳 Payment gateway and transactions table
- 💸 Cancellation table with refund details
- 📋 RAC and waiting list queue management
- ⚙️ Triggers for automatic seat allocation
- 🔑 JWT authentication
- 🧪 Unit testing with JUnit and Mockito
- 🐳 Docker support and cloud deployment

## 👨‍💻 Author

**Aditya Kumar Dwivedi**
Java Full Stack Developer

- 📧 Email: adiid2395@gmail.com
- 💻 GitHub: [adiid2395-ctrl](https://github.com/adiid2395-ctrl)
- 💼 LinkedIn: [https://www.linkedin.com/in/aditya-kumar-dwivedi
](https://www.linkedin.com/in/aditya-kumar-dwivedi)
