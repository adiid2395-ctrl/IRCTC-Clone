USE irctc_db;

USE irctc_db;

-- ============================================
-- 1. USERS (10 records)
-- ============================================
INSERT INTO users (user_id, password, name, email, phone) VALUES
('USR004', 'pass101', 'Sneha Gupta', 'sneha.g@outlook.com', '9876543213'),
('USR005', 'pass202', 'Vikram Singh', 'vikram.s@gmail.com', '9876543214'),
('USR006', 'pass303', 'Neha Reddy', 'neha.r@yahoo.com', '9876543215'),
('USR007', 'pass404', 'Arjun Nair', 'arjun.n@gmail.com', '9876543216'),
('USR008', 'pass505', 'Divya Iyer', 'divya.i@outlook.com', '9876543217'),
('USR009', 'pass606', 'Karan Mehta', 'karan.m@rediff.com', '9876543218'),
('USR010', 'pass707', 'Ananya Bose', 'ananya.b@gmail.com', '9876543219');
select * from users;
-- ============================================
-- 2. TRAINS (12 records)
-- ============================================
INSERT INTO trains (train_id, train_name, train_number, start_station, end_station, departure_time, arrival_time, total_distance, ac_fare_per_km, sleeper_fare_per_km, general_fare_per_km, ac_coaches, sleeper_coaches, general_coaches, ac_seats_per_coach, sleeper_seats_per_coach, general_seats_per_coach) VALUES
(1, 'Rajdhani Express', '12951', 'Mumbai Central', 'New Delhi', '16:35:00', '08:35:00', 1384, 2.50, 1.20, 0.60, 2, 4, 7, 20, 25, 30),
(2, 'Shatabdi Express', '12002', 'New Delhi', 'Bhopal', '06:00:00', '14:05:00', 706, 3.00, 1.50, 0.80, 2, 3, 5, 20, 25, 30),
(3, 'Duronto Express', '12213', 'Yesvantpur', 'Delhi Sarai Rohilla', '23:55:00', '07:00:00', 2380, 2.80, 1.40, 0.70, 2, 4, 6, 20, 25, 30),
(4, 'Garib Rath', '12910', 'Bandra Terminus', 'Hazrat Nizamuddin', '16:35:00', '09:05:00', 1367, 1.80, 0.90, 0.45, 1, 6, 8, 20, 25, 30),
(5, 'Mumbai Mail', '12322', 'Howrah', 'Mumbai CST', '23:35:00', '11:25:00', 1968, 2.20, 1.10, 0.55, 2, 4, 7, 20, 25, 30),
(6, 'Coromandel Express', '12842', 'Chennai Central', 'Howrah', '08:45:00', '23:20:00', 1662, 2.40, 1.20, 0.60, 2, 4, 7, 20, 25, 30),
(7, 'Kerala Express', '12626', 'New Delhi', 'Thiruvananthapuram', '11:25:00', '15:15:00', 3035, 2.60, 1.30, 0.65, 2, 5, 8, 20, 25, 30),
(8, 'Grand Trunk Express', '12615', 'New Delhi', 'Chennai Central', '18:40:00', '06:35:00', 2182, 2.50, 1.25, 0.62, 2, 4, 7, 20, 25, 30),
(9, 'Punjab Mail', '12138', 'Firozpur Cant', 'Mumbai CST', '21:40:00', '07:35:00', 1930, 2.30, 1.15, 0.58, 2, 4, 6, 20, 25, 30),
(10, 'Tamil Nadu Express', '12622', 'New Delhi', 'Chennai Central', '22:30:00', '14:10:00', 2182, 2.50, 1.25, 0.62, 2, 4, 7, 20, 25, 30);
INSERT INTO trains (train_id, train_name, train_number, start_station, end_station, departure_time, arrival_time, total_distance, ac_fare_per_km, sleeper_fare_per_km, general_fare_per_km, ac_coaches, sleeper_coaches, general_coaches, ac_seats_per_coach, sleeper_seats_per_coach, general_seats_per_coach) VALUES

(11, 'Goa Express', '12780', 'Hazrat Nizamuddin', 'Vasco Da Gama', '15:00:00', '06:30:00', 2202, 2.40, 1.20, 0.60, 2, 4, 6, 20, 25, 30),
(12, 'Sampark Kranti', '12649', 'Yesvantpur', 'Hazrat Nizamuddin', '22:00:00', '09:15:00', 2279, 2.70, 1.35, 0.68, 2, 4, 7, 20, 25, 30);

select * from trains;
-- ============================================
-- 3. ROUTES (93 records)
-- ============================================
desc routes;
INSERT INTO routes (route_id, train_id, station_name, station_order, distance_from_start) VALUES
(1, 1, 'Mumbai Central', 1, 0),
(2, 1, 'Borivali', 2, 30),
(3, 1, 'Surat', 3, 263),
(4, 1, 'Vadodara', 4, 392),
(5, 1, 'Kota', 5, 920),
(6, 1, 'New Delhi', 6, 1384),
(7, 2, 'New Delhi', 1, 0),
(8, 2, 'Mathura', 2, 141),
(9, 2, 'Agra Cantt', 3, 195),
(10, 2, 'Gwalior', 4, 306),
(11, 2, 'Jhansi', 5, 417),
(12, 2, 'Bhopal', 6, 706),
(13, 3, 'Yesvantpur', 1, 0),
(14, 3, 'Dharmavaram', 2, 175),
(15, 3, 'Kacheguda', 3, 650),
(16, 3, 'Nagpur', 4, 1195),
(17, 3, 'Bhopal', 5, 1484),
(18, 3, 'Delhi Sarai Rohilla', 6, 2380),
(19, 4, 'Bandra Terminus', 1, 0),
(20, 4, 'Surat', 2, 257),
(21, 4, 'Vadodara', 3, 386),
(22, 4, 'Kota', 4, 914),
(23, 4, 'Hazrat Nizamuddin', 5, 1367),
(24, 5, 'Howrah', 1, 0),
(25, 5, 'Tatanagar', 2, 249),
(26, 5, 'Rourkela', 3, 505),
(27, 5, 'Bilaspur', 4, 892),
(28, 5, 'Nagpur', 5, 1127),
(29, 5, 'Bhusaval', 6, 1521),
(30, 5, 'Mumbai CST', 7, 1968),
(31, 6, 'Chennai Central', 1, 0),
(32, 6, 'Vijayawada', 2, 431),
(33, 6, 'Visakhapatnam', 3, 780),
(34, 6, 'Bhubaneswar', 4, 1221),
(35, 6, 'Kharagpur', 5, 1615),
(36, 6, 'Howrah', 6, 1662),
(37, 7, 'New Delhi', 1, 0),
(38, 7, 'Agra Cantt', 2, 195),
(39, 7, 'Jhansi', 3, 417),
(40, 7, 'Bhopal', 4, 706),
(41, 7, 'Nagpur', 5, 1093),
(42, 7, 'Balharshah', 6, 1369),
(43, 7, 'Warangal', 7, 1661),
(44, 7, 'Vijayawada', 8, 1871),
(45, 7, 'Thiruvananthapuram', 9, 3035),
(46, 8, 'New Delhi', 1, 0),
(47, 8, 'Agra Cantt', 2, 195),
(48, 8, 'Gwalior', 3, 306),
(49, 8, 'Jhansi', 4, 417),
(50, 8, 'Bhopal', 5, 706),
(51, 8, 'Nagpur', 6, 1093),
(52, 8, 'Balharshah', 7, 1369),
(53, 8, 'Warangal', 8, 1661),
(54, 8, 'Vijayawada', 9, 1871),
(55, 8, 'Chennai Central', 10, 2182),
(56, 9, 'Firozpur Cant', 1, 0),
(57, 9, 'Ludhiana', 2, 124),
(58, 9, 'Ambala Cantt', 3, 235),
(59, 9, 'New Delhi', 4, 386),
(60, 9, 'Agra Cantt', 5, 581),
(61, 9, 'Jhansi', 6, 803),
(62, 9, 'Bhopal', 7, 1092),
(63, 9, 'Bhusaval', 8, 1491),
(64, 9, 'Mumbai CST', 9, 1930),
(65, 10, 'New Delhi', 1, 0),
(66, 10, 'Agra Cantt', 2, 195),
(67, 10, 'Gwalior', 3, 306),
(68, 10, 'Jhansi', 4, 417),
(69, 10, 'Bhopal', 5, 706),
(70, 10, 'Nagpur', 6, 1093),
(71, 10, 'Balharshah', 7, 1369),
(72, 10, 'Warangal', 8, 1661),
(73, 10, 'Vijayawada', 9, 1871),
(74, 10, 'Chennai Central', 10, 2182),
(75, 11, 'Hazrat Nizamuddin', 1, 0),
(76, 11, 'Agra Cantt', 2, 195),
(77, 11, 'Gwalior', 3, 306),
(78, 11, 'Jhansi', 4, 417),
(79, 11, 'Bhopal', 5, 706),
(80, 11, 'Itarsi', 6, 904),
(81, 11, 'Bhusaval', 7, 1111),
(82, 11, 'Manmad', 8, 1332),
(83, 11, 'Pune', 9, 1590),
(84, 11, 'Vasco Da Gama', 10, 2202),
(85, 12, 'Yesvantpur', 1, 0),
(86, 12, 'Dharmavaram', 2, 175),
(87, 12, 'Kacheguda', 3, 650),
(88, 12, 'Balharshah', 4, 1195),
(89, 12, 'Nagpur', 5, 1416),
(90, 12, 'Bhopal', 6, 1705),
(91, 12, 'Jhansi', 7, 1994),
(92, 12, 'Agra Cantt', 8, 2216),
(93, 12, 'Hazrat Nizamuddin', 9, 2279);

select * from routes;
-- ============================================
-- 4. BOOKINGS (15 records)
-- ============================================
INSERT INTO bookings (pnr, user_id, train_id, class_type, quota, journey_date, from_station, to_station, departure_time, arrival_time, total_amount, status, meal_option, berth_preference, insurance_opted) VALUES
('PNR001', 'USR001', 1, 'AC', 'General', '2026-06-15', 'Mumbai Central', 'New Delhi', '16:35', '08:35', 3460.00, 'CONFIRMED', 'Veg Meal', 'Lower', TRUE),
('PNR002', 'USR002', 2, 'Sleeper', 'Ladies', '2026-06-20', 'New Delhi', 'Bhopal', '06:00', '14:05', 1059.00, 'CONFIRMED', 'Non-Veg Meal', 'Middle', FALSE),
('PNR003', 'USR003', 3, 'AC', 'Tatkal', '2026-06-18', 'Yesvantpur', 'Delhi Sarai Rohilla', '23:55', '07:00', 6664.00, 'CONFIRMED', 'Veg Meal', 'Upper', TRUE),
('PNR004', 'USR004', 4, 'General', 'General', '2026-06-22', 'Bandra Terminus', 'Hazrat Nizamuddin', '16:35', '09:05', 615.15, 'CONFIRMED', 'No Meal', 'No Preference', FALSE),
('PNR005', 'USR005', 5, 'Sleeper', 'General', '2026-06-25', 'Howrah', 'Mumbai CST', '23:35', '11:25', 2164.80, 'WAITLIST', 'Veg Meal', 'Side Lower', FALSE),
('PNR006', 'USR006', 6, 'AC', 'Senior Citizen', '2026-06-28', 'Chennai Central', 'Howrah', '08:45', '23:20', 3988.80, 'CONFIRMED', 'Non-Veg Meal', 'Lower', TRUE),
('PNR007', 'USR007', 7, 'Sleeper', 'General', '2026-07-01', 'New Delhi', 'Thiruvananthapuram', '11:25', '15:15', 3945.50, 'CONFIRMED', 'Veg Meal', 'Middle', FALSE),
('PNR008', 'USR008', 8, 'AC', 'General', '2026-07-05', 'New Delhi', 'Chennai Central', '18:40', '06:35', 5455.00, 'CONFIRMED', 'Jain Meal', 'Upper', TRUE),
('PNR009', 'USR009', 9, 'General', 'General', '2026-07-10', 'Firozpur Cant', 'Mumbai CST', '21:40', '07:35', 1119.40, 'CONFIRMED', 'No Meal', 'No Preference', FALSE),
('PNR010', 'USR010', 10, 'Sleeper', 'Tatkal', '2026-07-12', 'New Delhi', 'Chennai Central', '22:30', '14:10', 2727.50, 'CONFIRMED', 'Non-Veg Meal', 'Side Upper', TRUE),
('PNR011', 'USR001', 11, 'AC', 'General', '2026-07-15', 'Hazrat Nizamuddin', 'Vasco Da Gama', '15:00', '06:30', 5284.80, 'WAITLIST', 'Veg Meal', 'Lower', FALSE),
('PNR012', 'USR002', 12, 'Sleeper', 'Ladies', '2026-07-18', 'Yesvantpur', 'Hazrat Nizamuddin', '22:00', '09:15', 3076.65, 'CONFIRMED', 'Veg Meal', 'Lower', TRUE),
('PNR013', 'USR003', 1, 'General', 'General', '2026-07-20', 'Mumbai Central', 'New Delhi', '16:35', '08:35', 830.40, 'CONFIRMED', 'No Meal', 'No Preference', FALSE),
('PNR014', 'USR004', 2, 'AC', 'Senior Citizen', '2026-07-22', 'New Delhi', 'Bhopal', '06:00', '14:05', 2118.00, 'CONFIRMED', 'Diabetic Meal', 'Lower', TRUE),
('PNR015', 'USR005', 3, 'Sleeper', 'General', '2026-07-25', 'Yesvantpur', 'Delhi Sarai Rohilla', '23:55', '07:00', 3332.00, 'CANCELLED', 'Veg Meal', 'Middle', FALSE);

select * from bookings;
-- ============================================
-- 5. PASSENGERS (25 records)
-- ============================================
INSERT INTO passengers (passenger_id, pnr, name, age, gender, contact, seat_status, seat_number, is_disabled) VALUES
(1, 'PNR001', 'Rahul Sharma', 32, 'Male', '9876543210', 'CONFIRMED', 'A1-12', FALSE),
(2, 'PNR001', 'Sunita Sharma', 30, 'Female', '9876543220', 'CONFIRMED', 'A1-13', FALSE),
(3, 'PNR002', 'Priya Patel', 28, 'Female', '9876543211', 'CONFIRMED', 'S3-14', FALSE),
(4, 'PNR002', 'Ananya Patel', 5, 'Female', '9876543221', 'CONFIRMED', 'S3-15', FALSE),
(5, 'PNR003', 'Amit Kumar', 45, 'Male', '9876543212', 'CONFIRMED', 'A2-08', FALSE),
(6, 'PNR003', 'Neha Kumar', 42, 'Female', '9876543222', 'CONFIRMED', 'A2-09', FALSE),
(7, 'PNR003', 'Rohan Kumar', 12, 'Male', '9876543232', 'CONFIRMED', 'A2-10', FALSE),
(8, 'PNR004', 'Sneha Gupta', 26, 'Female', '9876543213', 'CONFIRMED', 'G7-22', FALSE),
(9, 'PNR005', 'Vikram Singh', 38, 'Male', '9876543214', 'WAITLIST', 'WL-05', FALSE),
(10, 'PNR005', 'Kiran Singh', 35, 'Female', '9876543224', 'WAITLIST', 'WL-06', FALSE),
(11, 'PNR006', 'Neha Reddy', 55, 'Female', '9876543215', 'CONFIRMED', 'A1-05', FALSE),
(12, 'PNR006', 'Ramesh Reddy', 58, 'Male', '9876543225', 'CONFIRMED', 'A1-06', FALSE),
(13, 'PNR007', 'Arjun Nair', 29, 'Male', '9876543216', 'CONFIRMED', 'S2-18', FALSE),
(14, 'PNR007', 'Meera Nair', 27, 'Female', '9876543226', 'CONFIRMED', 'S2-19', FALSE),
(15, 'PNR007', 'Kavya Nair', 3, 'Female', '9876543236', 'CONFIRMED', 'S2-20', FALSE),
(16, 'PNR008', 'Divya Iyer', 33, 'Female', '9876543217', 'CONFIRMED', 'A3-11', FALSE),
(17, 'PNR008', 'Suresh Iyer', 36, 'Male', '9876543227', 'CONFIRMED', 'A3-12', FALSE),
(18, 'PNR009', 'Karan Mehta', 41, 'Male', '9876543218', 'CONFIRMED', 'G5-15', FALSE),
(19, 'PNR010', 'Ananya Bose', 24, 'Female', '9876543219', 'CONFIRMED', 'S4-10', FALSE),
(20, 'PNR010', 'Ritwik Bose', 28, 'Male', '9876543229', 'CONFIRMED', 'S4-11', FALSE),
(21, 'PNR011', 'Rahul Sharma', 32, 'Male', '9876543210', 'WAITLIST', 'WL-12', FALSE),
(22, 'PNR012', 'Priya Patel', 28, 'Female', '9876543211', 'CONFIRMED', 'S1-05', FALSE),
(23, 'PNR012', 'Ananya Patel', 5, 'Female', '9876543221', 'CONFIRMED', 'S1-06', FALSE),
(24, 'PNR013', 'Amit Kumar', 45, 'Male', '9876543212', 'CONFIRMED', 'G3-20', FALSE),
(25, 'PNR014', 'Sneha Gupta', 26, 'Female', '9876543213', 'CONFIRMED', 'A2-15', FALSE);
select* from passengers;
-- ============================================
-- 6. SEAT_AVAILABILITY (20 records)
-- ============================================
INSERT INTO seat_availability (avail_id, train_id, class_type, journey_date, coach_number, seat_number, is_booked, pnr) VALUES
(1, 1, 'AC', '2026-06-15', 1, 12, TRUE, 'PNR001'),
(2, 1, 'AC', '2026-06-15', 1, 13, TRUE, 'PNR001'),
(3, 1, 'AC', '2026-06-15', 2, 8, TRUE, 'PNR003'),
(4, 1, 'AC', '2026-06-15', 2, 9, TRUE, 'PNR003'),
(5, 1, 'AC', '2026-06-15', 2, 10, TRUE, 'PNR003'),
(6, 1, 'Sleeper', '2026-06-15', 3, 14, TRUE, 'PNR002'),
(7, 1, 'Sleeper', '2026-06-15', 3, 15, TRUE, 'PNR002'),
(8, 2, 'AC', '2026-06-20', 1, 5, TRUE, 'PNR006'),
(9, 2, 'AC', '2026-06-20', 1, 6, TRUE, 'PNR006'),
(10, 2, 'Sleeper', '2026-06-20', 2, 18, TRUE, 'PNR007'),
(11, 2, 'Sleeper', '2026-06-20', 2, 19, TRUE, 'PNR007'),
(12, 2, 'Sleeper', '2026-06-20', 2, 20, TRUE, 'PNR007'),
(13, 3, 'AC', '2026-06-18', 1, 8, TRUE, 'PNR003'),
(14, 3, 'AC', '2026-06-18', 1, 9, TRUE, 'PNR003'),
(15, 3, 'AC', '2026-06-18', 1, 10, TRUE, 'PNR003'),
(16, 4, 'General', '2026-06-22', 7, 22, TRUE, 'PNR004'),
(17, 5, 'Sleeper', '2026-06-25', 4, 10, TRUE, 'PNR005'),
(18, 5, 'Sleeper', '2026-06-25', 4, 11, TRUE, 'PNR005'),
(19, 6, 'AC', '2026-06-28', 1, 5, TRUE, 'PNR006'),
(20, 6, 'AC', '2026-06-28', 1, 6, TRUE, 'PNR006');

-- ============================================
-- 7. FACILITIES (15 records)
-- ============================================
INSERT INTO facilities (facility_id, pnr, facility_type, description, extra_charge) VALUES
(1, 'PNR001', 'Extra Baggage', 'Additional 20kg luggage allowance', 500.00),
(2, 'PNR001', 'Wheelchair Assistance', 'Assistance at stations', 0.00),
(3, 'PNR002', 'Bedding Kit', 'Clean bedsheet, blanket and pillow', 50.00),
(4, 'PNR003', 'Catering Upgrade', 'Premium meal service', 300.00),
(5, 'PNR003', 'Retiring Room', 'Room booking at destination', 800.00),
(6, 'PNR004', 'WiFi Pass', 'Premium WiFi for journey', 100.00),
(7, 'PNR005', 'Bedding Kit', 'Clean bedsheet, blanket and pillow', 50.00),
(8, 'PNR006', 'Catering Upgrade', 'Premium meal service', 300.00),
(9, 'PNR006', 'Wheelchair Assistance', 'Assistance at stations', 0.00),
(10, 'PNR007', 'Bedding Kit', 'Clean bedsheet, blanket and pillow', 50.00),
(11, 'PNR007', 'Extra Baggage', 'Additional 20kg luggage allowance', 500.00),
(12, 'PNR008', 'Catering Upgrade', 'Premium meal service', 300.00),
(13, 'PNR009', 'WiFi Pass', 'Premium WiFi for journey', 100.00),
(14, 'PNR010', 'Bedding Kit', 'Clean bedsheet, blanket and pillow', 50.00),
(15, 'PNR010', 'Retiring Room', 'Room booking at destination', 800.00);