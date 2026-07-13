IRCTC Railway Reservation System - Database
A complete MySQL database schema and sample data setup for an Indian Railway Catering and Tourism Corporation (IRCTC) style railway reservation system.
________________________________________
Table of Contents
•	Project Overview
•	Technology Stack
•	Database Schema
•	Entity Relationship Diagram
•	Table Details
•	Sample Data Summary
•	Setup Instructions
•	Sample Queries
•	Foreign Key Relationships
•	Data Integrity
________________________________________
Project Overview
This project provides a production-ready MySQL database for managing: - User Registration & Authentication - Train Schedules & Routes - Seat Availability & Booking - Passenger Management - PNR Status Tracking - Add-on Facilities & Services
Designed to simulate real-world IRCTC functionality with proper normalization, foreign key constraints, and realistic Indian railway data.
________________________________________
Technology Stack
Component	Technology
Database	MySQL 8.x
Connector	MySQL Connector/J (mysql-connector-java-8.x.x.jar)
Schema Type	Relational (Normalized to 3NF)
Charset	utf8mb4
________________________________________
Database Schema
Database Name: irctc_db
Tables (7 Total)
#	Table Name	Purpose	Records
1	users	Registered passenger accounts	10
2	trains	Train master data	12
3	routes	Station-wise route mapping per train	93
4	bookings	Ticket bookings / PNR records	15
5	passengers	Individual passenger details per booking	25
6	seat_availability	Real-time seat inventory tracking	20
7	facilities	Add-on services & extra charges	15
Total Records: 190
________________________________________
Entity Relationship Diagram
                    +------------------+
                    |      users       |
                    |------------------|
                    | user_id (PK)     |
                    | password         |
                    | name             |
                    | email            |
                    | phone            |
                    | created_at       |
                    +--------+---------+
                             |
                             | 1
                             |
                    +--------v---------+
                    |     bookings     |
                    |------------------|
                    | pnr (PK)         |
                    | user_id (FK) ----+----> users
                    | train_id (FK) ---+----> trains
                    | class_type       |
                    | quota            |
                    | journey_date     |
                    | from_station     |
                    | to_station       |
                    | total_amount     |
                    | status           |
                    | meal_option      |
                    | berth_preference |
                    | insurance_opted  |
                    +--------+---------+
                             |
              +--------------+--------------+
              | 1                           | 1
    +---------v---------+         +----------v----------+
    |    passengers     |         |     facilities      |
    |-------------------|         |---------------------|
    | passenger_id (PK) |         | facility_id (PK)    |
    | pnr (FK) -------->|         | pnr (FK) ---------->|
    | name              |         | facility_type       |
    | age               |         | description         |
    | gender            |         | extra_charge        |
    | seat_status       |         +---------------------+
    | seat_number       |
    | is_disabled       |
    +-------------------+

    +-------------------+
    |      trains       |
    |-------------------|
    | train_id (PK)     |
    | train_name        |
    | train_number      |
    | start_station     |
    | end_station       |
    | departure_time    |
    | arrival_time      |
    | total_distance    |
    | ac_fare_per_km    |
    | sleeper_fare_per_km |
    | general_fare_per_km |
    | ac_coaches        |
    | sleeper_coaches   |
    | general_coaches   |
    | ac_seats_per_coach |
    | sleeper_seats_per_coach |
    | general_seats_per_coach |
    +--------+----------+
             |
             | 1
    +--------v----------+
    |      routes       |
    |-------------------|
    | route_id (PK)     |
    | train_id (FK) --->|
    | station_name      |
    | station_order     |
    | distance_from_start |
    +-------------------+

    +-------------------+
    | seat_availability |
    |-------------------|
    | avail_id (PK)     |
    | train_id (FK) --->|
    | class_type        |
    | journey_date      |
    | coach_number      |
    | seat_number       |
    | is_booked         |
    | pnr (FK) -------->|
    +-------------------+
________________________________________
Table Details
1. users - Registered Users
Column	Type	Constraints	Description
user_id	VARCHAR(20)	PRIMARY KEY	Unique user identifier
password	VARCHAR(100)	NOT NULL	Hashed password
name	VARCHAR(100)		Full name
email	VARCHAR(100)		Email address
phone	VARCHAR(15)		Mobile number
created_at	TIMESTAMP	DEFAULT CURRENT_TIMESTAMP	Registration date
2. trains - Train Master
Column	Type	Constraints	Description
train_id	INT	PRIMARY KEY, AUTO_INCREMENT	Unique train ID
train_name	VARCHAR(100)		Train name (e.g., Rajdhani Express)
train_number	VARCHAR(20)		Official train number
start_station	VARCHAR(50)		Origin station
end_station	VARCHAR(50)		Destination station
departure_time	TIME		Scheduled departure
arrival_time	TIME		Scheduled arrival
total_distance	INT		Total route distance (km)
ac_fare_per_km	DECIMAL(5,2)		AC class fare per km
sleeper_fare_per_km	DECIMAL(5,2)		Sleeper class fare per km
general_fare_per_km	DECIMAL(5,2)		General class fare per km
ac_coaches	INT	DEFAULT 2	Number of AC coaches
sleeper_coaches	INT	DEFAULT 4	Number of Sleeper coaches
general_coaches	INT	DEFAULT 7	Number of General coaches
ac_seats_per_coach	INT	DEFAULT 20	Seats per AC coach
sleeper_seats_per_coach	INT	DEFAULT 25	Seats per Sleeper coach
general_seats_per_coach	INT	DEFAULT 30	Seats per General coach
3. routes - Train Routes
Column	Type	Constraints	Description
route_id	INT	PRIMARY KEY, AUTO_INCREMENT	Unique route entry
train_id	INT	FOREIGN KEY -> trains	Associated train
station_name	VARCHAR(50)		Station name
station_order	INT		Sequence in route
distance_from_start	INT		Distance from origin (km)
4. bookings - Ticket Bookings
Column	Type	Constraints	Description
pnr	VARCHAR(20)	PRIMARY KEY	Unique PNR number
user_id	VARCHAR(20)	FOREIGN KEY -> users	Booking user
train_id	INT	FOREIGN KEY -> trains	Booked train
class_type	VARCHAR(20)		AC / Sleeper / General
quota	VARCHAR(30)		General / Tatkal / Ladies / Senior Citizen
journey_date	DATE		Travel date
from_station	VARCHAR(50)		Boarding station
to_station	VARCHAR(50)		Destination station
departure_time	VARCHAR(10)		Departure time
arrival_time	VARCHAR(10)		Arrival time
total_amount	DECIMAL(10,2)		Ticket fare
status	VARCHAR(20)	DEFAULT ‘CONFIRMED’	CONFIRMED / WAITLIST / CANCELLED
booking_date	TIMESTAMP	DEFAULT CURRENT_TIMESTAMP	Booking timestamp
meal_option	VARCHAR(50)		Meal preference
berth_preference	VARCHAR(20)		Lower / Middle / Upper / Side
insurance_opted	BOOLEAN	DEFAULT FALSE	Travel insurance
5. passengers - Passenger Details
Column	Type	Constraints	Description
passenger_id	INT	PRIMARY KEY, AUTO_INCREMENT	Unique passenger ID
pnr	VARCHAR(20)	FOREIGN KEY -> bookings	Parent booking
name	VARCHAR(100)		Passenger name
age	INT		Age in years
gender	VARCHAR(10)		Male / Female / Other
contact	VARCHAR(15)		Contact number
seat_status	VARCHAR(30)		CONFIRMED / WAITLIST / RAC
seat_number	VARCHAR(20)		Coach-Seat format (e.g., A1-12)
is_disabled	BOOLEAN	DEFAULT FALSE	Disability flag
6. seat_availability - Seat Inventory
Column	Type	Constraints	Description
avail_id	INT	PRIMARY KEY, AUTO_INCREMENT	Unique entry
train_id	INT	FOREIGN KEY -> trains	Train
class_type	VARCHAR(20)		Coach class
journey_date	DATE		Travel date
coach_number	INT		Coach number
seat_number	INT		Seat number
is_booked	BOOLEAN	DEFAULT FALSE	Booking status
pnr	VARCHAR(20)	FOREIGN KEY -> bookings	Booking reference
7. facilities - Add-on Services
Column	Type	Constraints	Description
facility_id	INT	PRIMARY KEY, AUTO_INCREMENT	Unique facility ID
pnr	VARCHAR(20)	FOREIGN KEY -> bookings	Associated booking
facility_type	VARCHAR(50)		Service type
description	VARCHAR(200)		Service details
extra_charge	DECIMAL(8,2)	DEFAULT 0.00	Additional cost
________________________________________
Sample Data Summary
Table	Records	Key Highlights
users	10	10 registered passengers with realistic Indian names
trains	12	Real Indian trains: Rajdhani, Shatabdi, Duronto, Coromandel, Kerala, etc.
routes	93	5-10 stations per train with accurate distances
bookings	15	Mix of CONFIRMED (11), WAITLIST (2), CANCELLED (1)
passengers	25	Multiple passengers per booking (family/group scenarios)
seat_availability	20	Seats mapped to actual bookings with coach-seat numbers
facilities	15	Extra baggage, WiFi, bedding, retiring rooms, wheelchair assistance
Train Coverage
•	North-South: New Delhi - Chennai, New Delhi - Thiruvananthapuram
•	East-West: Howrah - Mumbai CST, Chennai - Howrah
•	Central: New Delhi - Bhopal
•	West Coast: Mumbai - Delhi, Bandra - Delhi
•	South Central: Yesvantpur - Delhi
Quota Distribution
•	General: 8 bookings
•	Tatkal: 2 bookings
•	Ladies: 2 bookings
•	Senior Citizen: 2 bookings
Class Distribution
•	AC: 6 bookings
•	Sleeper: 6 bookings
•	General: 3 bookings
________________________________________
Setup Instructions
Prerequisites
•	MySQL Server 8.0 or higher
•	MySQL Connector/J (for Java applications)
•	MySQL Workbench or CLI client
Step 1: Create Database
CREATE DATABASE IF NOT EXISTS irctc_db;
USE irctc_db;
Step 2: Create Tables
Run the schema creation script (provided separately) to create all tables with proper constraints.
Step 3: Insert Sample Data
# Using MySQL CLI
mysql -u root -p irctc_db < irctc_complete_insert.sql

# Or inside MySQL shell
SOURCE /path/to/irctc_complete_insert.sql;
Step 4: Verify Installation
SHOW TABLES;
SELECT COUNT(*) FROM users;
SELECT COUNT(*) FROM trains;
SELECT COUNT(*) FROM routes;
SELECT COUNT(*) FROM bookings;
SELECT COUNT(*) FROM passengers;
SELECT COUNT(*) FROM seat_availability;
SELECT COUNT(*) FROM facilities;
________________________________________
Sample Queries
1. Get all bookings for a user with passenger details
SELECT b.pnr, b.train_id, b.class_type, b.status, b.total_amount,
       p.name, p.age, p.gender, p.seat_number
FROM bookings b
JOIN passengers p ON b.pnr = p.pnr
WHERE b.user_id = 'USR001';
2. Check seat availability for a train on a specific date
SELECT class_type, 
       COUNT(*) AS total_seats,
       SUM(CASE WHEN is_booked = FALSE THEN 1 ELSE 0 END) AS available_seats
FROM seat_availability
WHERE train_id = 1 AND journey_date = '2026-06-15'
GROUP BY class_type;
3. Get complete route for a train
SELECT station_name, station_order, distance_from_start
FROM routes
WHERE train_id = 1
ORDER BY station_order;
4. Calculate revenue per train
SELECT t.train_name, t.train_number, 
       SUM(b.total_amount) AS total_revenue,
       COUNT(b.pnr) AS total_bookings
FROM trains t
LEFT JOIN bookings b ON t.train_id = b.train_id
GROUP BY t.train_id;
5. Find waitlisted passengers
SELECT b.pnr, b.user_id, b.train_id, b.journey_date,
       p.name, p.seat_status, p.seat_number
FROM bookings b
JOIN passengers p ON b.pnr = p.pnr
WHERE b.status = 'WAITLIST';
6. Get facilities opted per booking
SELECT b.pnr, b.user_id, 
       f.facility_type, f.description, f.extra_charge
FROM bookings b
JOIN facilities f ON b.pnr = f.pnr
ORDER BY b.pnr;
7. Passenger count by gender and class
SELECT b.class_type, p.gender, COUNT(*) AS passenger_count
FROM bookings b
JOIN passengers p ON b.pnr = p.pnr
GROUP BY b.class_type, p.gender;
8. Trains departing from a specific station
SELECT train_id, train_name, train_number, 
       start_station, end_station, departure_time
FROM trains
WHERE start_station = 'New Delhi';
________________________________________
Foreign Key Relationships
Child Table	Foreign Key	Parent Table	On Delete
routes	train_id	trains	RESTRICT
bookings	user_id	users	RESTRICT
bookings	train_id	trains	RESTRICT
passengers	pnr	bookings	RESTRICT
seat_availability	train_id	trains	RESTRICT
seat_availability	pnr	bookings	RESTRICT
facilities	pnr	bookings	RESTRICT
________________________________________
Data Integrity
•	All foreign keys reference existing records — no orphaned data
•	PNR uniqueness — every booking has a unique PNR
•	Seat mapping consistency — seat_availability.pnr matches bookings.pnr
•	Route distances — monotonically increasing per train
•	Fare calculation — based on distance * fare_per_km for the selected class
•	Coach-seat format — standardized as CoachNumber-SeatNumber (e.g., A1-12, S3-14, G7-22)
________________________________________
Future Enhancements
•	Add payments table for transaction tracking
•	Add cancellation table with refund details
•	Add waiting_list table with RAC/WL queue management
•	Add train_schedule table for daily running status
•	Add station_master table for station details
•	Implement triggers for automatic seat allocation
•	Add stored procedures for PNR generation
________________________________________
License
This project is for educational and demonstration purposes.
Author
IRCTC Database Project - MySQL Schema & Sample Data
________________________________________
Last Updated: May 2026
