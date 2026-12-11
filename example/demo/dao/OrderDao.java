package com.example.demo.dao;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.DeliveryPartner;
import com.example.demo.model.LocalStore;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.OrderTracking;
import com.example.demo.model.PaymentTransaction;

@Repository
public class OrderDao {

    private static final Logger log = LoggerFactory.getLogger(OrderDao.class);

    private final JdbcTemplate jdbcTemplate;

    public OrderDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Order> orderRowMapper = (ResultSet rs, int rowNum) -> {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setOrderId(rs.getString("order_id"));
        o.setUserId(rs.getInt("user_id"));
        o.setCustomerName(rs.getString("customer_name"));
        o.setCustomerEmail(rs.getString("customer_email"));
        o.setCustomerPhone(rs.getString("customer_phone"));
        o.setDeliveryAddress(rs.getString("delivery_address"));
        o.setPaymentMethod(rs.getString("payment_method"));
        try {
            o.setPaymentStatus(rs.getString("payment_status"));
        } catch (SQLException e) {
            o.setPaymentStatus("PENDING");
        }
        try {
            o.setUpiTransactionId(rs.getString("upi_transaction_id"));
        } catch (SQLException ignored) {
        }
        try {
            o.setPaymentScreenshotPath(rs.getString("payment_screenshot_path"));
        } catch (SQLException ignored) {
        }
        try {
            o.setPaymentSubmittedAt(rs.getTimestamp("payment_submitted_at"));
        } catch (SQLException ignored) {
        }
        try {
            o.setPaymentVerifiedAt(rs.getTimestamp("payment_verified_at"));
        } catch (SQLException ignored) {
        }
        try {
            o.setPaymentVerifiedBy(
                    rs.getObject("payment_verified_by") != null ? rs.getInt("payment_verified_by") : null);
        } catch (SQLException ignored) {
        }
        try {
            o.setPaymentRejectionReason(rs.getString("payment_rejection_reason"));
        } catch (SQLException ignored) {
        }
        try {
            o.setInvoiceNumber(rs.getString("invoice_number"));
        } catch (SQLException ignored) {
        }
        try {
            o.setCashCollectedBy(rs.getObject("cash_collected_by") != null ? rs.getInt("cash_collected_by") : null);
        } catch (SQLException ignored) {
        }
        try {
            o.setCashCollectedAt(rs.getTimestamp("cash_collected_at"));
        } catch (SQLException ignored) {
        }
        o.setSubtotal(rs.getBigDecimal("subtotal"));
        o.setDiscount(rs.getBigDecimal("discount"));
        try {
            o.setDeliveryCharges(rs.getBigDecimal("delivery_charges"));
        } catch (SQLException ignored) {
        }
        try {
            o.setPromoCode(rs.getString("promo_code"));
        } catch (SQLException ignored) {
        }
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setDeliveryType(rs.getString("delivery_type"));
        o.setEstimatedMinutes(rs.getInt("estimated_minutes"));
        o.setStatus(rs.getString("status"));
        o.setStatusCode(rs.getInt("status_code"));
        o.setStoreId(rs.getInt("store_id"));
        o.setPartnerId(rs.getInt("partner_id"));
        o.setCreatedAt(rs.getTimestamp("created_at"));
        return o;
    };

    private final RowMapper<OrderItem> orderItemRowMapper = (ResultSet rs, int rowNum) -> {
        OrderItem item = new OrderItem();
        item.setId(rs.getInt("id"));
        item.setOrderId(rs.getString("order_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setName(rs.getString("product_name"));
        item.setImage(rs.getString("product_image"));
        item.setSize(rs.getString("size"));
        item.setColor(rs.getString("color"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setQty(rs.getInt("quantity"));
        item.setItemTotal(rs.getBigDecimal("item_total"));
        try {
            item.setStoreId(rs.getInt("store_id"));
        } catch (SQLException ignored) {
        }
        return item;
    };

    private final RowMapper<OrderTracking> orderTrackingRowMapper = (ResultSet rs, int rowNum) -> {
        OrderTracking ot = new OrderTracking();
        ot.setTrackingId(rs.getInt("tracking_id"));
        ot.setOrderId(rs.getString("order_id"));
        ot.setStatus(rs.getString("status"));
        ot.setStatusCode(rs.getInt("status_code"));
        ot.setUpdatedByRole(rs.getString("updated_by_role"));
        ot.setUpdatedById(rs.getObject("updated_by_id") != null ? rs.getInt("updated_by_id") : null);
        ot.setNotes(rs.getString("notes"));
        ot.setLocation(rs.getString("location"));
        ot.setCreatedAt(rs.getTimestamp("created_at"));
        return ot;
    };

    public static int resolveStatusCode(String status) {
        if (status == null || status.trim().isEmpty()) {
            return 1;
        }
        String s = status.trim()
                .toUpperCase(Locale.ROOT)
                .replace('-', '_')
                .replace(' ', '_');

        return switch (s) {
            case "DELIVERED" -> 8;
            case "OUT_FOR_DELIVERY" -> 7;
            case "PICKED_UP", "PICKUP", "READY_FOR_PICKUP" -> 6;
            case "PACKED" -> 5;
            case "PREPARING", "PREPARING_ORDER" -> 4;
            case "ORDER_CONFIRMED", "STORE_CONFIRMED" -> 3;
            case "PAYMENT_CONFIRMED", "PAYMENT_VERIFIED", "PAID", "PAID_DEMO", "COD_CASH_COLLECTED" -> 2;
            default -> 1;
        };
    }

    public void addTrackingRecord(String orderId, String status, int statusCode, String updatedByRole,
            Integer updatedById, String notes) {
        try {
            String sql = "INSERT INTO order_tracking (order_id, status, status_code, updated_by_role, updated_by_id, notes) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(sql, orderId, status, statusCode, updatedByRole, updatedById, notes);
        } catch (DataAccessException e) {
            log.debug("Tracking record insert skipped for order {}: {}", orderId, e.getMessage());
        }
    }

    public List<OrderTracking> getTrackingHistory(String orderId) {
        try {
            String sql = "SELECT * FROM order_tracking WHERE LOWER(order_id) = LOWER(?) ORDER BY tracking_id ASC";
            return jdbcTemplate.query(sql, orderTrackingRowMapper, orderId);
        } catch (DataAccessException e) {
            log.debug("Tracking history lookup failed for order {}: {}", orderId, e.getMessage());
            return List.of();
        }
    }

    @Transactional
    public Order createOrder(Order order) {
        Integer existingStatusCode = order.getStatusCode();
        int initialCode = existingStatusCode != null ? existingStatusCode : resolveStatusCode(order.getStatus());
        order.setStatusCode(initialCode);

        String insertOrderSql = "INSERT INTO orders ("
                + "order_id, user_id, customer_name, customer_email, customer_phone, "
                + "delivery_address, payment_method, payment_status, upi_transaction_id, "
                + "payment_screenshot_path, subtotal, discount, delivery_charges, promo_code, "
                + "total_amount, delivery_type, estimated_minutes, status, status_code, "
                + "store_id, partner_id"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Integer orderUserId = order.getUserId();
        Integer estimatedMinutes = order.getEstimatedMinutes();
        Integer orderStoreId = order.getStoreId();
        Integer orderPartnerId = order.getPartnerId();

        jdbcTemplate.update(
                insertOrderSql,
                order.getOrderId(),
                orderUserId != null ? orderUserId : 1,
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getCustomerPhone(),
                order.getDeliveryAddress(),
                order.getPaymentMethod() != null ? order.getPaymentMethod() : "COD",
                order.getPaymentStatus() != null ? order.getPaymentStatus() : "PENDING",
                order.getUpiTransactionId(),
                order.getPaymentScreenshotPath(),
                order.getSubtotal(),
                order.getDiscount() != null ? order.getDiscount() : BigDecimal.ZERO,
                order.getDeliveryCharges() != null ? order.getDeliveryCharges() : BigDecimal.ZERO,
                order.getPromoCode(),
                order.getTotalAmount(),
                order.getDeliveryType() != null ? order.getDeliveryType() : "Express (Target ≈20 Mins)",
                estimatedMinutes != null ? estimatedMinutes : 20,
                order.getStatus() != null ? order.getStatus() : "Order Confirmed",
                order.getStatusCode(),
                orderStoreId != null ? orderStoreId : 1,
                orderPartnerId != null ? orderPartnerId : 101);

        if (order.getItems() != null && !order.getItems().isEmpty()) {
            String insertItemSql = "INSERT INTO order_item ("
                    + "order_id, product_id, product_name, product_image, size, color, "
                    + "price, quantity, item_total, store_id"
                    + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            int defaultStoreId = orderStoreId != null ? orderStoreId : 1;

            for (OrderItem item : order.getItems()) {
                Integer rawItemStoreId = item.getStoreId();
                int itemStoreId = rawItemStoreId != null && rawItemStoreId > 0 ? rawItemStoreId : defaultStoreId;

                Integer rawQty = item.getQty();
                int quantity = rawQty != null && rawQty > 0 ? rawQty : 1;

                jdbcTemplate.update(
                        insertItemSql,
                        order.getOrderId(),
                        item.getProductId(),
                        item.getName(),
                        item.getImage(),
                        item.getSize(),
                        item.getColor(),
                        item.getPrice(),
                        quantity,
                        item.getItemTotal(),
                        itemStoreId);
            }
        }

        // Initialize tracking history
        addTrackingRecord(order.getOrderId(), "Order Placed", 1, "CUSTOMER", order.getUserId(),
                "Customer placed order via Wardrobe Muse");

        if ("PAID_DEMO".equalsIgnoreCase(order.getPaymentStatus())) {
            addTrackingRecord(order.getOrderId(), "Demo Payment Completed", 2, "SYSTEM", null,
                    "Demo Payment Successful (PAID_DEMO) – No real money transferred");
            addTrackingRecord(order.getOrderId(), "Order Confirmed", 3, "SYSTEM", null,
                    "Order confirmed and sent to boutique for fulfillment");
        } else if ("PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            addTrackingRecord(order.getOrderId(), "Payment Confirmed", 2, "SYSTEM", null,
                    "Payment confirmed via " + order.getPaymentMethod());
            addTrackingRecord(order.getOrderId(), "Order Confirmed", 3, "SYSTEM", null,
                    "Order confirmed and sent to boutique for fulfillment");
        }

        return getOrderByOrderId(order.getOrderId());
    }

    public List<Order> getOrdersByUserId(int userId) {
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY id DESC";
        List<Order> orders = jdbcTemplate.query(sql, orderRowMapper, userId);
        for (Order o : orders) {
            populateOrderDetails(o);
        }
        return orders;
    }

    public List<Order> getAllOrders() {
        String sql = "SELECT * FROM orders ORDER BY id DESC";
        List<Order> orders = jdbcTemplate.query(sql, orderRowMapper);
        for (Order o : orders) {
            populateOrderDetails(o);
        }
        return orders;
    }

    public List<Order> getOrdersByStoreId(int storeId) {
        String sql = "SELECT DISTINCT o.* FROM orders o "
                + "LEFT JOIN order_item oi ON o.order_id = oi.order_id OR (CAST(o.id AS CHAR) COLLATE utf8mb4_unicode_ci) = oi.order_id "
                + "WHERE o.store_id = ? OR oi.store_id = ? "
                + "ORDER BY o.id DESC";
        List<Order> orders = jdbcTemplate.query(sql, orderRowMapper, storeId, storeId);
        for (Order o : orders) {
            populateOrderDetails(o);
        }
        return orders;
    }

    public int updateOrderStatusByStore(String orderId, int storeId, String status, int statusCode, Integer managerId,
            String notes) {
        String sql = "UPDATE orders SET status = ?, status_code = ? WHERE (LOWER(order_id) = LOWER(?) OR (CAST(id AS CHAR) COLLATE utf8mb4_unicode_ci) = ?) "
                + "AND (store_id = ? OR EXISTS (SELECT 1 FROM order_item WHERE (order_id = ? OR order_id = (SELECT order_id FROM orders WHERE id = ?)) AND store_id = ?))";
        int rows = jdbcTemplate.update(sql, status, statusCode, orderId, orderId, storeId, orderId, orderId, storeId);
        if (rows > 0) {
            addTrackingRecord(orderId, status, statusCode, "BOUTIQUE_MANAGER", managerId,
                    notes != null ? notes : "Status updated by Boutique Manager");
        }
        return rows;
    }

    public int updateOrderStatusByStore(String orderId, int storeId, String status, int statusCode) {
        return updateOrderStatusByStore(orderId, storeId, status, statusCode, null, null);
    }

    public Order getOrderByOrderId(String orderId) {
        try {
            String sql = "SELECT * FROM orders WHERE LOWER(order_id) = LOWER(?)";
            Order order = jdbcTemplate.queryForObject(sql, orderRowMapper, orderId);
            if (order != null) {
                populateOrderDetails(order);
            }
            return order;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Order getOrderById(String orderId) {
        Order o = getOrderByOrderId(orderId);
        if (o == null) {
            try {
                String sql = "SELECT * FROM orders WHERE (CAST(id AS CHAR) COLLATE utf8mb4_unicode_ci) = ?";
                o = jdbcTemplate.queryForObject(sql, orderRowMapper, orderId);
                if (o != null) {
                    populateOrderDetails(o);
                }
            } catch (EmptyResultDataAccessException ignored) {
            }
        }
        return o;
    }

    public int updateOrderStatus(String orderId, String status, int statusCode, String updatedByRole,
            Integer updatedById, String notes) {
        String sql = "UPDATE orders SET status = ?, status_code = ? WHERE LOWER(order_id) = LOWER(?)";
        int rows = jdbcTemplate.update(sql, status, statusCode, orderId);
        if (rows > 0) {
            addTrackingRecord(orderId, status, statusCode, updatedByRole, updatedById,
                    notes != null ? notes : "Order status updated to " + status);
        }
        return rows;
    }

    public int updateOrderStatus(String orderId, String status, int statusCode) {
        return updateOrderStatus(orderId, status, statusCode, "ADMIN", null, "Updated to " + status);
    }

    public int updatePaymentStatus(String orderId, String paymentStatus) {
        String sql = "UPDATE orders SET payment_status = ? WHERE LOWER(order_id) = LOWER(?)";
        int rows = jdbcTemplate.update(sql, paymentStatus, orderId);
        if (rows > 0 && "PAID".equalsIgnoreCase(paymentStatus)) {
            addTrackingRecord(orderId, "Payment Confirmed", 2, "SYSTEM", null, "Payment successfully confirmed");
        }
        return rows;
    }

    public boolean existsActiveUpiTransactionId(String upiTransactionId, String excludeOrderId) {
        if (upiTransactionId == null || upiTransactionId.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM orders WHERE LOWER(upi_transaction_id) = LOWER(?) "
                + "AND LOWER(order_id) <> LOWER(COALESCE(?, '')) "
                + "AND UPPER(payment_status) NOT IN ('REJECTED', 'FAILED', 'REFUNDED')";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, upiTransactionId.trim(), excludeOrderId);
        return count != null && count > 0;
    }

    public int saveUpiProof(String orderId, String upiTransactionId, String screenshotPath) {
        String sql = "UPDATE orders SET upi_transaction_id = ?, "
                + "payment_screenshot_path = COALESCE(?, payment_screenshot_path), "
                + "payment_submitted_at = CURRENT_TIMESTAMP, "
                + "payment_status = 'PENDING_VERIFICATION', "
                + "payment_rejection_reason = NULL "
                + "WHERE LOWER(order_id) = LOWER(?)";
        int rows = jdbcTemplate.update(sql, upiTransactionId, screenshotPath, orderId);
        if (rows > 0) {
            addTrackingRecord(orderId, "Payment Submitted", 1, "CUSTOMER", null,
                    "Customer submitted UPI UTR " + upiTransactionId + " — awaiting admin verification");
        }
        return rows;
    }

    public int markUpiPaymentVerified(String orderId, int adminId, String invoiceNumber, String note) {
        String sql = "UPDATE orders SET payment_status = 'PAID', "
                + "payment_verified_at = CURRENT_TIMESTAMP, "
                + "payment_verified_by = ?, "
                + "payment_rejection_reason = NULL, "
                + "invoice_number = COALESCE(?, invoice_number), "
                + "status = CASE WHEN status_code < 3 THEN 'Order Confirmed' ELSE status END, "
                + "status_code = CASE WHEN status_code < 3 THEN 3 ELSE status_code END "
                + "WHERE LOWER(order_id) = LOWER(?)";
        int rows = jdbcTemplate.update(sql, adminId, invoiceNumber, orderId);
        if (rows > 0) {
            addTrackingRecord(orderId, "Payment Verified", 2, "ADMIN", adminId,
                    note != null && !note.trim().isEmpty() ? note.trim() : "Admin verified UPI payment");
        }
        return rows;
    }

    public int markUpiPaymentRejected(String orderId, int adminId, String reason) {
        String sql = "UPDATE orders SET payment_status = 'REJECTED', "
                + "payment_verified_at = CURRENT_TIMESTAMP, "
                + "payment_verified_by = ?, "
                + "payment_rejection_reason = ? "
                + "WHERE LOWER(order_id) = LOWER(?)";
        int rows = jdbcTemplate.update(sql, adminId, reason, orderId);
        if (rows > 0) {
            addTrackingRecord(orderId, "Payment Rejected", 1, "ADMIN", adminId,
                    "Admin rejected payment verification: " + reason);
        }
        return rows;
    }

    public int markCodCashCollected(String orderId, int collectorUserId, String collectorRole, String invoiceNumber,
            String note) {
        String sql = "UPDATE orders SET payment_status = 'PAID', "
                + "cash_collected_by = ?, "
                + "cash_collected_at = CURRENT_TIMESTAMP, "
                + "payment_verified_by = ?, "
                + "payment_verified_at = CURRENT_TIMESTAMP, "
                + "invoice_number = COALESCE(?, invoice_number) "
                + "WHERE LOWER(order_id) = LOWER(?)";
        int rows = jdbcTemplate.update(sql, collectorUserId, collectorUserId, invoiceNumber, orderId);
        if (rows > 0) {
            addTrackingRecord(orderId, "COD Cash Collected", 2, collectorRole, collectorUserId,
                    note != null && !note.trim().isEmpty() ? note.trim()
                            : "Cash on Delivery payment collected and verified");
        }
        return rows;
    }

    public int updateInvoiceNumber(String orderId, String invoiceNumber) {
        String sql = "UPDATE orders SET invoice_number = ? WHERE LOWER(order_id) = LOWER(?)";
        return jdbcTemplate.update(sql, invoiceNumber, orderId);
    }

    public int assignDeliveryPartner(String orderId, int partnerId) {
        String sql = "UPDATE orders SET partner_id = ? WHERE LOWER(order_id) = LOWER(?)";
        int rows = jdbcTemplate.update(sql, partnerId, orderId);
        if (rows > 0) {
            try {
                Integer count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM delivery WHERE LOWER(order_id) = LOWER(?)", Integer.class, orderId);
                if (count != null && count > 0) {
                    jdbcTemplate.update(
                            "UPDATE delivery SET partner_id = ?, status = 'Assigned' WHERE LOWER(order_id) = LOWER(?)",
                            partnerId, orderId);
                } else {
                    jdbcTemplate.update(
                            "INSERT INTO delivery (order_id, partner_id, status, estimated_minutes) VALUES (?, ?, 'Assigned', 20)",
                            orderId, partnerId);
                }
            } catch (DataAccessException e) {
                log.debug("Delivery table sync skipped for order {}: {}", orderId, e.getMessage());
            }
            addTrackingRecord(orderId, "Delivery Partner Assigned", 3, "ADMIN", null,
                    "Delivery partner assigned for order dispatch");
        }
        return rows;
    }

    private void populateOrderDetails(Order order) {
        String itemsSql = "SELECT * FROM order_item WHERE order_id = ?";
        List<OrderItem> items = jdbcTemplate.query(itemsSql, orderItemRowMapper, order.getOrderId());
        order.setItems(items);

        order.setTrackingHistory(getTrackingHistory(order.getOrderId()));

        try {
            String paySql = "SELECT * FROM payments WHERE LOWER(order_id) = LOWER(?) ORDER BY id DESC LIMIT 1";
            PaymentTransaction pt = jdbcTemplate.queryForObject(paySql, (rs, rowNum) -> {
                PaymentTransaction p = new PaymentTransaction();
                p.setId(rs.getInt("id"));
                p.setPaymentId(rs.getString("payment_id"));
                p.setOrderId(rs.getString("order_id"));
                p.setPaymentMethod(rs.getString("payment_method"));
                p.setUpiId(rs.getString("upi_id"));
                try {
                    p.setUpiTransactionId(rs.getString("upi_transaction_id"));
                } catch (SQLException ignored) {
                }
                try {
                    p.setPaymentScreenshotPath(rs.getString("payment_screenshot_path"));
                } catch (SQLException ignored) {
                }
                try {
                    p.setSubmittedAt(rs.getTimestamp("submitted_at"));
                } catch (SQLException ignored) {
                }
                try {
                    p.setVerifiedAt(rs.getTimestamp("verified_at"));
                } catch (SQLException ignored) {
                }
                try {
                    p.setVerifiedBy(rs.getObject("verified_by") != null ? rs.getInt("verified_by") : null);
                } catch (SQLException ignored) {
                }
                try {
                    p.setRejectionReason(rs.getString("rejection_reason"));
                } catch (SQLException ignored) {
                }
                try {
                    p.setVerificationNote(rs.getString("verification_note"));
                } catch (SQLException ignored) {
                }
                p.setAmount(rs.getBigDecimal("amount"));
                p.setStatus(rs.getString("status"));
                p.setCreatedAt(rs.getTimestamp("created_at"));
                return p;
            }, order.getOrderId());
            order.setPayment(pt);
        } catch (DataAccessException e) {
            log.debug("No payment record loaded for order {}: {}", order.getOrderId(), e.getMessage());
        }

        if (order.getStoreId() != null) {
            try {
                String storeSql = "SELECT * FROM local_store WHERE id = ?";
                LocalStore store = jdbcTemplate.queryForObject(storeSql, (rs, rowNum) -> {
                    LocalStore s = new LocalStore();
                    s.setId(rs.getInt("id"));
                    s.setName(rs.getString("name"));
                    s.setAddress(rs.getString("address"));
                    s.setCity(rs.getString("city"));
                    s.setPincode(rs.getString("pincode"));
                    s.setPhone(rs.getString("phone"));
                    s.setDistanceKm(rs.getBigDecimal("distance_km"));
                    s.setStatus(rs.getString("status"));
                    s.setPrepTimeMins(rs.getInt("prep_time_mins"));
                    s.setExpressAvailable(rs.getBoolean("express_available"));
                    return s;
                }, order.getStoreId());
                order.setStore(store);
            } catch (EmptyResultDataAccessException ignored) {
            }
        }

        if (order.getPartnerId() != null) {
            try {
                String partnerSql = "SELECT * FROM delivery_partner WHERE id = ?";
                DeliveryPartner partner = jdbcTemplate.queryForObject(partnerSql, (rs, rowNum) -> {
                    DeliveryPartner p = new DeliveryPartner();
                    p.setId(rs.getInt("id"));
                    p.setName(rs.getString("name"));
                    p.setPhone(rs.getString("phone"));
                    p.setVehicle(rs.getString("vehicle"));
                    p.setRating(rs.getBigDecimal("rating"));
                    p.setAvailable(rs.getBoolean("available"));
                    return p;
                }, order.getPartnerId());
                order.setPartner(partner);
            } catch (EmptyResultDataAccessException ignored) {
            }
        }
    }
}
