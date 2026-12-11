package com.example.demo.dao;

import com.example.demo.model.WishlistItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;

@Repository
public class WishlistDao {

    private final JdbcTemplate jdbcTemplate;

    public WishlistDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<WishlistItem> wishlistItemRowMapper = (ResultSet rs, int rowNum) -> {
        WishlistItem item = new WishlistItem();
        item.setId(rs.getInt("id"));
        item.setUserId(rs.getInt("user_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setName(rs.getString("product_name"));
        item.setImage(rs.getString("image_url"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setOldPrice(rs.getBigDecimal("old_price"));
        item.setCategory(rs.getString("category_code"));
        item.setSizes(rs.getString("sizes"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        return item;
    };

    public List<WishlistItem> getWishlistByUserId(int userId) {
        String sql = "SELECT w.id, w.user_id, w.product_id, p.name AS product_name, p.image_url, " +
                     "p.price, p.old_price, p.category_code, p.sizes, w.created_at " +
                     "FROM wishlist_item w " +
                     "JOIN product p ON w.product_id = p.id " +
                     "WHERE w.user_id = ? " +
                     "ORDER BY w.id DESC";
        return jdbcTemplate.query(sql, wishlistItemRowMapper, userId);
    }

    public boolean isInWishlist(int userId, int productId) {
        String sql = "SELECT COUNT(*) FROM wishlist_item WHERE user_id = ? AND product_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId, productId);
        return count != null && count > 0;
    }

    public boolean toggleWishlist(int userId, int productId) {
        if (isInWishlist(userId, productId)) {
            removeWishlistItem(userId, productId);
            return false; // Removed
        } else {
            addWishlistItem(userId, productId);
            return true; // Added
        }
    }

    public int addWishlistItem(int userId, int productId) {
        if (isInWishlist(userId, productId)) return 0;
        String sql = "INSERT INTO wishlist_item (user_id, product_id) VALUES (?, ?)";
        return jdbcTemplate.update(sql, userId, productId);
    }

    public int removeWishlistItem(int userId, int productId) {
        String sql = "DELETE FROM wishlist_item WHERE user_id = ? AND product_id = ?";
        return jdbcTemplate.update(sql, userId, productId);
    }
}
