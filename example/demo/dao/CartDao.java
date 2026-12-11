package com.example.demo.dao;

import com.example.demo.model.CartItem;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;

@Repository
public class CartDao {

    private final JdbcTemplate jdbcTemplate;

    public CartDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<CartItem> cartItemRowMapper = (ResultSet rs, int rowNum) -> {
        CartItem item = new CartItem();
        item.setId(rs.getInt("id"));
        item.setUserId(rs.getInt("user_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setName(rs.getString("product_name"));
        item.setImage(rs.getString("image_url"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setSize(rs.getString("size"));
        item.setColor(rs.getString("color"));
        item.setStoreId(rs.getInt("store_id"));
        item.setStoreName(rs.getString("store_name"));
        item.setQty(rs.getInt("quantity"));
        item.setIsExpress(rs.getBoolean("is_express"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        return item;
    };

    public List<CartItem> getCartByUserId(int userId) {
        String sql = "SELECT c.id, c.user_id, c.product_id, p.name AS product_name, p.image_url, p.price, " +
                     "c.size, c.color, c.store_id, s.name AS store_name, c.quantity, p.is_express, c.created_at " +
                     "FROM cart_item c " +
                     "JOIN product p ON c.product_id = p.id " +
                     "LEFT JOIN local_store s ON c.store_id = s.id " +
                     "WHERE c.user_id = ? " +
                     "ORDER BY c.id DESC";
        return jdbcTemplate.query(sql, cartItemRowMapper, userId);
    }

    public int addToCart(CartItem item) {
        // Check if item already exists for user with same product, size, and store
        String checkSql = "SELECT id, quantity FROM cart_item WHERE user_id = ? AND product_id = ? AND size = ? AND (store_id = ? OR (store_id IS NULL AND ? IS NULL))";
        try {
            Integer existingId = jdbcTemplate.queryForObject(
                checkSql,
                (rs, rowNum) -> rs.getInt("id"),
                item.getUserId(), item.getProductId(), item.getSize(), item.getStoreId(), item.getStoreId()
            );
            if (existingId != null && existingId > 0) {
                String updateSql = "UPDATE cart_item SET quantity = quantity + ? WHERE id = ?";
                int qtyToAdd = (item.getQty() != null && item.getQty() > 0) ? item.getQty() : 1;
                return jdbcTemplate.update(updateSql, qtyToAdd, existingId);
            }
        } catch (EmptyResultDataAccessException ignored) {
            // Item does not exist yet, continue to insert
        }

        String insertSql = "INSERT INTO cart_item (user_id, product_id, size, color, store_id, quantity) VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(insertSql,
                item.getUserId() != null ? item.getUserId() : 1,
                item.getProductId(),
                item.getSize() != null ? item.getSize() : "M",
                item.getColor() != null ? item.getColor() : "Classic",
                item.getStoreId() != null ? item.getStoreId() : 1,
                item.getQty() != null && item.getQty() > 0 ? item.getQty() : 1
        );
    }

    public int updateQuantity(int cartItemId, int delta) {
        String fetchSql = "SELECT quantity FROM cart_item WHERE id = ?";
        try {
            int currentQty = jdbcTemplate.queryForObject(fetchSql, Integer.class, cartItemId);
            int newQty = currentQty + delta;
            if (newQty <= 0) {
                return removeCartItem(cartItemId);
            } else {
                String updateSql = "UPDATE cart_item SET quantity = ? WHERE id = ?";
                return jdbcTemplate.update(updateSql, newQty, cartItemId);
            }
        } catch (EmptyResultDataAccessException e) {
            return 0;
        }
    }

    public int removeCartItem(int cartItemId) {
        String sql = "DELETE FROM cart_item WHERE id = ?";
        return jdbcTemplate.update(sql, cartItemId);
    }

    public int clearCart(int userId) {
        String sql = "DELETE FROM cart_item WHERE user_id = ?";
        return jdbcTemplate.update(sql, userId);
    }
}
