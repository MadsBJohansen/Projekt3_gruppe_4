package com.gruppe4.projekt3_gruppe_4.repository;

import com.gruppe4.projekt3_gruppe_4.enums.Role;
import com.gruppe4.projekt3_gruppe_4.model.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserRepo {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
           User user = new User(rs.getInt("id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    Role.valueOf(rs.getString("role")));
                    user.setActive(rs.getBoolean("active"));
                    return user;
    };

    // Ansvarlig: Gustav Clement
    public UserRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Ansvarlig: Gustav Clement
    public User findByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        try {
            return jdbcTemplate.queryForObject(sql, userRowMapper, username);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Ansvarlig: Gustav Clement
    public User findUserById(int id) {
        String sql = "SELECT * FROM user WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, userRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // Ansvarlige: Gustav Clement, Mads Johansen
    public void saveUser(User user) {
        String sql = "INSERT INTO user(first_name, last_name, username, password_hash, role) VALUES (?, ?, ?, ?, ?)";

        try {
            jdbcTemplate.update(sql,
                    user.getFirstName(),
                    user.getLastName(),
                    user.getUsername(),
                    user.getPasswordHash(),
                    user.getRole().name());
        } catch (EmptyResultDataAccessException e) {
            throw new RuntimeException("Could not save user", e);
        }
    }

    // Ansvarlig: Gustav Clement
    public List<User> findAllUsers() {
        String sql = "SELECT * FROM user";
        return jdbcTemplate.query(sql, userRowMapper);
    }

    // Ansvarlig: Gustav Clement
    public List<User> findAllUsersByRole(Role role) {
        String sql = "SELECT * FROM user WHERE role = ?";
        return jdbcTemplate.query(sql, userRowMapper, role.name());
    }

    // Ansvarlige: Gustav Clement, Aleni Agami
    public void updateUser (User user) {
        String sql = """
                    UPDATE user
                    SET first_name = ?,
                        last_name = ?,
                        username = ?,
                        role = ?
                    WHERE id = ?
                """;
        jdbcTemplate.update(sql,
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                user.getRole().name(),
                user.getId());
    }

    // Ansvarlig: Gustav Clement
    public void updateActiveStatus(int userId, boolean active) {
        String sql = """
                UPDATE user
                SET active = ?
                WHERE id = ?
                """;
        jdbcTemplate.update(sql, active, userId);
    }
}
