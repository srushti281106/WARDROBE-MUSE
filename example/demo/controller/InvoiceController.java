package com.example.demo.controller;

import com.example.demo.dao.InvoiceDao;
import com.example.demo.dao.OrderDao;
import com.example.demo.dao.UserDao;
import com.example.demo.model.Invoice;
import com.example.demo.model.Order;
import com.example.demo.model.User;
import com.example.demo.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = "*")
public class InvoiceController {

    private final InvoiceDao invoiceDao;
    private final OrderDao orderDao;
    private final UserDao userDao;
    private final PaymentService paymentService;

    public InvoiceController(InvoiceDao invoiceDao, OrderDao orderDao, UserDao userDao, PaymentService paymentService) {
        this.invoiceDao = invoiceDao;
        this.orderDao = orderDao;
        this.userDao = userDao;
        this.paymentService = paymentService;
    }

    /**
     * Get Invoice by Order ID.
     * Enforces payment verification rule (no paid invoice before UPI verification) and customer isolation.
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getInvoiceByOrderId(
            @PathVariable("orderId") String orderId,
            @RequestParam(value = "userId", required = false) Integer userId,
            @RequestHeader(value = "X-User-Id", required = false) Integer headerUserId,
            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {

        Order order = orderDao.getOrderByOrderId(orderId);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Order not found with ID #" + orderId));
        }

        // Data isolation check: Ensure customer cannot access another customer's invoice
        Integer requestUserId = userId != null ? userId : headerUserId;
        if (requestUserId != null && order.getUserId() != null && !order.getUserId().equals(requestUserId)) {
            if (!isAdmin(adminId != null ? adminId : requestUserId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "Access denied: You are not authorized to view another customer's invoice."));
            }
        }

        if (!paymentService.canAccessInvoice(order)) {
            Map<String, Object> blocked = new HashMap<>();
            blocked.put("success", false);
            blocked.put("paymentStatus", order.getPaymentStatus());
            blocked.put("paymentMethod", order.getPaymentMethod());
            blocked.put("message", "Invoice is not available for this payment status (" + order.getPaymentStatus() + ").");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(blocked);
        }

        Invoice invoice = invoiceDao.createOrGetInvoiceForOrder(order);
        if (invoice == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Invoice not found for Order ID #" + orderId));
        }

        return ResponseEntity.ok(invoice);
    }

    /**
     * Get Invoice by Invoice Number (e.g. INV-2026-1084)
     */
    @GetMapping("/{invoiceNumber}")
    public ResponseEntity<?> getInvoiceByNumber(
            @PathVariable("invoiceNumber") String invoiceNumber,
            @RequestParam(value = "userId", required = false) Integer userId,
            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {

        Invoice invoice = invoiceDao.getInvoiceByInvoiceNumber(invoiceNumber);
        if (invoice == null) {
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("message", "Invoice not found with number #" + invoiceNumber);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
        }

        if (userId != null && invoice.getUserId() > 0 && invoice.getUserId() != userId) {
            if (!isAdmin(adminId != null ? adminId : userId)) {
                Map<String, Object> err = new HashMap<>();
                err.put("success", false);
                err.put("message", "Access denied: You are not authorized to view another customer's invoice.");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
            }
        }

        return ResponseEntity.ok(invoice);
    }

    /**
     * Get all invoices for a specific customer
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getInvoicesByUserId(
            @PathVariable("userId") int userId,
            @RequestParam(value = "authUserId", required = false) Integer authUserId,
            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {

        if (authUserId != null && authUserId != userId && !isAdmin(adminId != null ? adminId : authUserId)) {
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("message", "Access denied: You cannot view invoices for another customer.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
        }

        // Auto-generate invoices ONLY for verified PAID or eligible COD orders
        List<Order> userOrders = orderDao.getOrdersByUserId(userId);
        for (Order o : userOrders) {
            if (paymentService.canAccessInvoice(o)) {
                invoiceDao.createOrGetInvoiceForOrder(o);
            }
        }

        List<Invoice> invoices = invoiceDao.getInvoicesByUserId(userId);
        return ResponseEntity.ok(invoices);
    }

    /**
     * Admin view all invoices
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllInvoices(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                            @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer idToCheck = adminId != null ? adminId : paramAdminId;
        if (!isAdmin(idToCheck)) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Access denied: Administrator authorization required.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
        }
        return ResponseEntity.ok(invoiceDao.getAllInvoices());
    }

    /**
     * Generate invoice explicitly for an order (blocked for unverified/rejected UPI orders)
     */
    @PostMapping("/generate/{orderId}")
    public ResponseEntity<?> generateInvoiceForOrder(@PathVariable("orderId") String orderId) {
        Order order = orderDao.getOrderByOrderId(orderId);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "message", "Order not found."));
        }
        if (!paymentService.canAccessInvoice(order)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "paymentStatus", order.getPaymentStatus(),
                    "message", "Invoice can only be generated after payment is verified."
            ));
        }
        Invoice invoice = invoiceDao.createOrGetInvoiceForOrder(order);
        return ResponseEntity.ok(invoice);
    }

    private boolean isAdmin(Integer userId) {
        if (userId == null) return false;
        User user = userDao.getUserById(userId);
        return user != null && "admin".equalsIgnoreCase(user.getRole());
    }
}
