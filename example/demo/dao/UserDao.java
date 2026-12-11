package com.example.demo.dao;

import com.example.demo.model.User;
import com.example.demo.service.PasswordService;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordService passwordService;

    public UserDao(JdbcTemplate jdbcTemplate, PasswordService passwordService) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordService = passwordService;
    }

    private final RowMapper<User> userRowMapper = (ResultSet rs, int rowNum) -> {
        User user = new User();
        int userId = 0;
        try {
            userId = rs.getInt("user_id");
        } catch (SQLException ignored) {}
        if (userId == 0) {
            try { userId = rs.getInt("id"); } catch (SQLException ignored) {}
        }
        user.setUserId(userId);
        user.setId(userId);

        try { user.setFullName(rs.getString("full_name")); } catch (SQLException ignored) {}
        try { user.setFirstName(rs.getString("first_name")); } catch (SQLException ignored) {}
        try { user.setLastName(rs.getString("last_name")); } catch (SQLException ignored) {}

        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));

        try { user.setNearestBoutiqueId(rs.getInt("nearest_boutique_id")); } catch (SQLException ignored) {}
        try { user.setCreatedAt(rs.getTimestamp("created_at")); } catch (SQLException ignored) {}
        try { user.setProfileImage(rs.getString("profile_image")); } catch (SQLException ignored) {}
        try {
            String st = rs.getString("status");
            user.setStatus(st != null ? st : "Active");
        } catch (SQLException ignored) {
            user.setStatus("Active");
        }
        return user;
    };

    public int insertUser(User user) {
        String hashedPassword = user.getPassword();
        if (hashedPassword != null && !passwordService.isBCrypt(hashedPassword)) {
            hashedPassword = passwordService.encode(hashedPassword);
        }

        String fullName = user.getFullName();
        String firstName = user.getFirstName();
        String lastName = user.getLastName();

        if (firstName == null || firstName.trim().isEmpty()) {
            if (fullName != null && !fullName.trim().isEmpty()) {
                String[] parts = fullName.trim().split("\\s+", 2);
                firstName = parts[0];
                if (parts.length > 1 && (lastName == null || lastName.trim().isEmpty())) {
                    lastName = parts[1];
                }
            } else {
                firstName = "Client";
            }
        }
        if (lastName == null) lastName = "";
        if (fullName == null || fullName.trim().isEmpty()) {
            fullName = (firstName + " " + lastName).trim();
        }

        String sql = "INSERT INTO users (full_name, first_name, last_name, email, phone, password, role, nearest_boutique_id, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        org.springframework.jdbc.support.KeyHolder keyHolder = new org.springframework.jdbc.support.GeneratedKeyHolder();
        String finalFullName = fullName;
        String finalFirstName = firstName;
        String finalLastName = lastName;
        String finalHashedPassword = hashedPassword;
        String finalStatus = user.getStatus() != null ? user.getStatus() : "Active";

        int rows = jdbcTemplate.update(connection -> {
            java.sql.PreparedStatement ps = connection.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, finalFullName);
            ps.setString(2, finalFirstName);
            ps.setString(3, finalLastName);
            ps.setString(4, user.getEmail().trim());
            ps.setString(5, user.getPhone() != null ? user.getPhone().trim() : "");
            ps.setString(6, finalHashedPassword);
            ps.setString(7, user.getRole() != null ? user.getRole().trim().toLowerCase() : "customer");
            ps.setInt(8, user.getNearestBoutiqueId() != null ? user.getNearestBoutiqueId() : 1);
            ps.setString(9, finalStatus);
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            int genId = keyHolder.getKey().intValue();
            user.setId(genId);
            user.setUserId(genId);
            try {
                jdbcTemplate.update("UPDATE users SET user_id = ? WHERE id = ? AND (user_id IS NULL OR user_id = 0)", genId, genId);
            } catch (Exception ignored) {}
        }
        return rows;
    }

    public User getUserById(int id) {
        try {
            String sql = "SELECT * FROM users WHERE user_id = ? OR id = ? LIMIT 1";
            return jdbcTemplate.queryForObject(sql, userRowMapper, id, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public User getUserByEmail(String email) {
        try {
            String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";
            return jdbcTemplate.queryForObject(sql, userRowMapper, email);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public User authenticate(String email, String rawPassword) {
        User user = getUserByEmail(email);
        if (user == null || user.getPassword() == null) return null;

        if (passwordService.matches(rawPassword, user.getPassword())) {
            // Auto-upgrade legacy plaintext password to BCrypt
            if (!passwordService.isBCrypt(user.getPassword())) {
                String newHash = passwordService.encode(rawPassword);
                try {
                    jdbcTemplate.update("UPDATE users SET password = ? WHERE user_id = ? OR id = ?", newHash, user.getId(), user.getId());
                } catch (Exception ignored) {}
            }
            return user;
        }
        return null;
    }

    public List<User> getAllUsers() {
        String sql = "SELECT * FROM users ORDER BY COALESCE(user_id, id) ASC";
        return jdbcTemplate.query(sql, userRowMapper);
    }

    public int updateProfileImage(int id, String profileImage) {
        return jdbcTemplate.update("UPDATE users SET profile_image = ? WHERE user_id = ? OR id = ?", profileImage, id, id);
    }

    public int updateUserProfile(User user) {
        String sql = "UPDATE users SET full_name = ?, first_name = ?, last_name = ?, phone = ?, nearest_boutique_id = ? WHERE user_id = ? OR id = ?";
        return jdbcTemplate.update(sql,
                user.getFullName(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getNearestBoutiqueId() != null ? user.getNearestBoutiqueId() : 1,
                user.getId(),
                user.getId()
        );
    }

    public int updateUserRole(int id, String role) {
        return jdbcTemplate.update("UPDATE users SET role = ? WHERE user_id = ? OR id = ?", role, id, id);
    }

    public int updatePassword(int id, String newPassword) {
        String hashed = passwordService.encode(newPassword);
        return jdbcTemplate.update("UPDATE users SET password = ? WHERE user_id = ? OR id = ?", hashed, id, id);
    }

    public int deleteUser(int id) {
        return jdbcTemplate.update("DELETE FROM users WHERE user_id = ? OR id = ?", id, id);
    }

    public int updateUserStatus(int id, String status) {
        return jdbcTemplate.update("UPDATE users SET status = ? WHERE user_id = ? OR id = ?", status, id, id);
    }

    public int updateStaffUser(int id, String fullName, String email, String phone, String status, Integer boutiqueId) {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, status = ?, nearest_boutique_id = COALESCE(?, nearest_boutique_id) WHERE user_id = ? OR id = ?";
        return jdbcTemplate.update(sql, fullName, email, phone, status != null ? status : "Active", boutiqueId, id, id);
    }

    public int countAdmins() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE LOWER(role) = 'admin'", Integer.class);
        return count != null ? count : 0;
    }
}
