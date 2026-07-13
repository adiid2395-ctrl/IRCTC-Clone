package com.example.irctc.repository;

import com.example.irctc.model.Train;
import com.example.irctc.model.Route;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class TrainRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Train> trainMapper = new RowMapper<>() {
        @Override
        public Train mapRow(ResultSet rs, int rowNum) throws SQLException {
            Train train = new Train();
            train.setTrainId(rs.getInt("train_id"));
            train.setTrainName(rs.getString("train_name"));
            train.setTrainNumber(rs.getString("train_number"));
            train.setStartStation(rs.getString("start_station"));
            train.setEndStation(rs.getString("end_station"));
            train.setDepartureTime(rs.getString("departure_time"));
            train.setArrivalTime(rs.getString("arrival_time"));
            train.setTotalDistance(rs.getInt("total_distance"));
            train.setAcFarePerKm(rs.getDouble("ac_fare_per_km"));
            train.setSleeperFarePerKm(rs.getDouble("sleeper_fare_per_km"));
            train.setGeneralFarePerKm(rs.getDouble("general_fare_per_km"));
            train.setAcCoaches(rs.getInt("ac_coaches"));
            train.setSleeperCoaches(rs.getInt("sleeper_coaches"));
            train.setGeneralCoaches(rs.getInt("general_coaches"));
            train.setAcSeatsPerCoach(rs.getInt("ac_seats_per_coach"));
            train.setSleeperSeatsPerCoach(rs.getInt("sleeper_seats_per_coach"));
            train.setGeneralSeatsPerCoach(rs.getInt("general_seats_per_coach"));
            return train;
        }
    };

    private final RowMapper<Route> routeMapper = new RowMapper<>() {
        @Override
        public Route mapRow(ResultSet rs, int rowNum) throws SQLException {
            Route route = new Route();
            route.setRouteId(rs.getInt("route_id"));
            route.setTrainId(rs.getInt("train_id"));
            route.setStationName(rs.getString("station_name"));
            route.setStationOrder(rs.getInt("station_order"));
            route.setDistanceFromStart(rs.getInt("distance_from_start"));
            return route;
        }
    };

    public List<Train> findTrainsByRoute(String fromStation, String toStation) {
        String sql = "SELECT DISTINCT t.* FROM trains t " +
            "JOIN routes r1 ON t.train_id = r1.train_id " +
            "JOIN routes r2 ON t.train_id = r2.train_id " +
            "WHERE r1.station_name = ? AND r2.station_name = ? " +
            "AND r1.station_order < r2.station_order " +
            "ORDER BY t.departure_time";
        return jdbcTemplate.query(sql, trainMapper, fromStation, toStation);
    }

    public Train findById(int trainId) {
        return jdbcTemplate.queryForObject(
            "SELECT * FROM trains WHERE train_id = ?", trainMapper, trainId);
    }

    public List<Train> findAll() {
        return jdbcTemplate.query("SELECT * FROM trains ORDER BY train_name", trainMapper);
    }

    public List<Route> findRoutesByTrainId(int trainId) {
        return jdbcTemplate.query(
            "SELECT * FROM routes WHERE train_id = ? ORDER BY station_order",
            routeMapper, trainId);
    }

    public List<String> findAllStations() {
        return jdbcTemplate.queryForList(
            "SELECT DISTINCT station_name FROM routes ORDER BY station_name", String.class);
    }

    public Route findRouteByTrainAndStation(int trainId, String stationName) {
        return jdbcTemplate.queryForObject(
            "SELECT * FROM routes WHERE train_id = ? AND station_name = ?",
            routeMapper, trainId, stationName);
    }
}
