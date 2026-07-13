package com.example.irctc.repository;

import com.example.irctc.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<User> userMapper = new RowMapper<>() {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();
            user.setUserId(rs.getString("user_id"));
            user.setPassword(rs.getString("password"));
            user.setName(rs.getString("name"));
            user.setEmail(rs.getString("email"));
            user.setPhone(rs.getString("phone"));
            user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return user;
        }
    };

    public User findById(String userId) {
        try {
            return jdbcTemplate.queryForObject(
                "SELECT * FROM users WHERE user_id = ?", userMapper, userId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public User findByIdAndPassword(String userId, String password) {
        try {
            return jdbcTemplate.queryForObject(
                "SELECT * FROM users WHERE user_id = ? AND password = ?",
                userMapper, userId, password);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public boolean existsById(String userId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM users WHERE user_id = ?", Integer.class, userId);
        return count != null && count > 0;
    }

    public void save(User user) {
        jdbcTemplate.update(
            "INSERT INTO users (user_id, password, name, email, phone) VALUES (?, ?, ?, ?, ?)",
            user.getUserId(), user.getPassword(), user.getName(), 
            user.getEmail(), user.getPhone());
    }

    public List<User> findAll() {
        return jdbcTemplate.query("SELECT * FROM users", userMapper);
    }
}
