package com.example.demo.dao;

import com.example.demo.model.PaymentTransaction;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class PaymentDao {

    private final JdbcTemplate jdbcTemplate;

    public PaymentDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<PaymentTransaction> rowMapper = (ResultSet rs, int rowNum) -> {
        PaymentTransaction pt = new PaymentTransaction();
        pt.setId(rs.getInt("id"));
        pt.setPaymentId(rs.getString("payment_id"));
        pt.setOrderId(rs.getString("order_id"));
        pt.setUserId(rs.getObject("user_id") != null ? rs.getInt("user_id") : null);
        pt.setRazorpayOrderId(rs.getString("razorpay_order_id"));
        pt.setRazorpayPaymentId(rs.getString("razorpay_payment_id"));
        pt.setRazorpaySignature(rs.getString("razorpay_signature"));
        pt.setPaymentMethod(rs.getString("payment_method"));
        pt.setUpiId(rs.getString("upi_id"));
        try { pt.setUpiTransactionId(rs.getString("upi_transaction_id")); } catch (SQLException ignored) {}
        try { pt.setPaymentScreenshotPath(rs.getString("payment_screenshot_path")); } catch (SQLException ignored) {}
        try { pt.setSubmittedAt(rs.getTimestamp("submitted_at")); } catch (SQLException ignored) {}
        try { pt.setVerifiedAt(rs.getTimestamp("verified_at")); } catch (SQLException ignored) {}
        try { pt.setVerifiedBy(rs.getObject("verified_by") != null ? rs.getInt("verified_by") : null); } catch (SQLException ignored) {}
        try { pt.setRejectionReason(rs.getString("rejection_reason")); } catch (SQLException ignored) {}
        try { pt.setVerificationNote(rs.getString("verification_note")); } catch (SQLException ignored) {}
        pt.setAmount(rs.getBigDecimal("amount"));
        pt.setCurrency(rs.getString("currency"));
        pt.setStatus(rs.getString("status"));
        pt.setErrorCode(rs.getString("error_code"));
        pt.setErrorDescription(rs.getString("error_description"));
        pt.setCreatedAt(rs.getTimestamp("created_at"));
        pt.setUpdatedAt(rs.getTimestamp("updated_at"));
        return pt;
    };

    public PaymentTransaction createPayment(PaymentTransaction p) {
        String sql = "INSERT INTO payments (payment_id, order_id, user_id, razorpay_order_id, razorpay_payment_id, " +
                "razorpay_signature, payment_method, upi_id, upi_transaction_id, payment_screenshot_path, " +
                "submitted_at, verified_at, verified_by, rejection_reason, verification_note, " +
                "amount, currency, status, error_code, error_description) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE status = VALUES(status), razorpay_payment_id = VALUES(razorpay_payment_id), " +
                "razorpay_signature = VALUES(razorpay_signature), upi_transaction_id = COALESCE(VALUES(upi_transaction_id), upi_transaction_id), " +
                "payment_screenshot_path = COALESCE(VALUES(payment_screenshot_path), payment_screenshot_path), " +
                "submitted_at = COALESCE(VALUES(submitted_at), submitted_at), " +
                "verified_at = COALESCE(VALUES(verified_at), verified_at), " +
                "verified_by = COALESCE(VALUES(verified_by), verified_by), " +
                "rejection_reason = VALUES(rejection_reason), " +
                "verification_note = COALESCE(VALUES(verification_note), verification_note), " +
                "updated_at = CURRENT_TIMESTAMP";

        jdbcTemplate.update(sql,
                p.getPaymentId(),
                p.getOrderId(),
                p.getUserId(),
                p.getRazorpayOrderId(),
                p.getRazorpayPaymentId(),
                p.getRazorpaySignature(),
                p.getPaymentMethod() != null ? p.getPaymentMethod() : "UPI",
                p.getUpiId(),
                p.getUpiTransactionId(),
                p.getPaymentScreenshotPath(),
                p.getSubmittedAt(),
                p.getVerifiedAt(),
                p.getVerifiedBy(),
                p.getRejectionReason(),
                p.getVerificationNote(),
                p.getAmount(),
                p.getCurrency() != null ? p.getCurrency() : "INR",
                p.getStatus() != null ? p.getStatus() : "PENDING",
                p.getErrorCode(),
                p.getErrorDescription()
        );

        return getPaymentByPaymentId(p.getPaymentId());
    }

    public int updateOrderPaymentProof(String orderId, String upiTransactionId, String screenshotPath) {
        String sql = "UPDATE payments SET upi_transaction_id = ?, " +
                "payment_screenshot_path = COALESCE(?, payment_screenshot_path), " +
                "submitted_at = CURRENT_TIMESTAMP, status = 'PENDING_VERIFICATION', " +
                "rejection_reason = NULL, error_description = 'Customer submitted UTR for admin verification', " +
                "updated_at = CURRENT_TIMESTAMP WHERE LOWER(order_id) = LOWER(?)";
        return jdbcTemplate.update(sql, upiTransactionId, screenshotPath, orderId);
    }

    public int markOrderPaymentVerified(String orderId, int adminId, String note) {
        String sql = "UPDATE payments SET status = 'PAID', verified_at = CURRENT_TIMESTAMP, " +
                "verified_by = ?, rejection_reason = NULL, verification_note = ?, " +
                "error_description = ?, updated_at = CURRENT_TIMESTAMP WHERE LOWER(order_id) = LOWER(?)";
        String desc = note != null && !note.trim().isEmpty() ? note.trim() : "Verified by Admin #" + adminId;
        return jdbcTemplate.update(sql, adminId, desc, desc, orderId);
    }

    public int markOrderPaymentRejected(String orderId, int adminId, String reason) {
        String sql = "UPDATE payments SET status = 'REJECTED', verified_at = CURRENT_TIMESTAMP, " +
                "verified_by = ?, rejection_reason = ?, error_description = ?, " +
                "updated_at = CURRENT_TIMESTAMP WHERE LOWER(order_id) = LOWER(?)";
        return jdbcTemplate.update(sql, adminId, reason, reason, orderId);
    }

    public boolean existsActiveUpiTransactionId(String upiTransactionId, String excludeOrderId) {
        if (upiTransactionId == null || upiTransactionId.trim().isEmpty()) return false;
        String sql = "SELECT COUNT(*) FROM payments WHERE LOWER(upi_transaction_id) = LOWER(?) " +
                "AND LOWER(order_id) <> LOWER(COALESCE(?, '')) " +
                "AND UPPER(status) NOT IN ('REJECTED', 'FAILED', 'REFUNDED')";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, upiTransactionId.trim(), excludeOrderId);
        return count != null && count > 0;
    }

    public PaymentTransaction getPaymentByPaymentId(String paymentId) {
        try {
            String sql = "SELECT * FROM payments WHERE payment_id = ? OR razorpay_payment_id = ?";
            return jdbcTemplate.queryForObject(sql, rowMapper, paymentId, paymentId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public PaymentTransaction getLatestPaymentForOrder(String orderId) {
        try {
            String sql = "SELECT * FROM payments WHERE LOWER(order_id) = LOWER(?) ORDER BY id DESC LIMIT 1";
            return jdbcTemplate.queryForObject(sql, rowMapper, orderId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public List<PaymentTransaction> getPaymentsByOrderId(String orderId) {
        String sql = "SELECT * FROM payments WHERE LOWER(order_id) = LOWER(?) ORDER BY id DESC";
        return jdbcTemplate.query(sql, rowMapper, orderId);
    }

    public List<PaymentTransaction> getAllPayments() {
        String sql = "SELECT * FROM payments ORDER BY id DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public int updatePaymentStatus(String paymentId, String status, String rzpPaymentId, String rzpSignature) {
        String sql = "UPDATE payments SET status = ?, razorpay_payment_id = COALESCE(?, razorpay_payment_id), " +
                "razorpay_signature = COALESCE(?, razorpay_signature), updated_at = CURRENT_TIMESTAMP WHERE payment_id = ? OR razorpay_payment_id = ?";
        return jdbcTemplate.update(sql, status, rzpPaymentId, rzpSignature, paymentId, paymentId);
    }

    public int markPaymentFailed(String paymentId, String errorCode, String errorDesc) {
        String sql = "UPDATE payments SET status = 'Failed', error_code = ?, error_description = ?, updated_at = CURRENT_TIMESTAMP WHERE payment_id = ?";
        return jdbcTemplate.update(sql, errorCode, errorDesc, paymentId);
    }

    public int refundPayment(String paymentId, String reason) {
        String sql = "UPDATE payments SET status = 'Refunded', error_description = ?, updated_at = CURRENT_TIMESTAMP WHERE payment_id = ? OR razorpay_payment_id = ?";
        return jdbcTemplate.update(sql, reason, paymentId, paymentId);
    }

    public Map<String, Object> getPaymentKPIs() {
        Map<String, Object> map = new HashMap<>();

        Integer totalPayments = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM payments", Integer.class);
        Integer successfulPayments = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM payments WHERE UPPER(status) IN ('PAID', 'PAID_DEMO', 'SUCCESSFUL')", Integer.class);
        Integer demoPayments = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders WHERE UPPER(payment_status) = 'PAID_DEMO'", Integer.class);
        Integer pendingCod = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders WHERE UPPER(payment_status) = 'PENDING'", Integer.class);
        Integer refundedPayments = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM payments WHERE UPPER(status) = 'REFUNDED'", Integer.class);
        BigDecimal totalVerifiedSales = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(total_amount), 0.00) FROM orders WHERE UPPER(payment_status) IN ('PAID', 'PAID_DEMO')", BigDecimal.class);

        map.put("totalPayments", totalPayments != null ? totalPayments : 0);
        map.put("successfulPayments", successfulPayments != null ? successfulPayments : 0);
        map.put("demoPayments", demoPayments != null ? demoPayments : 0);
        map.put("pendingCod", pendingCod != null ? pendingCod : 0);
        map.put("pendingPayments", pendingCod != null ? pendingCod : 0);
        map.put("refundedPayments", refundedPayments != null ? refundedPayments : 0);
        map.put("totalVerifiedSales", totalVerifiedSales != null ? totalVerifiedSales : BigDecimal.ZERO);

        return map;
    }
}
