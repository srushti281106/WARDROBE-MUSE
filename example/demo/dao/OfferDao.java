
package com.example.demo.dao;

import com.example.demo.model.Offer;
import com.example.demo.model.CouponUsage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class OfferDao {

    private final JdbcTemplate jdbcTemplate;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final TypeReference<List<Integer>> INTEGER_LIST_TYPE =
            new TypeReference<List<Integer>>() {};

    public OfferDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ---------- JSON HELPERS ----------

    private static String toJson(List<Integer> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }

        try {
            return OBJECT_MAPPER.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "Unable to convert offer applicability data to JSON", e);
        }
    }

    private static List<Integer> fromJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }

        try {
            return OBJECT_MAPPER.readValue(json, INTEGER_LIST_TYPE);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Invalid JSON data in offer applicability column", e);
        }
    }

    private static boolean hasMatchingId(
            List<Integer> allowedIds,
            List<Integer> selectedIds) {

        if (allowedIds == null || allowedIds.isEmpty()) {
            return true;
        }
                

        if (selectedIds == null || selectedIds.isEmpty()) {
            return false;
                
        }

        return selectedIds.stream()
                .filter(id -> id != null)
                .anyMatch(allowedIds::contains);
    }

                
    private static java.time.LocalDateTime getDateTime(
                
            ResultSet rs, String column) throws java.sql.SQLException {

        Timestamp timestamp = rs.getTimestamp(column);

        return timestamp == null
                ? null
                : timestamp.toLocalDateTime();
    }

    // ---------- ROW MAPPER ----------

    private final RowMapper<Offer> offerMapper = (rs, rowNum) -> {

        Offer offer = new Offer();

        offer.setOfferId(rs.getInt("offer_id"));
        offer.setTitle(rs.getString("title"));
        offer.setCouponCode(rs.getString("coupon_code"));
        offer.setDescription(rs.getString("description"));

        offer.setDiscountType(rs.getString("discount_type"));
        offer.setDiscountValue(rs.getDouble("discount_value"));
        offer.setMinOrderAmount(rs.getDouble("min_order_amount"));

        offer.setMaxDiscountAmount(
                rs.getObject("max_discount_amount", Double.class));

        offer.setStartDate(getDateTime(rs, "start_date"));
        offer.setExpiryDate(getDateTime(rs, "expiry_date"));

        offer.setUsageLimit(
                rs.getObject("usage_limit", Integer.class));

        offer.setPerCustomerLimit(
                rs.getObject("per_customer_limit", Integer.class));

        offer.setApplicableProducts(
                fromJson(rs.getString("applicable_products")));

        offer.setApplicableCategories(
                fromJson(rs.getString("applicable_categories")));

        offer.setApplicableBoutiques(
                fromJson(rs.getString("applicable_boutiques")));

        offer.setNewCustomerOnly(
                rs.getBoolean("new_customer_only"));

        offer.setStackable(rs.getBoolean("stackable"));
        offer.setActive(rs.getBoolean("is_active"));

        offer.setCreatedBy(
                rs.getObject("created_by", Integer.class));

        offer.setCreatedAt(getDateTime(rs, "created_at"));
        offer.setUpdatedAt(getDateTime(rs, "updated_at"));

        return offer;
    };

    // ---------- CRUD ----------

    public List<Offer> getAllOffers() {

        String sql = """
                SELECT *
                FROM offers
                ORDER BY offer_id DESC
                """;

        return jdbcTemplate.query(sql, offerMapper);
    }

    public Optional<Offer> getOfferById(int offerId) {

        String sql = "SELECT * FROM offers WHERE offer_id = ?";

        List<Offer> offers =
                jdbcTemplate.query(sql, offerMapper, offerId);

        return offers.stream().findFirst();
    }

    public Optional<Offer> getOfferByCode(String code) {

        if (code == null || code.isBlank()) {
            return Optional.empty();
        }

        String sql = "SELECT * FROM offers WHERE coupon_code = ?";

        List<Offer> offers = jdbcTemplate.query(
                sql,
                offerMapper,
                code.trim().toUpperCase()
        );

        return offers.stream().findFirst();
    }

    // ---------- CREATE OFFER ----------

    public int createOffer(Offer offer) {

        String sql = """
                INSERT INTO offers (
                    title,
                    coupon_code,
                    description,
                    discount_type,
                    discount_value,
                    min_order_amount,
                    max_discount_amount,
                    start_date,
                    expiry_date,
                    usage_limit,
                    per_customer_limit,
                    applicable_products,
                    applicable_categories,
                    applicable_boutiques,
                    new_customer_only,
                    stackable,
                    is_active,
                    created_by
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        return jdbcTemplate.update(
                sql,
                offer.getTitle(),
                offer.getCouponCode(),
                offer.getDescription(),
                offer.getDiscountType(),
                offer.getDiscountValue(),
                offer.getMinOrderAmount(),
                offer.getMaxDiscountAmount(),
                offer.getStartDate(),
                offer.getExpiryDate(),
                offer.getUsageLimit(),
                offer.getPerCustomerLimit(),
                toJson(offer.getApplicableProducts()),
                toJson(offer.getApplicableCategories()),
                toJson(offer.getApplicableBoutiques()),
                offer.isNewCustomerOnly(),
                offer.isStackable(),
                offer.isActive(),
                offer.getCreatedBy()
        );
    }

    // ---------- UPDATE OFFER ----------

    public int updateOffer(Offer offer) {

        String sql = """
                UPDATE offers SET
                    title = ?,
                    description = ?,
                    discount_type = ?,
                    discount_value = ?,
                    min_order_amount = ?,
                    max_discount_amount = ?,
                    start_date = ?,
                    expiry_date = ?,
                    usage_limit = ?,
                    per_customer_limit = ?,
                    applicable_products = ?,
                    applicable_categories = ?,
                    applicable_boutiques = ?,
                    new_customer_only = ?,
                    stackable = ?,
                    is_active = ?
                WHERE offer_id = ?
                """;

        return jdbcTemplate.update(
                sql,
                offer.getTitle(),
                offer.getDescription(),
                offer.getDiscountType(),
                offer.getDiscountValue(),
                offer.getMinOrderAmount(),
                offer.getMaxDiscountAmount(),
                offer.getStartDate(),
                offer.getExpiryDate(),
                offer.getUsageLimit(),
                offer.getPerCustomerLimit(),
                toJson(offer.getApplicableProducts()),
                toJson(offer.getApplicableCategories()),
                toJson(offer.getApplicableBoutiques()),
                offer.isNewCustomerOnly(),
                offer.isStackable(),
                offer.isActive(),
                offer.getOfferId()
        );
    }

    // ---------- DELETE OFFER ----------

    public int deleteOffer(int offerId) {

        return jdbcTemplate.update(
                "DELETE FROM offers WHERE offer_id = ?",
                offerId
        );
    }

    // ---------- VALIDATE COUPON ----------

    public Optional<Offer> validateCoupon(
            String code,
            int userId,
            double orderAmount,
            List<Integer> productIds,
            List<Integer> categoryIds,
            int boutiqueId) {

        if (code == null || code.isBlank() || orderAmount < 0) {
            return Optional.empty();
        }

        String sql = """
                SELECT *
                FROM offers
                WHERE coupon_code = ?
                  AND is_active = 1
                  AND start_date <= NOW()
                  AND expiry_date >= NOW()
                """;

        List<Offer> offers = jdbcTemplate.query(
                sql,
                offerMapper,
                code.trim().toUpperCase()
        );

        if (offers.isEmpty()) {
            return Optional.empty();
        }

        Offer offer = offers.get(0);

        // Minimum order amount
        if (orderAmount < offer.getMinOrderAmount()) {
            return Optional.empty();
        }

        // Overall usage limit
        if (offer.getUsageLimit() != null) {

            Long used = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM coupon_usage WHERE offer_id = ?",
                    Long.class,
                    offer.getOfferId()
            );

            if (used != null && used >= offer.getUsageLimit()) {
                return Optional.empty();
            }
        }

        // Per-customer usage limit
        if (offer.getPerCustomerLimit() != null) {

            Long customerUsed = jdbcTemplate.queryForObject(
                    """
                    SELECT COUNT(*)
                    FROM coupon_usage
                    WHERE offer_id = ? AND user_id = ?
                    """,
                    Long.class,
                    offer.getOfferId(),
                    userId
            );

            if (customerUsed != null
                    && customerUsed >= offer.getPerCustomerLimit()) {
                return Optional.empty();
            }
        }

        // New customer restriction
        if (offer.isNewCustomerOnly()) {

            Long pastOrders = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM orders WHERE user_id = ?",
                    Long.class,
                    userId
            );

            if (pastOrders != null && pastOrders > 0) {
                return Optional.empty();
            }
        }

        // Product applicability
        if (!hasMatchingId(
                offer.getApplicableProducts(),
                productIds)) {
            return Optional.empty();
        }

        // Category applicability
        if (!hasMatchingId(
                offer.getApplicableCategories(),
                categoryIds)) {
            return Optional.empty();
        }

        // Boutique applicability
        List<Integer> allowedBoutiques =
                offer.getApplicableBoutiques();

        if (allowedBoutiques != null
                && !allowedBoutiques.isEmpty()
                && !allowedBoutiques.contains(boutiqueId)) {
            return Optional.empty();
        }

        return Optional.of(offer);
    }

    // ---------- RECORD COUPON USAGE ----------

    public int recordUsage(
            int offerId,
            String orderId,
            int userId,
            double discount) {

        String sql = """
                INSERT INTO coupon_usage (
                    offer_id,
                    order_id,
                    user_id,
                    discount_applied
                )
                VALUES (?, ?, ?, ?)
                """;

        return jdbcTemplate.update(
                sql,
                offerId,
                orderId,
                userId,
                discount
        );
    }

    // ---------- USAGE STATISTICS ----------

    public List<CouponUsage> getUsageStats() {

        String sql = """
                SELECT *
                FROM coupon_usage
                ORDER BY used_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            CouponUsage usage = new CouponUsage();

            usage.setUsageId(rs.getInt("usage_id"));
            usage.setOfferId(rs.getInt("offer_id"));
            usage.setOrderId(rs.getString("order_id"));
            usage.setUserId(rs.getInt("user_id"));

            usage.setDiscountApplied(
                    rs.getDouble("discount_applied"));

            usage.setUsedAt(getDateTime(rs, "used_at"));

            return usage;
        });
    }
}
