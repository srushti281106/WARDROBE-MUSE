package com.example.demo.dao;

import com.example.demo.model.Delivery;
import com.example.demo.model.DeliveryPartner;
import com.example.demo.model.LocalStore;
import com.example.demo.model.StoreProduct;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Repository
public class StoreDao {

    private final JdbcTemplate jdbcTemplate;

    public StoreDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<LocalStore> storeRowMapper = (ResultSet rs, int rowNum) -> {
        LocalStore s = new LocalStore();
        int storeId = 0;
        try {
            storeId = rs.getInt("store_id");
        } catch (SQLException ignored) {
        }
        if (storeId == 0) {
            try {
                storeId = rs.getInt("id");
            } catch (SQLException ignored) {
            }
        }
        s.setStoreId(storeId);
        s.setId(storeId);

        s.setName(rs.getString("name"));
        try {
            s.setOwnerName(rs.getString("owner_name"));
        } catch (SQLException ignored) {
        }
        try {
            s.setEmail(rs.getString("email"));
        } catch (SQLException ignored) {
        }
        s.setAddress(rs.getString("address"));
        s.setCity(rs.getString("city"));
        try {
            s.setPincode(rs.getString("pincode"));
        } catch (SQLException ignored) {
        }
        s.setPhone(rs.getString("phone"));

        try {
            s.setLatitude(rs.getBigDecimal("latitude"));
        } catch (SQLException ignored) {
        }
        try {
            s.setLongitude(rs.getBigDecimal("longitude"));
        } catch (SQLException ignored) {
        }
        try {
            s.setDistanceKm(rs.getBigDecimal("distance_km"));
        } catch (SQLException ignored) {
        }
        s.setStatus(rs.getString("status"));
        try {
            s.setPrepTimeMins(rs.getInt("prep_time_mins"));
        } catch (SQLException ignored) {
        }
        try {
            s.setExpressAvailable(rs.getBoolean("express_available"));
        } catch (SQLException ignored) {
        }

        try {
            int mgrId = rs.getInt("manager_user_id");
            if (!rs.wasNull()) {
                s.setManagerUserId(mgrId);
            }
        } catch (SQLException ignored) {
        }

        try {
            s.setManagerName(rs.getString("manager_name"));
        } catch (SQLException ignored) {
        }
        return s;
    };

    private final RowMapper<DeliveryPartner> partnerRowMapper = (ResultSet rs, int rowNum) -> {
        DeliveryPartner p = new DeliveryPartner();
        int pid = 0;
        try {
            pid = rs.getInt("partner_id");
        } catch (SQLException ignored) {
        }
        if (pid == 0) {
            try {
                pid = rs.getInt("id");
            } catch (SQLException ignored) {
            }
        }
        p.setPartnerId(pid);
        p.setId(pid);

        p.setName(rs.getString("name"));
        p.setPhone(rs.getString("phone"));
        try {
            p.setEmail(rs.getString("email"));
        } catch (SQLException ignored) {
        }

        String veh = null;
        try {
            veh = rs.getString("vehicle_type");
        } catch (SQLException ignored) {
        }
        if (veh == null) {
            try {
                veh = rs.getString("vehicle");
            } catch (SQLException ignored) {
            }
        }
        p.setVehicleType(veh);
        p.setVehicle(veh);

        try {
            p.setAvailability(rs.getString("availability"));
        } catch (SQLException ignored) {
        }
        try {
            p.setRating(rs.getBigDecimal("rating"));
        } catch (SQLException ignored) {
        }
        try {
            p.setAvailable(rs.getBoolean("available"));
        } catch (SQLException ignored) {
        }
        try {
            int uid = rs.getInt("user_id");
            if (!rs.wasNull())
                p.setUserId(uid);
        } catch (SQLException ignored) {
        }
        try {
            p.setDeliveryArea(rs.getString("delivery_area"));
        } catch (SQLException ignored) {
        }
        try {
            p.setStatus(rs.getString("status"));
        } catch (SQLException ignored) {
        }
        return p;
    };

    // Store Operations
    public List<LocalStore> getAllStores() {
        String sql = "SELECT s.*, u.full_name AS manager_name " +
                "FROM local_store s " +
                "LEFT JOIN users u ON s.manager_user_id = u.user_id OR s.manager_user_id = u.id " +
                "ORDER BY COALESCE(s.store_id, s.id) ASC";
        return jdbcTemplate.query(sql, storeRowMapper);
    }

    public LocalStore getStoreById(int id) {
        try {
            String sql = "SELECT s.*, u.full_name AS manager_name " +
                    "FROM local_store s " +
                    "LEFT JOIN users u ON s.manager_user_id = u.user_id OR s.manager_user_id = u.id " +
                    "WHERE s.store_id = ? OR s.id = ? LIMIT 1";
            return jdbcTemplate.queryForObject(sql, storeRowMapper, id, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public LocalStore getStoreByManagerUserId(int userId) {
        try {
            String sql = "SELECT s.*, u.full_name AS manager_name " +
                    "FROM local_store s " +
                    "LEFT JOIN users u ON s.manager_user_id = u.user_id OR s.manager_user_id = u.id " +
                    "WHERE s.manager_user_id = ? OR s.id = (SELECT nearest_boutique_id FROM users WHERE user_id = ? OR id = ?) LIMIT 1";
            return jdbcTemplate.queryForObject(sql, storeRowMapper, userId, userId, userId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public int insertStore(LocalStore s) {
        String sql = "INSERT INTO local_store (name, owner_name, email, phone, address, city, pincode, distance_km, status, prep_time_mins, express_available, manager_user_id) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                s.getName(),
                s.getOwnerName(),
                s.getEmail(),
                s.getPhone(),
                s.getAddress(),
                s.getCity(),
                s.getPincode(),
                s.getDistanceKm() != null ? s.getDistanceKm() : new BigDecimal("2.0"),
                s.getStatus(),
                s.getPrepTimeMins(),
                s.getExpressAvailable() != null ? s.getExpressAvailable() : true,
                s.getManagerUserId());
    }

    public int updateStore(LocalStore s) {
        String sql = "UPDATE local_store SET name = ?, owner_name = ?, email = ?, phone = ?, address = ?, city = ?, " +
                "pincode = ?, status = ?, prep_time_mins = ?, express_available = ?, manager_user_id = ? " +
                "WHERE store_id = ? OR id = ?";
        return jdbcTemplate.update(sql,
                s.getName(),
                s.getOwnerName(),
                s.getEmail(),
                s.getPhone(),
                s.getAddress(),
                s.getCity(),
                s.getPincode(),
                s.getStatus(),
                s.getPrepTimeMins(),
                s.getExpressAvailable(),
                s.getManagerUserId(),
                s.getStoreId(),
                s.getStoreId());
    }

    public int deleteStore(int id) {
        return jdbcTemplate.update("DELETE FROM local_store WHERE store_id = ? OR id = ?", id, id);
    }

    public int assignManagerToStore(int storeId, int managerUserId) {
        return jdbcTemplate.update("UPDATE local_store SET manager_user_id = ? WHERE store_id = ? OR id = ?",
                managerUserId, storeId, storeId);
    }

    // Store Products & Inventory
    public List<StoreProduct> getStoreProducts(int storeId) {
        String sql = "SELECT sp.*, p.name AS product_name, p.image AS product_image, p.price AS default_price " +
                "FROM store_product sp " +
                "JOIN product p ON sp.product_id = p.product_id OR sp.product_id = p.id " +
                "WHERE sp.store_id = ? " +
                "ORDER BY COALESCE(sp.store_product_id, sp.id) ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            StoreProduct sp = new StoreProduct();
            int spId = 0;
            try {
                spId = rs.getInt("store_product_id");
            } catch (SQLException ignored) {
            }
            if (spId == 0) {
                try {
                    spId = rs.getInt("id");
                } catch (SQLException ignored) {
                }
            }
            sp.setStoreProductId(spId);
            sp.setId(spId);
            sp.setStoreId(rs.getInt("store_id"));
            sp.setProductId(rs.getInt("product_id"));
            sp.setProductName(rs.getString("product_name"));
            sp.setProductImage(rs.getString("product_image"));
            sp.setSize(rs.getString("size"));

            int qty = 0;
            try {
                qty = rs.getInt("stock_qty");
            } catch (SQLException ignored) {
            }
            if (qty == 0) {
                try {
                    qty = rs.getInt("stock_quantity");
                } catch (SQLException ignored) {
                }
            }
            sp.setStockQty(qty);

            BigDecimal pr = rs.getBigDecimal("store_price");
            if (pr == null)
                pr = rs.getBigDecimal("default_price");
            sp.setStorePrice(pr);
            try {
                sp.setUpdatedAt(rs.getTimestamp("updated_at"));
            } catch (SQLException ignored) {
            }
            return sp;
        }, storeId);
    }

    public int updateStoreProductStock(int storeId, int productId, int stockQty, BigDecimal storePrice, String size) {
        String sql = "INSERT INTO store_product (store_id, product_id, size, stock_qty, stock_quantity, store_price) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE stock_qty = VALUES(stock_qty), stock_quantity = VALUES(stock_quantity), store_price = VALUES(store_price), updated_at = CURRENT_TIMESTAMP";
        return jdbcTemplate.update(sql, storeId, productId, size != null ? size : "All Sizes", stockQty, stockQty,
                storePrice);
    }

    // Delivery Partner Operations
    public List<DeliveryPartner> getAllPartners() {
        String sql = "SELECT * FROM delivery_partner ORDER BY COALESCE(partner_id, id) ASC";
        return jdbcTemplate.query(sql, partnerRowMapper);
    }

    public DeliveryPartner getPartnerById(int id) {
        try {
            String sql = "SELECT * FROM delivery_partner WHERE partner_id = ? OR id = ? LIMIT 1";
            return jdbcTemplate.queryForObject(sql, partnerRowMapper, id, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public DeliveryPartner getPartnerByUserId(int userId) {
        try {
            String sql = "SELECT * FROM delivery_partner WHERE user_id = ? LIMIT 1";
            return jdbcTemplate.queryForObject(sql, partnerRowMapper, userId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public int createDeliveryPartner(DeliveryPartner p) {
        String sql = "INSERT INTO delivery_partner (name, phone, email, vehicle_type, vehicle, availability, rating, available, user_id, delivery_area, status) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                p.getName(),
                p.getPhone(),
                p.getEmail(),
                p.getVehicleType() != null ? p.getVehicleType() : "EV Scooter",
                p.getVehicle() != null ? p.getVehicle() : "EV Scooter",
                p.getAvailability() != null ? p.getAvailability() : "Available",
                p.getRating() != null ? p.getRating() : new BigDecimal("4.9"),
                p.getAvailable() != null ? p.getAvailable() : true,
                p.getUserId(),
                p.getDeliveryArea() != null ? p.getDeliveryArea() : "Downtown Core",
                p.getStatus() != null ? p.getStatus() : "Active");
    }

    public int updateDeliveryPartner(DeliveryPartner p) {
        String sql = "UPDATE delivery_partner SET name = ?, phone = ?, email = ?, vehicle_type = ?, vehicle = ?, availability = ?, available = ?, delivery_area = ?, status = ? WHERE partner_id = ? OR id = ?";
        return jdbcTemplate.update(sql,
                p.getName(),
                p.getPhone(),
                p.getEmail(),
                p.getVehicleType() != null ? p.getVehicleType() : "EV Scooter",
                p.getVehicle() != null ? p.getVehicle() : "EV Scooter",
                p.getAvailability() != null ? p.getAvailability() : "Available",
                p.getAvailable() != null ? p.getAvailable() : true,
                p.getDeliveryArea() != null ? p.getDeliveryArea() : "Downtown Core",
                p.getStatus() != null ? p.getStatus() : "Active",
                p.getPartnerId(),
                p.getPartnerId());
    }

    public int updatePartnerStatus(int partnerId, String status) {
        String availability = "Inactive".equalsIgnoreCase(status) ? "Offline" : "Available";
        boolean available = !"Inactive".equalsIgnoreCase(status);
        return jdbcTemplate.update(
                "UPDATE delivery_partner SET status = ?, availability = ?, available = ? WHERE partner_id = ? OR id = ?",
                status, availability, available, partnerId, partnerId);
    }

    // Deliveries
    public List<Delivery> getDeliveriesByPartnerId(int partnerId) {
        String sql = "SELECT d.*, o.order_code, o.order_id AS ord_code_raw, o.customer_name, o.customer_phone, o.delivery_address, o.address AS addr_raw, "
                +
                "o.payment_method, o.payment_status, o.total_amount, o.delivery_type, " +
                "s.name AS store_name, dp.name AS partner_name, dp.phone AS partner_phone " +
                "FROM delivery d " +
                "JOIN orders o ON d.order_id = o.order_id OR d.order_id = o.id " +
                "LEFT JOIN local_store s ON o.store_id = s.store_id OR o.store_id = s.id " +
                "LEFT JOIN delivery_partner dp ON d.partner_id = dp.partner_id OR d.partner_id = dp.id " +
                "WHERE d.partner_id = ? " +
                "ORDER BY d.delivery_id DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Delivery d = new Delivery();
            d.setDeliveryId(rs.getInt("delivery_id"));
            try {
                d.setOrderId(rs.getInt("order_id"));
            } catch (Exception ignored) {
            }
            String code = rs.getString("order_code");
            if (code == null)
                code = rs.getString("ord_code_raw");
            d.setOrderCode(code);
            d.setPartnerId(rs.getInt("partner_id"));
            d.setStatus(rs.getString("status"));
            d.setEstimatedMinutes(rs.getInt("estimated_minutes"));
            d.setAssignedAt(rs.getTimestamp("assigned_at"));
            d.setDeliveredAt(rs.getTimestamp("delivered_at"));
            d.setCustomerName(rs.getString("customer_name"));
            d.setCustomerPhone(rs.getString("customer_phone"));
            String addr = rs.getString("delivery_address");
            if (addr == null)
                addr = rs.getString("addr_raw");
            d.setDeliveryAddress(addr);
            d.setStoreName(rs.getString("store_name"));
            d.setPartnerName(rs.getString("partner_name"));
            d.setPartnerPhone(rs.getString("partner_phone"));
            try {
                d.setPaymentMethod(rs.getString("payment_method"));
            } catch (SQLException ignored) {
            }
            try {
                d.setPaymentStatus(rs.getString("payment_status"));
            } catch (SQLException ignored) {
            }
            try {
                d.setTotalAmount(rs.getBigDecimal("total_amount"));
            } catch (SQLException ignored) {
            }
            try {
                d.setDeliveryType(rs.getString("delivery_type"));
            } catch (SQLException ignored) {
            }
            return d;
        }, partnerId);
    }

    public int assignDeliveryPartner(int orderId, int partnerId) {
        // Update order partner_id
        jdbcTemplate.update("UPDATE orders SET partner_id = ? WHERE order_id = ? OR id = ?", partnerId, orderId,
                orderId);

        // Check if delivery record exists
        String checkSql = "SELECT COUNT(*) FROM delivery WHERE order_id = ?";
        Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, orderId);

        if (count != null && count > 0) {
            return jdbcTemplate.update(
                    "UPDATE delivery SET partner_id = ?, status = 'Assigned', assigned_at = CURRENT_TIMESTAMP WHERE order_id = ?",
                    partnerId, orderId);
        } else {
            return jdbcTemplate.update(
                    "INSERT INTO delivery (order_id, partner_id, status, estimated_minutes, assigned_at) VALUES (?, ?, 'Assigned', 20, CURRENT_TIMESTAMP)",
                    orderId, partnerId);
        }
    }

    public int updateDeliveryStatus(int deliveryId, String status) {
        Timestamp deliveredAt = "Delivered".equalsIgnoreCase(status) ? new Timestamp(System.currentTimeMillis()) : null;
        int rows = jdbcTemplate.update("UPDATE delivery SET status = ?, delivered_at = ? WHERE delivery_id = ?", status,
                deliveredAt, deliveryId);

        if (rows > 0) {
            // Synchronize orders table status
            try {
                // Find order associated with this delivery
                List<Map<String, Object>> deliveryRecords = jdbcTemplate.queryForList(
                        "SELECT d.order_id, d.partner_id, o.order_id AS order_code FROM delivery d " +
                                "LEFT JOIN orders o ON (d.order_id = o.id OR CAST(d.order_id AS CHAR) = o.order_id) " +
                                "WHERE d.delivery_id = ?",
                        deliveryId);

                if (!deliveryRecords.isEmpty()) {
                    Map<String, Object> rec = deliveryRecords.get(0);
                    Object rawOrderId = rec.get("order_id");
                    String orderCode = rec.get("order_code") != null ? rec.get("order_code").toString()
                            : (rawOrderId != null ? rawOrderId.toString() : null);
                    Integer partnerId = rec.get("partner_id") != null
                            ? Integer.parseInt(rec.get("partner_id").toString())
                            : null;

                    int statusCode = 7;
                    String normalizedStatus = status;
                    if (status.equalsIgnoreCase("Delivered")) {
                        statusCode = 8;
                        normalizedStatus = "Delivered";
                    } else if (status.equalsIgnoreCase("Out for Delivery")) {
                        statusCode = 7;
                        normalizedStatus = "Out for Delivery";
                    } else if (status.toLowerCase().contains("pick") || status.toLowerCase().contains("ready")) {
                        statusCode = 6;
                        normalizedStatus = "Picked Up by Delivery Partner";
                    } else if (status.equalsIgnoreCase("Accepted") || status.equalsIgnoreCase("Assigned")) {
                        statusCode = 3;
                    }

                    if (orderCode != null) {
                        jdbcTemplate.update(
                                "UPDATE orders SET status = ?, status_code = ? WHERE LOWER(order_id) = LOWER(?) OR id = ?",
                                normalizedStatus, statusCode, orderCode, rawOrderId);

                        jdbcTemplate.update(
                                "INSERT INTO order_tracking (order_id, status, status_code, updated_by_role, updated_by_id, notes) "
                                        +
                                        "VALUES (?, ?, ?, 'DELIVERY_PARTNER', ?, ?)",
                                orderCode, normalizedStatus, statusCode, partnerId,
                                "Delivery updated to " + normalizedStatus);
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return rows;
    }
}
