package com.example.demo.dao;

import com.example.demo.model.Product;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ProductDao {

    private final JdbcTemplate jdbcTemplate;

    public ProductDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Product> productRowMapper = (ResultSet rs, int rowNum) -> {
        Product p = new Product();
        int pid = 0;
        try { pid = rs.getInt("product_id"); } catch (SQLException ignored) {}
        if (pid == 0) {
            try { pid = rs.getInt("id"); } catch (SQLException ignored) {}
        }
        p.setProductId(pid);
        p.setId(pid);

        p.setName(rs.getString("name"));
        p.setBrand(rs.getString("brand"));
        
        try { p.setCategoryId(rs.getInt("category_id")); } catch (SQLException ignored) {}
        try { p.setCategory(rs.getString("category_code")); } catch (SQLException ignored) {}

        p.setStyle(rs.getString("style"));

        try { p.setColour(rs.getString("colour")); } catch (SQLException ignored) {}
        if (p.getColour() == null) {
            try { p.setColour(rs.getString("color")); } catch (SQLException ignored) {}
        }

        p.setPrice(rs.getBigDecimal("price"));
        try { p.setOldPrice(rs.getBigDecimal("old_price")); } catch (SQLException ignored) {}
        try { p.setDiscount(rs.getString("discount")); } catch (SQLException ignored) {}
        try { p.setRating(rs.getDouble("rating")); } catch (SQLException ignored) {}
        try { p.setReviewsCount(rs.getInt("reviews_count")); } catch (SQLException ignored) {}
        p.setDescription(rs.getString("description"));

        String img = null;
        try { img = rs.getString("image"); } catch (SQLException ignored) {}
        if (img == null || img.isEmpty()) {
            try { img = rs.getString("image_url"); } catch (SQLException ignored) {}
        }
        // Preserve exact filename including .jpg.jpg
        p.setImage(img);
        p.setImageUrl(img);

        try { p.setImagesJson(rs.getString("images_json")); } catch (SQLException ignored) {}
        try { p.setSizes(rs.getString("sizes")); } catch (SQLException ignored) {}
        try { p.setIsExpress(rs.getBoolean("is_express")); } catch (SQLException ignored) {}
        try { p.setCollection(rs.getString("collection")); } catch (SQLException ignored) {}
        try { p.setBadge(rs.getString("badge")); } catch (SQLException ignored) {}

        try {
            p.setStock(rs.getInt("stock"));
        } catch (SQLException e) {
            p.setStock(10);
        }
        try { p.setCreatedAt(rs.getTimestamp("created_at")); } catch (SQLException ignored) {}
        return p;
    };

    public List<Product> getAllProducts() {
        String sql = "SELECT * FROM product ORDER BY COALESCE(product_id, id) ASC";
        return jdbcTemplate.query(sql, productRowMapper);
    }

    public Product getProductById(int id) {
        try {
            String sql = "SELECT * FROM product WHERE product_id = ? OR id = ? LIMIT 1";
            return jdbcTemplate.queryForObject(sql, productRowMapper, id, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Product> getProductsByCategory(String categoryCode) {
        String sql = "SELECT * FROM product WHERE LOWER(category_code) = LOWER(?) OR category_id = (SELECT COALESCE(category_id, id) FROM category WHERE LOWER(code) = LOWER(?) LIMIT 1) ORDER BY COALESCE(product_id, id) ASC";
        return jdbcTemplate.query(sql, productRowMapper, categoryCode, categoryCode);
    }

    public int getNextProductId() {
        Integer max = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(COALESCE(product_id, id)), 0) FROM product", Integer.class);
        return (max != null ? max : 0) + 1;
    }

    public int insertProduct(Product p) {
        int newId = (p.getProductId() != null && p.getProductId() > 0) ? p.getProductId() : getNextProductId();
        p.setProductId(newId);
        p.setId(newId);
        int stock = (p.getStock() != null) ? p.getStock() : 10;
        String categoryCode = p.getCategory() != null ? p.getCategory().toLowerCase() : "gown";
        Integer categoryId = p.getCategoryId();
        if (categoryId == null || categoryId == 0) {
            try {
                categoryId = jdbcTemplate.queryForObject("SELECT COALESCE(category_id, id) FROM category WHERE LOWER(code) = LOWER(?) LIMIT 1", Integer.class, categoryCode);
            } catch (Exception ignored) {
                categoryId = 1;
            }
        }

        String image = p.getImage() != null ? p.getImage() : "images/gown.jpg";

        String sql = "INSERT INTO product (product_id, id, name, brand, category_id, category_code, style, colour, color, price, old_price, discount, rating, reviews_count, description, image, image_url, images_json, sizes, is_express, collection, badge, stock) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        int rows = jdbcTemplate.update(sql,
                newId,
                newId,
                p.getName(),
                p.getBrand() != null ? p.getBrand() : "Wardrobe Muse",
                categoryId,
                categoryCode,
                p.getStyle(),
                p.getColour() != null ? p.getColour() : p.getColor(),
                p.getColor() != null ? p.getColor() : p.getColour(),
                p.getPrice(),
                p.getOldPrice(),
                p.getDiscount(),
                p.getRating() != null ? p.getRating() : 4.8,
                p.getReviewsCount() != null ? p.getReviewsCount() : 0,
                p.getDescription(),
                image,
                image,
                p.getImagesJson() != null ? p.getImagesJson() : "[\"" + image + "\"]",
                p.getSizes() != null ? p.getSizes() : "XS,S,M,L,XL",
                p.getIsExpress() != null ? p.getIsExpress() : true,
                p.getCollection() != null ? p.getCollection() : "best",
                p.getBadge() != null ? p.getBadge() : "BEST SELLER",
                stock
        );

        // Also add initial stock to store_product for Store 1
        try {
            jdbcTemplate.update("INSERT INTO store_product (product_id, store_id, size, stock_qty, stock_quantity, store_price) VALUES (?, 1, 'All Sizes', ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE stock_qty = ?, stock_quantity = ?, store_price = ?", newId, stock, stock, p.getPrice(), stock, stock, p.getPrice());
        } catch (Exception ignored) {}

        return rows;
    }

    public int updateProduct(Product p) {
        int id = p.getProductId() != null ? p.getProductId() : p.getId();
        String image = p.getImage();
        int stock = (p.getStock() != null) ? p.getStock() : 10;
        String imagesJson = p.getImagesJson();

        String sql;
        int rows;
        if (imagesJson != null && !imagesJson.trim().isEmpty()) {
            sql = "UPDATE product SET name = ?, brand = ?, category_code = ?, price = ?, old_price = ?, discount = ?, " +
                  "description = ?, image = ?, image_url = ?, images_json = ?, sizes = ?, stock = ? WHERE product_id = ? OR id = ?";
            rows = jdbcTemplate.update(sql,
                    p.getName(),
                    p.getBrand() != null ? p.getBrand() : "Wardrobe Muse",
                    p.getCategory(),
                    p.getPrice(),
                    p.getOldPrice(),
                    p.getDiscount(),
                    p.getDescription(),
                    image,
                    image,
                    imagesJson,
                    p.getSizes(),
                    stock,
                    id,
                    id
            );
        } else {
            sql = "UPDATE product SET name = ?, brand = ?, category_code = ?, price = ?, old_price = ?, discount = ?, " +
                  "description = ?, image = ?, image_url = ?, sizes = ?, stock = ? WHERE product_id = ? OR id = ?";
            rows = jdbcTemplate.update(sql,
                    p.getName(),
                    p.getBrand() != null ? p.getBrand() : "Wardrobe Muse",
                    p.getCategory(),
                    p.getPrice(),
                    p.getOldPrice(),
                    p.getDiscount(),
                    p.getDescription(),
                    image,
                    image,
                    p.getSizes(),
                    stock,
                    id,
                    id
            );
        }

        try {
            jdbcTemplate.update("UPDATE store_product SET stock_qty = ?, stock_quantity = ? WHERE product_id = ? AND store_id = 1", stock, stock, id);
        } catch (Exception ignored) {}

        return rows;
    }

    public int updateStock(int id, int stock) {
        String sql = "UPDATE product SET stock = ? WHERE product_id = ? OR id = ?";
        int rows = jdbcTemplate.update(sql, stock, id, id);
        try {
            jdbcTemplate.update("UPDATE store_product SET stock_qty = ?, stock_quantity = ? WHERE product_id = ? AND store_id = 1", stock, stock, id);
        } catch (Exception ignored) {}
        return rows;
    }

    public int deleteProduct(int id) {
        try {
            jdbcTemplate.update("DELETE FROM store_product WHERE product_id = ?", id);
        } catch (Exception ignored) {}
        return jdbcTemplate.update("DELETE FROM product WHERE product_id = ? OR id = ?", id, id);
    }

    public List<Product> getFilteredProducts(String category, Double minPrice, Double maxPrice, Double minRating, String size, Boolean inStockOnly, String search, String sort) {
        StringBuilder sql = new StringBuilder("SELECT * FROM product WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (category != null && !category.trim().isEmpty() && !"all".equalsIgnoreCase(category)) {
            sql.append("AND (LOWER(category_code) = LOWER(?) OR category_id = (SELECT COALESCE(category_id, id) FROM category WHERE LOWER(code) = LOWER(?) LIMIT 1)) ");
            params.add(category.trim());
            params.add(category.trim());
        }

        if (minPrice != null) {
            sql.append("AND price >= ? ");
            params.add(minPrice);
        }

        if (maxPrice != null) {
            sql.append("AND price <= ? ");
            params.add(maxPrice);
        }

        if (minRating != null) {
            sql.append("AND rating >= ? ");
            params.add(minRating);
        }

        if (size != null && !size.trim().isEmpty()) {
            sql.append("AND FIND_IN_SET(?, sizes) > 0 ");
            params.add(size.trim());
        }

        if (inStockOnly != null && inStockOnly) {
            sql.append("AND stock > 0 ");
        }

        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (LOWER(name) LIKE ? OR LOWER(description) LIKE ? OR LOWER(brand) LIKE ?) ");
            String query = "%" + search.trim().toLowerCase() + "%";
            params.add(query);
            params.add(query);
            params.add(query);
        }

        if ("low-high".equalsIgnoreCase(sort)) {
            sql.append("ORDER BY price ASC");
        } else if ("high-low".equalsIgnoreCase(sort)) {
            sql.append("ORDER BY price DESC");
        } else if ("rating-high".equalsIgnoreCase(sort)) {
            sql.append("ORDER BY rating DESC");
        } else if ("newest".equalsIgnoreCase(sort)) {
            sql.append("ORDER BY COALESCE(product_id, id) DESC");
        } else {
            sql.append("ORDER BY COALESCE(product_id, id) ASC");
        }

        return jdbcTemplate.query(sql.toString(), productRowMapper, params.toArray());
    }
}
