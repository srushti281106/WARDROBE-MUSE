package com.example.demo.dao;

import com.example.demo.model.Category;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;

@Repository
public class CategoryDao {

    private final JdbcTemplate jdbcTemplate;

    public CategoryDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Category> categoryRowMapper = (ResultSet rs, int rowNum) -> {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setCode(rs.getString("code"));
        c.setName(rs.getString("name"));
        c.setDescription(rs.getString("description"));
        return c;
    };

    public List<Category> getAllCategories() {
        String sql = "SELECT c.*, (SELECT COUNT(*) FROM product p WHERE LOWER(p.category_code) = LOWER(c.code)) AS product_count " +
                     "FROM category c ORDER BY c.id ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Category c = new Category();
            c.setId(rs.getInt("id"));
            c.setCode(rs.getString("code"));
            c.setName(rs.getString("name"));
            c.setDescription(rs.getString("description"));
            c.setProductCount(rs.getInt("product_count"));
            return c;
        });
    }

    public Category getCategoryById(int id) {
        try {
            String sql = "SELECT * FROM category WHERE id = ?";
            return jdbcTemplate.queryForObject(sql, categoryRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Category getCategoryByCode(String code) {
        try {
            String sql = "SELECT * FROM category WHERE LOWER(code) = LOWER(?)";
            return jdbcTemplate.queryForObject(sql, categoryRowMapper, code);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public int insertCategory(Category category) {
        String sql = "INSERT INTO category (code, name, description) VALUES (?, ?, ?)";
        return jdbcTemplate.update(sql, category.getCode().toLowerCase().trim(), category.getName().trim(), category.getDescription());
    }

    public int updateCategory(Category category) {
        String sql = "UPDATE category SET name = ?, description = ? WHERE id = ?";
        return jdbcTemplate.update(sql, category.getName().trim(), category.getDescription(), category.getId());
    }

    public int deleteCategory(int id) {
        // First check if any products are associated
        String checkSql = "SELECT COUNT(*) FROM product WHERE category_code = (SELECT code FROM category WHERE id = ?)";
        Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, id);
        if (count != null && count > 0) {
            return -1; // Cannot delete category with linked products
        }
        String sql = "DELETE FROM category WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
}
