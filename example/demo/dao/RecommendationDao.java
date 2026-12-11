package com.example.demo.dao;

import com.example.demo.model.SizeRecommendation;
import com.example.demo.model.StyleRecommendation;
import com.example.demo.model.VirtualTryOn;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.List;

@Repository
public class RecommendationDao {

    private final JdbcTemplate jdbcTemplate;
    private final ProductDao productDao;

    public RecommendationDao(JdbcTemplate jdbcTemplate, ProductDao productDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.productDao = productDao;
    }

    // 1. Style Recommendations
    public int saveStyleRecommendation(StyleRecommendation rec) {
        String sql = "INSERT INTO style_recommendation (user_id, occasion, style, colour, budget, recommended_product_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                rec.getUserId(),
                rec.getOccasion(),
                rec.getStyle(),
                rec.getColour(),
                rec.getBudget(),
                rec.getRecommendedProductId()
        );
    }

    public List<StyleRecommendation> getStyleRecommendationsByUser(int userId) {
        String sql = "SELECT * FROM style_recommendation WHERE user_id = ? ORDER BY recommendation_id DESC LIMIT 10";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            StyleRecommendation r = new StyleRecommendation();
            r.setRecommendationId(rs.getInt("recommendation_id"));
            r.setUserId(rs.getInt("user_id"));
            r.setOccasion(rs.getString("occasion"));
            r.setStyle(rs.getString("style"));
            r.setColour(rs.getString("colour"));
            r.setBudget(rs.getBigDecimal("budget"));
            int prodId = rs.getInt("recommended_product_id");
            r.setRecommendedProductId(prodId);
            r.setProduct(productDao.getProductById(prodId));
            try { r.setCreatedAt(rs.getTimestamp("created_at")); } catch (SQLException ignored) {}
            return r;
        }, userId);
    }

    // 2. Size Recommendations
    public int saveSizeRecommendation(SizeRecommendation sizeRec) {
        String sql = "INSERT INTO size_recommendation (user_id, bust, waist, hip, recommended_size) " +
                     "VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                sizeRec.getUserId(),
                sizeRec.getBust(),
                sizeRec.getWaist(),
                sizeRec.getHip(),
                sizeRec.getRecommendedSize()
        );
    }

    public List<SizeRecommendation> getSizeRecommendationsByUser(int userId) {
        String sql = "SELECT * FROM size_recommendation WHERE user_id = ? ORDER BY size_id DESC LIMIT 5";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SizeRecommendation s = new SizeRecommendation();
            s.setSizeId(rs.getInt("size_id"));
            s.setUserId(rs.getInt("user_id"));
            s.setBust(rs.getBigDecimal("bust"));
            s.setWaist(rs.getBigDecimal("waist"));
            s.setHip(rs.getBigDecimal("hip"));
            s.setRecommendedSize(rs.getString("recommended_size"));
            s.setCreatedAt(rs.getTimestamp("created_at"));
            return s;
        }, userId);
    }

    // 3. Virtual Try-On
    public int saveVirtualTryOn(VirtualTryOn tryOn) {
        String sql = "INSERT INTO virtual_try_on (user_id, product_id, input_image_path, result_image_path, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        org.springframework.jdbc.support.KeyHolder keyHolder = new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            java.sql.PreparedStatement ps = connection.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, tryOn.getUserId());
            ps.setInt(2, tryOn.getProductId());
            ps.setString(3, tryOn.getInputImagePath());
            ps.setString(4, tryOn.getResultImagePath());
            ps.setString(5, tryOn.getStatus() != null ? tryOn.getStatus() : "Completed (Prototype)");
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            int genId = keyHolder.getKey().intValue();
            tryOn.setTryOnId(genId);
            return genId;
        }
        return 1;
    }

    public List<VirtualTryOn> getTryOnsByUser(int userId) {
        String sql = "SELECT v.*, p.name AS product_name, p.image AS product_image " +
                     "FROM virtual_try_on v " +
                     "JOIN product p ON v.product_id = p.product_id OR v.product_id = p.id " +
                     "WHERE v.user_id = ? " +
                     "ORDER BY v.try_on_id DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            VirtualTryOn v = new VirtualTryOn();
            v.setTryOnId(rs.getInt("try_on_id"));
            v.setUserId(rs.getInt("user_id"));
            v.setProductId(rs.getInt("product_id"));
            v.setProductName(rs.getString("product_name"));
            v.setProductImage(rs.getString("product_image"));
            v.setInputImagePath(rs.getString("input_image_path"));
            v.setResultImagePath(rs.getString("result_image_path"));
            v.setStatus(rs.getString("status"));
            v.setCreatedAt(rs.getTimestamp("created_at"));
            return v;
        }, userId);
    }

    public int deleteVirtualTryOn(int userId, String photoPath) {
        String sql = "DELETE FROM virtual_try_on WHERE user_id = ? AND (input_image_path = ? OR result_image_path = ?)";
        return jdbcTemplate.update(sql, userId, photoPath, photoPath);
    }
}
