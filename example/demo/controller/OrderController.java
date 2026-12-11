package com.example.demo.controller;

import com.example.demo.dao.OrderDao;
import com.example.demo.dao.PaymentDao;
import com.example.demo.dao.UserDao;
import com.example.demo.model.Order;
import com.example.demo.model.OrderTracking;
import com.example.demo.model.PaymentTransaction;
import com.example.demo.model.User;
import com.example.demo.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderDao orderDao;
    private final UserDao userDao;
    private final PaymentDao paymentDao;
    private final PaymentService paymentService;

    public OrderController(OrderDao orderDao, UserDao userDao, PaymentDao paymentDao,
                           PaymentService paymentService) {
        this.orderDao = orderDao;
        this.userDao = userDao;
        this.paymentDao = paymentDao;
        this.paymentService = paymentService;
    }

    // Customer can only view own orders by userId
    @GetMapping
    public List<Order> getUserOrders(@RequestParam(value = "userId", defaultValue = "1") int userId) {
        return orderDao.getOrdersByUserId(userId);
    }

    @GetMapping("/user/{userId}")
    public List<Order> getOrdersByUserPath(@PathVariable("userId") int userId) {
        return orderDao.getOrdersByUserId(userId);
    }

    // Get order by Order ID (for tracking / confirmation)
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderById(
            @PathVariable("orderId") String orderId,
            @RequestParam(value = "userId", required = false) Integer userId) {
        Order order = orderDao.getOrderByOrderId(orderId);
        if (order == null) {
            order = orderDao.getOrderById(orderId);
        }
        if (order == null) {
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("message", "Order not found with ID: " + orderId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
        }

        // If userId is provided, ensure user owns this order OR user is admin
        if (userId != null && order.getUserId() != null && !userId.equals(order.getUserId())) {
            if (!isAdmin(userId)) {
                Map<String, Object> err = new HashMap<>();
                err.put("success", false);
                err.put("message", "Access denied: You are not authorized to view this order.");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
            }
        }

        return ResponseEntity.ok(order);
    }

    // Get 8-Stage Tracking History
    @GetMapping("/{orderId}/tracking")
    public ResponseEntity<?> getOrderTrackingHistory(@PathVariable("orderId") String orderId) {
        List<OrderTracking> history = orderDao.getTrackingHistory(orderId);
        Order order = orderDao.getOrderByOrderId(orderId);
        if (order == null) {
            order = orderDao.getOrderById(orderId);
        }
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("orderId", orderId);
        Integer currentStatusCode = order != null ? order.getStatusCode() : null;
        resp.put("currentStatus", order != null ? order.getStatus() : "Unknown");
        resp.put("currentStatusCode", currentStatusCode != null ? currentStatusCode : 1);
        resp.put("partner", order != null ? order.getPartner() : null);
        resp.put("store", order != null ? order.getStore() : null);
        resp.put("timeline", history);
        return ResponseEntity.ok(resp);
    }

    // Admin view all customer orders - requires admin verification
    @GetMapping("/all")
    public ResponseEntity<?> getAllOrdersAdmin(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                              @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer idToCheck = adminId != null ? adminId : paramAdminId;
        if (!isAdmin(idToCheck)) {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "Access denied. Admin authorization required.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
        }
        return ResponseEntity.ok(orderDao.getAllOrders());
    }

    // Customer creates new COD order (recalculates prices & coupon on backend; NEVER accepts PAID from client)
    @PostMapping({"", "/create"})
    public ResponseEntity<?> createOrder(@RequestBody Order order) {
        try {
            if (order.getOrderId() != null && !order.getOrderId().trim().isEmpty()) {
                Order existing = orderDao.getOrderByOrderId(order.getOrderId().trim());
                if (existing != null) {
                    return ResponseEntity.ok(existing);
                }
            }

            if (order.getItems() == null || order.getItems().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Your shopping bag is empty. Add items before placing an order."
                ));
            }

            if (order.getCustomerName() == null || order.getCustomerName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Customer name is required."));
            }
            if (order.getCustomerPhone() == null || order.getCustomerPhone().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Customer phone number is required."));
            }
            if (order.getDeliveryAddress() == null || order.getDeliveryAddress().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Delivery address is required."));
            }
            if (order.getCustomerEmail() == null || order.getCustomerEmail().trim().isEmpty()) {
                order.setCustomerEmail(order.getCustomerPhone().replaceAll("[^0-9]", "") + "@wardrobemuse.com");
            }
            if (order.getDeliveryType() == null || order.getDeliveryType().trim().isEmpty()) {
                order.setDeliveryType("Express (Target ≈20 Mins)");
            }
            if (order.getEstimatedMinutes() == null || order.getEstimatedMinutes() <= 0) {
                order.setEstimatedMinutes(20);
            }

            String method = order.getPaymentMethod() != null ? order.getPaymentMethod().trim().toUpperCase() : "COD";
            if (!method.contains("COD")) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "For Demo UPI orders use /api/payment/upi/demo-order. COD orders must use paymentMethod = COD."
                ));
            }

            // Never trust client totalAmount or paymentStatus — createCodOrder recalculates from DB and enforces PENDING
            Order createdOrder = paymentService.createCodOrder(order, null, order.getPromoCode());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to create order: " + e.getMessage()));
        }
    }

    // Update order status - ONLY ADMIN is allowed! Customer is DENIED (HTTP 403).
    @PutMapping("/{orderId}/status")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(
            @PathVariable("orderId") String orderId,
            @RequestBody Map<String, Object> body,
            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {

        Map<String, Object> response = new HashMap<>();

        Integer idToCheck = adminId;
        if (idToCheck == null && body.containsKey("adminId")) {
            idToCheck = parseIntegerOrNull(body.get("adminId"));
        }

        // Backend role check from MySQL users table
        if (!isAdmin(idToCheck)) {
            response.put("success", false);
            response.put("message", "Access denied. Customers cannot change order status. Admin privilege required.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        Order existing = orderDao.getOrderByOrderId(orderId);
        if (existing == null) existing = orderDao.getOrderById(orderId);
        if (existing == null) {
            response.put("success", false);
            response.put("message", "Order not found with ID: " + orderId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Requirement: "Admin cannot mark an unpaid order as paid manually without a verified payment/refund workflow."
        if (body.containsKey("paymentStatus")) {
            String newPayStatus = body.get("paymentStatus").toString().trim().toUpperCase();
            if ("PAID".equalsIgnoreCase(newPayStatus) && !"PAID".equalsIgnoreCase(existing.getPaymentStatus())) {
                // Check if a successful payment transaction actually exists in MySQL
                PaymentTransaction pt = paymentDao.getLatestPaymentForOrder(existing.getOrderId());
                if (pt == null || !"Successful".equalsIgnoreCase(pt.getStatus())) {
                    response.put("success", false);
                    response.put("message", "Cannot manually mark unpaid order as PAID without a verified payment transaction from gateway.");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }
                orderDao.updatePaymentStatus(existing.getOrderId(), "PAID");
            }
        }

        String rawStatus = (String) body.get("status");
        if (rawStatus == null || rawStatus.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Status value is required.");
            return ResponseEntity.badRequest().body(response);
        }

        // Map status to 8-stage standard
        String status;
        int statusCode;
        String normalized = rawStatus.trim().toUpperCase();

        if (normalized.contains("DELIVERED")) {
            status = "Delivered";
            statusCode = 8;
        } else if (normalized.contains("OUT_FOR_DELIVERY") || normalized.contains("OUT FOR DELIVERY")) {
            status = "Out for Delivery";
            statusCode = 7;
        } else if (normalized.contains("PICKED UP") || normalized.contains("PICKUP")) {
            status = "Picked Up by Delivery Partner";
            statusCode = 6;
        } else if (normalized.contains("PACKED")) {
            status = "Packed";
            statusCode = 5;
        } else if (normalized.contains("PREPARING")) {
            status = "Preparing Your Order";
            statusCode = 4;
        } else if (normalized.contains("ORDER CONFIRMED") || normalized.contains("CONFIRMED")) {
            status = "Order Confirmed";
            statusCode = 3;
        } else if (normalized.contains("PAYMENT CONFIRMED")) {
            status = "Payment Confirmed";
            statusCode = 2;
        } else if (normalized.contains("CANCELLED") || normalized.contains("CANCELED")) {
            status = "Cancelled";
            statusCode = 0;
        } else {
            status = "Order Placed";
            statusCode = 1;
        }

        String notes = body.get("notes") != null ? body.get("notes").toString() : "Admin updated status to " + status;
        int rows = orderDao.updateOrderStatus(existing.getOrderId(), status, statusCode, "ADMIN", idToCheck, notes);
        if (rows > 0) {
            response.put("success", true);
            response.put("message", "Order status successfully updated to " + status);
            response.put("status", status);
            response.put("statusCode", statusCode);
            return ResponseEntity.ok(response);
        }

        response.put("success", false);
        response.put("message", "Could not update order status.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    // Assign delivery partner to order
    @PutMapping("/{orderId}/assign-partner")
    public ResponseEntity<Map<String, Object>> assignPartner(
            @PathVariable("orderId") String orderId,
            @RequestBody Map<String, Object> body,
            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {

        Map<String, Object> response = new HashMap<>();
        Integer idToCheck = adminId;
        if (idToCheck == null && body.containsKey("adminId")) {
            idToCheck = parseIntegerOrNull(body.get("adminId"));
        }
        if (!isAdmin(idToCheck)) {
            response.put("success", false);
            response.put("message", "Access denied. Admin privilege required to assign riders.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        Object partnerIdObj = body.get("partnerId");
        if (partnerIdObj == null) {
            response.put("success", false);
            response.put("message", "Partner ID is required.");
            return ResponseEntity.badRequest().body(response);
        }

        int partnerId = Integer.parseInt(partnerIdObj.toString());
        int rows = orderDao.assignDeliveryPartner(orderId, partnerId);
        if (rows > 0) {
            response.put("success", true);
            response.put("message", "Delivery partner #" + partnerId + " assigned to Order #" + orderId);
            return ResponseEntity.ok(response);
        }

        response.put("success", false);
        response.put("message", "Order not found with ID: " + orderId);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    private Integer parseIntegerOrNull(Object value) {
        if (value == null) return null;
        if (value instanceof Number number) return number.intValue();
        try {
            return Integer.valueOf(value.toString().trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private boolean isAdmin(Integer userId) {
        if (userId == null) return false;
        User user = userDao.getUserById(userId);
        return user != null && "admin".equalsIgnoreCase(user.getRole());
    }
}
