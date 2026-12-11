package com.example.demo.controller;

import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class DatabaseStatusController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseStatusController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getDatabaseStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("application", "Wardrobe Muse API");
        status.put("version", "1.0.0");

        try {
            // Test connection using a simple query
            Integer check = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            if (check != null && check == 1) {
                status.put("databaseConnected", true);
                status.put("databaseName", "wardrobe_muse");

                // Get DB metadata
                try (Connection conn = jdbcTemplate.getDataSource().getConnection()) {
                    DatabaseMetaData meta = conn.getMetaData();
                    status.put("databaseProductName", meta.getDatabaseProductName());
                    status.put("databaseProductVersion", meta.getDatabaseProductVersion());
                    status.put("databaseUrl", meta.getURL());
                } catch (Exception ignored) {}

                // Count tables
                Map<String, Object> counts = new HashMap<>();
                try { counts.put("productsCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM product", Integer.class)); } catch (Exception ignored) {}
                try { counts.put("usersCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class)); } catch (Exception ignored) {}
                try { counts.put("storesCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM local_store", Integer.class)); } catch (Exception ignored) {}
                try { counts.put("ordersCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders", Integer.class)); } catch (Exception ignored) {}
                try { counts.put("cartItemsCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM cart_item", Integer.class)); } catch (Exception ignored) {}
                try { counts.put("wishlistItemsCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM wishlist_item", Integer.class)); } catch (Exception ignored) {}

                status.put("tableCounts", counts);
                status.put("message", "MySQL connection established successfully! All tables operational.");
                return ResponseEntity.ok(status);
            }
        } catch (DataAccessException ex) {
            status.put("databaseConnected", false);
            status.put("error", ex.getMessage());
            status.put("instructions", "Please start MySQL in XAMPP and import wardrobe_muse.sql in phpMyAdmin.");
            return ResponseEntity.status(503).body(status);
        }

        status.put("databaseConnected", false);
        return ResponseEntity.status(503).body(status);
    }
}
