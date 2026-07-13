package com.example.irctc.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) {
        createTables();
        insertSampleData();
    }

    private void createTables() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS users (" +
            "user_id VARCHAR(20) PRIMARY KEY," +
            "password VARCHAR(100) NOT NULL," +
            "name VARCHAR(100)," +
            "email VARCHAR(100)," +
            "phone VARCHAR(15)," +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS trains (" +
            "train_id INT PRIMARY KEY AUTO_INCREMENT," +
            "train_name VARCHAR(100)," +
            "train_number VARCHAR(20)," +
            "start_station VARCHAR(50)," +
            "end_station VARCHAR(50)," +
            "departure_time TIME," +
            "arrival_time TIME," +
            "total_distance INT," +
            "ac_fare_per_km DECIMAL(5,2)," +
            "sleeper_fare_per_km DECIMAL(5,2)," +
            "general_fare_per_km DECIMAL(5,2)," +
            "ac_coaches INT DEFAULT 2," +
            "sleeper_coaches INT DEFAULT 4," +
            "general_coaches INT DEFAULT 7," +
            "ac_seats_per_coach INT DEFAULT 20," +
            "sleeper_seats_per_coach INT DEFAULT 25," +
            "general_seats_per_coach INT DEFAULT 30)");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS routes (" +
            "route_id INT PRIMARY KEY AUTO_INCREMENT," +
            "train_id INT," +
            "station_name VARCHAR(50)," +
            "station_order INT," +
            "distance_from_start INT," +
            "FOREIGN KEY (train_id) REFERENCES trains(train_id))");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS bookings (" +
            "pnr VARCHAR(20) PRIMARY KEY," +
            "user_id VARCHAR(20)," +
            "train_id INT," +
            "class_type VARCHAR(20)," +
            "quota VARCHAR(30)," +
            "journey_date DATE," +
            "from_station VARCHAR(50)," +
            "to_station VARCHAR(50)," +
            "departure_time VARCHAR(10)," +
            "arrival_time VARCHAR(10)," +
            "total_amount DECIMAL(10,2)," +
            "status VARCHAR(20) DEFAULT 'CONFIRMED'," +
            "booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            "meal_option VARCHAR(50)," +
            "berth_preference VARCHAR(20)," +
            "insurance_opted BOOLEAN DEFAULT FALSE," +
            "FOREIGN KEY (user_id) REFERENCES users(user_id)," +
            "FOREIGN KEY (train_id) REFERENCES trains(train_id))");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS passengers (" +
            "passenger_id INT PRIMARY KEY AUTO_INCREMENT," +
            "pnr VARCHAR(20)," +
            "name VARCHAR(100)," +
            "age INT," +
            "gender VARCHAR(10)," +
            "contact VARCHAR(15)," +
            "seat_status VARCHAR(30)," +
            "seat_number VARCHAR(20)," +
            "is_disabled BOOLEAN DEFAULT FALSE," +
            "FOREIGN KEY (pnr) REFERENCES bookings(pnr))");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS seat_availability (" +
            "avail_id INT PRIMARY KEY AUTO_INCREMENT," +
            "train_id INT," +
            "class_type VARCHAR(20)," +
            "journey_date DATE," +
            "coach_number INT," +
            "seat_number INT," +
            "is_booked BOOLEAN DEFAULT FALSE," +
            "pnr VARCHAR(20)," +
            "FOREIGN KEY (train_id) REFERENCES trains(train_id))");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS facilities (" +
            "facility_id INT PRIMARY KEY AUTO_INCREMENT," +
            "pnr VARCHAR(20)," +
            "facility_type VARCHAR(50)," +
            "description VARCHAR(200)," +
            "extra_charge DECIMAL(8,2) DEFAULT 0.00," +
            "FOREIGN KEY (pnr) REFERENCES bookings(pnr))");
    }

    private void insertSampleData() {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM trains", Integer.class);

        if (count != null && count > 0) return;

        String[][] trainData = {
            {"Rewanchal Express", "12186", "Rewa", "Bhopal", "20:00", "06:30", "550", "3.0", "1.5", "0.8"},
            {"Vande Bharat Express", "20171", "Rani Kamlapati", "Hazrat Nizamuddin", "05:40", "11:00", "700", "4.5", "2.5", "1.5"},
            {"Shatabdi Express", "12001", "Rani Kamlapati", "New Delhi", "14:50", "23:15", "710", "4.0", "2.0", "1.0"},
            {"Avantika Express", "12962", "Indore", "Mumbai Central", "17:30", "08:00", "830", "3.5", "1.8", "0.9"},
            {"Punjab Mail", "12137", "Mumbai CSMT", "Firozpur", "19:35", "05:30", "1930", "3.2", "1.6", "0.8"},
            {"Dakshin Express", "12721", "Hyderabad", "Hazrat Nizamuddin", "23:00", "19:00", "1670", "3.0", "1.5", "0.8"},
            {"Grand Trunk Express", "12615", "Chennai Central", "New Delhi", "19:15", "06:30", "2180", "3.5", "1.8", "0.9"},
            {"Karnataka Express", "12627", "Bengaluru", "New Delhi", "19:20", "08:30", "2400", "3.8", "2.0", "1.0"},
            {"Shiv Ganga Express", "12559", "Banaras", "New Delhi", "22:15", "08:25", "760", "3.5", "1.8", "0.9"},
            {"Jabalpur Intercity", "11702", "Rewa", "Jabalpur", "05:00", "10:30", "240", "2.5", "1.2", "0.6"}
        };

        for (String[] t : trainData) {
            jdbcTemplate.update(
                "INSERT INTO trains (train_name, train_number, start_station, end_station, " +
                "departure_time, arrival_time, total_distance, ac_fare_per_km, " +
                "sleeper_fare_per_km, general_fare_per_km) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                t[0], t[1], t[2], t[3], t[4], t[5], 
                Integer.parseInt(t[6]), Double.parseDouble(t[7]),
                Double.parseDouble(t[8]), Double.parseDouble(t[9]));
        }

        insertRoutesForTrain(1, new String[][]{
            {"Rewa", "1", "0"}, {"Satna", "2", "50"}, {"Maihar", "3", "85"},
            {"Katni", "4", "120"}, {"Jabalpur", "5", "180"}, {"Narsinghpur", "6", "240"},
            {"Pipariya", "7", "300"}, {"Itarsi", "8", "380"}, {"Rani Kamlapati", "9", "450"},
            {"Bhopal", "10", "550"}
        });

        insertRoutesForTrain(2, new String[][]{
            {"Rani Kamlapati", "1", "0"}, {"Bhopal", "2", "100"}, {"Bina", "3", "200"},
            {"Jhansi", "4", "300"}, {"Gwalior", "5", "400"}, {"Agra Cantt", "6", "500"},
            {"Hazrat Nizamuddin", "7", "700"}
        });

        insertRoutesForTrain(3, new String[][]{
            {"Rani Kamlapati", "1", "0"}, {"Bhopal", "2", "100"}, {"Bina", "3", "200"},
            {"Jhansi", "4", "300"}, {"Gwalior", "5", "400"}, {"Agra Cantt", "6", "500"},
            {"New Delhi", "7", "710"}
        });

        insertRoutesForTrain(4, new String[][]{
            {"Indore", "1", "0"}, {"Dewas", "2", "40"}, {"Ujjain", "3", "80"},
            {"Ratlam", "4", "150"}, {"Vadodara", "5", "300"}, {"Surat", "6", "450"},
            {"Borivali", "7", "650"}, {"Mumbai Central", "8", "830"}
        });

        insertRoutesForTrain(5, new String[][]{
            {"Mumbai CSMT", "1", "0"}, {"Dadar", "2", "10"}, {"Kalyan", "3", "40"},
            {"Nashik", "4", "180"}, {"Bhusaval", "5", "400"}, {"Khandwa", "6", "550"},
            {"Itarsi", "7", "700"}, {"Bhopal", "8", "850"}, {"Jhansi", "9", "1000"},
            {"Agra Cantt", "10", "1150"}, {"New Delhi", "11", "1300"}, {"Firozpur", "12", "1930"}
        });

        insertRoutesForTrain(6, new String[][]{
            {"Hyderabad", "1", "0"}, {"Secunderabad", "2", "10"}, {"Kazipet", "3", "150"},
            {"Balharshah", "4", "350"}, {"Nagpur", "5", "550"}, {"Itarsi", "6", "800"},
            {"Bhopal", "7", "950"}, {"Jhansi", "8", "1100"}, {"Gwalior", "9", "1250"},
            {"Agra Cantt", "10", "1400"}, {"Hazrat Nizamuddin", "11", "1670"}
        });

        insertRoutesForTrain(7, new String[][]{
            {"Chennai Central", "1", "0"}, {"Vijayawada", "2", "450"}, {"Warangal", "3", "650"},
            {"Balharshah", "4", "900"}, {"Nagpur", "5", "1100"}, {"Itarsi", "6", "1350"},
            {"Bhopal", "7", "1500"}, {"Jhansi", "8", "1650"}, {"Gwalior", "9", "1800"},
            {"Agra Cantt", "10", "1950"}, {"New Delhi", "11", "2180"}
        });

        insertRoutesForTrain(8, new String[][]{
            {"Bengaluru", "1", "0"}, {"Dharmavaram", "2", "200"}, {"Gulbarga", "3", "400"},
            {"Solapur", "4", "600"}, {"Pune", "5", "850"}, {"Manmad", "6", "1050"},
            {"Bhusaval", "7", "1250"}, {"Itarsi", "8", "1450"}, {"Bhopal", "9", "1600"},
            {"Jhansi", "10", "1750"}, {"Gwalior", "11", "1900"}, {"Agra Cantt", "12", "2050"},
            {"New Delhi", "13", "2400"}
        });

        insertRoutesForTrain(9, new String[][]{
            {"Banaras", "1", "0"}, {"Prayagraj", "2", "120"}, {"Kanpur Central", "3", "280"},
            {"New Delhi", "4", "760"}
        });

        insertRoutesForTrain(10, new String[][]{
            {"Rewa", "1", "0"}, {"Satna", "2", "50"}, {"Maihar", "3", "85"},
            {"Katni", "4", "120"}, {"Jabalpur", "5", "240"}
        });
    }

    private void insertRoutesForTrain(int trainId, String[][] routes) {
        for (String[] r : routes) {
            jdbcTemplate.update(
                "INSERT INTO routes (train_id, station_name, station_order, distance_from_start) VALUES (?, ?, ?, ?)",
                trainId, r[0], Integer.parseInt(r[1]), Integer.parseInt(r[2])
            );
        }
    }
}
