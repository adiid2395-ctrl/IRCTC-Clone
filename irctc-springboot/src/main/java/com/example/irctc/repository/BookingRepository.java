package com.example.irctc.repository;

import com.example.irctc.model.Booking;
import com.example.irctc.model.Passenger;
import com.example.irctc.model.SeatAvailability;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Repository
public class BookingRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    private final RowMapper<Booking> bookingMapper = new RowMapper<>() {
        @Override
        public Booking mapRow(ResultSet rs, int rowNum) throws SQLException {
            Booking booking = new Booking();
            booking.setPnr(rs.getString("pnr"));
            booking.setUserId(rs.getString("user_id"));
            booking.setTrainId(rs.getInt("train_id"));
            booking.setClassType(rs.getString("class_type"));
            booking.setQuota(rs.getString("quota"));
            booking.setJourneyDate(rs.getDate("journey_date") != null ? 
                rs.getDate("journey_date").toLocalDate() : null);
            booking.setFromStation(rs.getString("from_station"));
            booking.setToStation(rs.getString("to_station"));
            booking.setDepartureTime(rs.getString("departure_time"));
            booking.setArrivalTime(rs.getString("arrival_time"));
            booking.setTotalAmount(rs.getDouble("total_amount"));
            booking.setStatus(rs.getString("status"));
            booking.setBookingDate(rs.getTimestamp("booking_date") != null ?
                rs.getTimestamp("booking_date").toLocalDateTime() : null);
            booking.setMealOption(rs.getString("meal_option"));
            booking.setBerthPreference(rs.getString("berth_preference"));
            booking.setInsuranceOpted(rs.getBoolean("insurance_opted"));
            booking.setTrainName(rs.getString("train_name"));
            booking.setTrainNumber(rs.getString("train_number"));
            return booking;
        }
    };

    private final RowMapper<Passenger> passengerMapper = new RowMapper<>() {
        @Override
        public Passenger mapRow(ResultSet rs, int rowNum) throws SQLException {
            Passenger p = new Passenger();
            p.setPassengerId(rs.getInt("passenger_id"));
            p.setPnr(rs.getString("pnr"));
            p.setName(rs.getString("name"));
            p.setAge(rs.getInt("age"));
            p.setGender(rs.getString("gender"));
            p.setContact(rs.getString("contact"));
            p.setSeatStatus(rs.getString("seat_status"));
            p.setSeatNumber(rs.getString("seat_number"));
            p.setDisabled(rs.getBoolean("is_disabled"));
            return p;
        }
    };

    @Transactional
    public void saveBooking(Booking booking) {
        jdbcTemplate.update(
            "INSERT INTO bookings (pnr, user_id, train_id, class_type, quota, journey_date, " +
            "from_station, to_station, departure_time, arrival_time, total_amount, status, " +
            "meal_option, berth_preference, insurance_opted) " +
            "VALUES (?, ?, ?, ?, ?, STR_TO_DATE(?, '%d-%b-%Y'), ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            booking.getPnr(), booking.getUserId(), booking.getTrainId(),
            booking.getClassType(), booking.getQuota(), booking.getJourneyDate().format(dateFormatter),
            booking.getFromStation(), booking.getToStation(),
            booking.getDepartureTime(), booking.getArrivalTime(),
            booking.getTotalAmount(), booking.getStatus(),
            booking.getMealOption(), booking.getBerthPreference(), booking.isInsuranceOpted());
    }

    @Transactional
    public void savePassenger(Passenger passenger) {
        jdbcTemplate.update(
            "INSERT INTO passengers (pnr, name, age, gender, contact, seat_status, seat_number, is_disabled) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            passenger.getPnr(), passenger.getName(), passenger.getAge(),
            passenger.getGender(), passenger.getContact(),
            passenger.getSeatStatus(), passenger.getSeatNumber(), passenger.isDisabled());
    }

    @Transactional
    public void saveSeatAvailability(SeatAvailability seat) {
        jdbcTemplate.update(
            "INSERT INTO seat_availability (train_id, class_type, journey_date, coach_number, seat_number, is_booked, pnr) " +
            "VALUES (?, ?, STR_TO_DATE(?, '%d-%b-%Y'), ?, ?, TRUE, ?) " +
            "ON DUPLICATE KEY UPDATE is_booked = TRUE, pnr = ?",
            seat.getTrainId(), seat.getClassType(), seat.getJourneyDate().format(dateFormatter),
            seat.getCoachNumber(), seat.getSeatNumber(), seat.getPnr(), seat.getPnr());
    }

    public Booking findByPnr(String pnr) {
        try {
            return jdbcTemplate.queryForObject(
                "SELECT b.*, t.train_name, t.train_number FROM bookings b " +
                "JOIN trains t ON b.train_id = t.train_id WHERE b.pnr = ?",
                bookingMapper, pnr);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Booking findByPnrAndUserId(String pnr, String userId) {
        try {
            return jdbcTemplate.queryForObject(
                "SELECT b.*, t.train_name, t.train_number FROM bookings b " +
                "JOIN trains t ON b.train_id = t.train_id WHERE b.pnr = ? AND b.user_id = ?",
                bookingMapper, pnr, userId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Booking> findByUserId(String userId) {
        return jdbcTemplate.query(
            "SELECT b.*, t.train_name, t.train_number FROM bookings b " +
            "JOIN trains t ON b.train_id = t.train_id WHERE b.user_id = ? " +
            "ORDER BY b.booking_date DESC LIMIT 10",
            bookingMapper, userId);
    }

    public List<Passenger> findPassengersByPnr(String pnr) {
        return jdbcTemplate.query(
            "SELECT * FROM passengers WHERE pnr = ?", passengerMapper, pnr);
    }

    public int countBookedSeats(int trainId, String classType, String journeyDate) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM seat_availability " +
            "WHERE train_id = ? AND class_type = ? " +
            "AND journey_date = STR_TO_DATE(?, '%d-%b-%Y') AND is_booked = TRUE",
            Integer.class, trainId, classType, journeyDate);
        return count != null ? count : 0;
    }

    @Transactional
    public void cancelBooking(String pnr) {
        jdbcTemplate.update(
            "UPDATE seat_availability SET is_booked = FALSE, pnr = NULL WHERE pnr = ?", pnr);
        jdbcTemplate.update("DELETE FROM passengers WHERE pnr = ?", pnr);
        jdbcTemplate.update("DELETE FROM facilities WHERE pnr = ?", pnr);
        jdbcTemplate.update("DELETE FROM bookings WHERE pnr = ?", pnr);
    }

    public void saveFacility(String pnr, String type, String description, double charge) {
        jdbcTemplate.update(
            "INSERT INTO facilities (pnr, facility_type, description, extra_charge) " +
            "VALUES (?, ?, ?, ?)",
            pnr, type, description, charge);
    }
}
