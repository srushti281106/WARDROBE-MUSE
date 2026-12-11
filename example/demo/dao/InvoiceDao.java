package com.example.demo.dao;

import com.example.demo.model.Invoice;
import com.example.demo.model.LocalStore;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class InvoiceDao {

    private final JdbcTemplate jdbcTemplate;
    private final OrderDao orderDao;
    private final StoreDao storeDao;

    public InvoiceDao(JdbcTemplate jdbcTemplate, OrderDao orderDao, StoreDao storeDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.orderDao = orderDao;
        this.storeDao = storeDao;
    }

    private final RowMapper<Invoice> invoiceRowMapper = (ResultSet rs, int rowNum) -> {
        Invoice inv = new Invoice();
        inv.setId(rs.getInt("id"));
        inv.setInvoiceNumber(rs.getString("invoice_number"));
        inv.setOrderId(rs.getString("order_id"));
        inv.setUserId(rs.getInt("user_id"));
        inv.setCustomerName(rs.getString("customer_name"));
        inv.setCustomerEmail(rs.getString("customer_email"));
        inv.setCustomerPhone(rs.getString("customer_phone"));
        inv.setDeliveryAddress(rs.getString("delivery_address"));
        try { inv.setStoreId(rs.getInt("store_id")); } catch (SQLException ignored) {}
        inv.setStoreName(rs.getString("store_name"));
        inv.setSubtotal(rs.getBigDecimal("subtotal"));
        inv.setDiscount(rs.getBigDecimal("discount"));
        inv.setDeliveryCharges(rs.getBigDecimal("delivery_charges"));
        inv.setTaxAmount(rs.getBigDecimal("tax_amount"));
        inv.setTotalAmount(rs.getBigDecimal("total_amount"));
        inv.setPaymentMethod(rs.getString("payment_method"));
        inv.setPaymentStatus(rs.getString("payment_status"));
        inv.setOrderStatus(rs.getString("order_status"));
        inv.setInvoiceDate(rs.getTimestamp("invoice_date"));
        inv.setCreatedAt(rs.getTimestamp("created_at"));
        return inv;
    };

    @Transactional
    public Invoice createOrGetInvoiceForOrder(Order order) {
        if (order == null || order.getOrderId() == null) return null;

        // Check if invoice already exists for this order (prevent duplicate invoices)
        Invoice existing = getInvoiceByOrderId(order.getOrderId());
        if (existing != null) {
            // Update payment and order status if changed
            updateInvoiceStatus(order.getOrderId(), order.getPaymentStatus(), order.getStatus());
            return getInvoiceByOrderId(order.getOrderId());
        }

        // Generate clean unique invoice number, e.g. INV-2026-XXXX
        String suffix = order.getOrderId().replaceAll("(?i)^WM-", "");
        if (!suffix.startsWith("2026-")) {
            suffix = "2026-" + suffix;
        }
        String invoiceNumber = "INV-" + suffix;

        // Ensure store details
        String storeName = "Velvet Silk Boutique — Downtown";
        Integer storeId = order.getStoreId() != null ? order.getStoreId() : 1;
        try {
            LocalStore store = storeDao.getStoreById(storeId);
            if (store != null && store.getName() != null) {
                storeName = store.getName();
            }
        } catch (Exception ignored) {}

        // Calculate verified totals
        BigDecimal subtotal = order.getSubtotal();
        if (subtotal == null || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            subtotal = BigDecimal.ZERO;
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;
                    int qty = item.getQty() != null ? item.getQty() : 1;
                    subtotal = subtotal.add(price.multiply(new BigDecimal(qty)));
                }
            }
        }
        if (subtotal.compareTo(BigDecimal.ZERO) <= 0 && order.getTotalAmount() != null) {
            subtotal = order.getTotalAmount();
        }

        BigDecimal discount = order.getDiscount() != null ? order.getDiscount() : BigDecimal.ZERO;
        BigDecimal deliveryCharges = order.getDeliveryCharges() != null
                ? order.getDeliveryCharges()
                : (subtotal.compareTo(new BigDecimal("999")) >= 0 ? BigDecimal.ZERO : new BigDecimal("50.00"));
        BigDecimal taxAmount = BigDecimal.ZERO; // All taxes inclusive by default
        BigDecimal totalAmount = order.getTotalAmount() != null && order.getTotalAmount().compareTo(BigDecimal.ZERO) > 0
                ? order.getTotalAmount()
                : subtotal.subtract(discount).add(deliveryCharges).add(taxAmount);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) totalAmount = BigDecimal.ZERO;

        String payMethod = order.getPaymentMethod() != null ? order.getPaymentMethod() : "COD";
        String rawStatus = order.getPaymentStatus() != null ? order.getPaymentStatus().trim().toUpperCase() : "PENDING";
        String payStatus;
        if ("PAID_DEMO".equals(rawStatus)) {
            payStatus = "PAID_DEMO";
        } else if ("PAID".equals(rawStatus)) {
            payStatus = "PAID";
        } else if ("REFUNDED".equals(rawStatus)) {
            payStatus = "REFUNDED";
        } else {
            payStatus = "PENDING";
        }

        String orderStatus = order.getStatus() != null ? order.getStatus() : "Order Confirmed";

        String insertSql = "INSERT INTO invoice (invoice_number, order_id, user_id, customer_name, customer_email, customer_phone, " +
                "delivery_address, store_id, store_name, subtotal, discount, delivery_charges, tax_amount, total_amount, " +
                "payment_method, payment_status, order_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE payment_status = VALUES(payment_status), order_status = VALUES(order_status), " +
                "subtotal = VALUES(subtotal), discount = VALUES(discount), delivery_charges = VALUES(delivery_charges), total_amount = VALUES(total_amount)";

        jdbcTemplate.update(insertSql,
                invoiceNumber,
                order.getOrderId(),
                order.getUserId() != null ? order.getUserId() : 1,
                order.getCustomerName() != null ? order.getCustomerName() : "Sophia Williams",
                order.getCustomerEmail() != null ? order.getCustomerEmail() : "sophia@wardrobemuse.com",
                order.getCustomerPhone() != null ? order.getCustomerPhone() : "+91 98200 55667",
                order.getDeliveryAddress() != null ? order.getDeliveryAddress() : "12 Fashion Boulevard, Downtown Core, Mumbai",
                storeId,
                storeName,
                subtotal,
                discount,
                deliveryCharges,
                taxAmount,
                totalAmount,
                payMethod,
                payStatus,
                orderStatus
        );

        try {
            orderDao.updateInvoiceNumber(order.getOrderId(), invoiceNumber);
        } catch (Exception ignored) {}

        return getInvoiceByOrderId(order.getOrderId());
    }

    public Invoice getInvoiceByOrderId(String orderId) {
        try {
            String sql = "SELECT * FROM invoice WHERE LOWER(order_id) = LOWER(?) LIMIT 1";
            Invoice inv = jdbcTemplate.queryForObject(sql, invoiceRowMapper, orderId);
            if (inv != null) {
                populateItemsAndStore(inv);
            }
            return inv;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Invoice getInvoiceByInvoiceNumber(String invoiceNumber) {
        try {
            String sql = "SELECT * FROM invoice WHERE LOWER(invoice_number) = LOWER(?) LIMIT 1";
            Invoice inv = jdbcTemplate.queryForObject(sql, invoiceRowMapper, invoiceNumber);
            if (inv != null) {
                populateItemsAndStore(inv);
            }
            return inv;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<Invoice> getInvoicesByUserId(int userId) {
        String sql = "SELECT * FROM invoice WHERE user_id = ? ORDER BY id DESC";
        List<Invoice> list = jdbcTemplate.query(sql, invoiceRowMapper, userId);
        for (Invoice inv : list) {
            populateItemsAndStore(inv);
        }
        return list;
    }

    public List<Invoice> getAllInvoices() {
        String sql = "SELECT * FROM invoice ORDER BY id DESC";
        List<Invoice> list = jdbcTemplate.query(sql, invoiceRowMapper);
        for (Invoice inv : list) {
            populateItemsAndStore(inv);
        }
        return list;
    }

    public int updateInvoiceStatus(String orderId, String paymentStatus, String orderStatus) {
        String sql = "UPDATE invoice SET payment_status = ?, order_status = ? WHERE LOWER(order_id) = LOWER(?)";
        return jdbcTemplate.update(sql, paymentStatus, orderStatus, orderId);
    }

    private void populateItemsAndStore(Invoice inv) {
        Order order = orderDao.getOrderByOrderId(inv.getOrderId());
        if (order != null) {
            inv.setItems(order.getItems());
            inv.setStore(order.getStore());
        }
    }
}
