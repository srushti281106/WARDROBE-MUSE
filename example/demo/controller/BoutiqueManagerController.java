package com.example.demo.controller;

import com.example.demo.dao.OrderDao;
import com.example.demo.dao.StoreDao;
import com.example.demo.dao.UserDao;
import com.example.demo.model.LocalStore;
import com.example.demo.model.Order;
import com.example.demo.model.StoreProduct;
import com.example.demo.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager")
@CrossOrigin(origins = "*")
public class BoutiqueManagerController {

    private final UserDao userDao;
    private final StoreDao storeDao;
    private final OrderDao orderDao;
    private final JdbcTemplate jdbcTemplate;

    public BoutiqueManagerController(UserDao userDao, StoreDao storeDao, OrderDao orderDao, JdbcTemplate jdbcTemplate) {
        this.userDao = userDao;
        this.storeDao = storeDao;
        this.orderDao = orderDao;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Verifies that the user has the 'store_manager' role and returns their assigned store.
     */
    private LocalStore verifyManagerAndGetStore(Integer managerUserId) {
        if (managerUserId == null) return null;
        User user = userDao.getUserById(managerUserId);
        if (user == null || (!"store_manager".equalsIgnoreCase(user.getRole()) && !"manager".equalsIgnoreCase(user.getRole()))) {
            return null;
        }
        if (user.getStatus() != null && "Inactive".equalsIgnoreCase(user.getStatus())) {
            return null;
        }
        LocalStore store = storeDao.getStoreByManagerUserId(managerUserId);
        if (store == null && user.getNearestBoutiqueId() != null) {
            store = storeDao.getStoreById(user.getNearestBoutiqueId());
        }
        return store;
    }

    // 1. GET ASSIGNED BOUTIQUE PROFILE
    @GetMapping("/store")
    public ResponseEntity<?> getAssignedStore(@RequestHeader(value = "X-Manager-Id", required = false) Integer headerId,
                                             @RequestParam(value = "userId", required = false) Integer userId,
                                             @RequestParam(value = "managerId", required = false) Integer paramId) {
        Integer managerId = userId != null ? userId : (paramId != null ? paramId : headerId);
        LocalStore store = verifyManagerAndGetStore(managerId);
        if (store == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. Valid Boutique Manager authorization required."));
        }
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("store", store);
        return ResponseEntity.ok(resp);
    }

    // 2. GET BOUTIQUE PRODUCTS & STOCK
    @GetMapping("/products")
    public ResponseEntity<?> getBoutiqueProducts(@RequestHeader(value = "X-Manager-Id", required = false) Integer headerId,
                                                @RequestParam(value = "userId", required = false) Integer userId,
                                                @RequestParam(value = "managerId", required = false) Integer paramId) {
        Integer managerId = userId != null ? userId : (paramId != null ? paramId : headerId);
        LocalStore store = verifyManagerAndGetStore(managerId);
        if (store == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. Valid Boutique Manager authorization required."));
        }
        List<StoreProduct> products = storeDao.getStoreProducts(store.getStoreId());
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("products", products);
        return ResponseEntity.ok(resp);
    }

    // 3. UPDATE STORE-SPECIFIC STOCK QUANTITY, SIZE, AND PRICE
    @PutMapping("/products/{productId}/stock")
    public ResponseEntity<?> updateBoutiqueStock(@PathVariable("productId") int productId,
                                                @RequestHeader(value = "X-Manager-Id", required = false) Integer headerId,
                                                @RequestBody Map<String, Object> payload) {
        Integer managerId = headerId;
        if (managerId == null && payload.containsKey("managerId")) {
            try { managerId = Integer.parseInt(payload.get("managerId").toString()); } catch (Exception ignored) {}
        }
        if (managerId == null && payload.containsKey("userId")) {
            try { managerId = Integer.parseInt(payload.get("userId").toString()); } catch (Exception ignored) {}
        }

        LocalStore store = verifyManagerAndGetStore(managerId);
        if (store == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied. You can only manage stock for your assigned boutique."));
        }

        Object qtyObj = payload.get("stockQty") != null ? payload.get("stockQty") : payload.get("stockQuantity");
        Integer stockQty = null;
        if (qtyObj != null) {
            try { stockQty = Integer.parseInt(qtyObj.toString()); } catch (Exception ignored) {}
        }
        if (stockQty == null || stockQty < 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Valid stock quantity required"));
        }

        Object priceObj = payload.get("storePrice") != null ? payload.get("storePrice") : payload.get("price");
        BigDecimal storePrice = null;
        if (priceObj != null) {
            try {
                storePrice = new BigDecimal(priceObj.toString());
            } catch (Exception ignored) {}
        }

        String size = payload.get("size") != null ? payload.get("size").toString() : "All Sizes";

        int rows = storeDao.updateStoreProductStock(store.getStoreId(), productId, stockQty, storePrice, size);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Stock updated for boutique " + store.getName()));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Failed to update store stock"));
    }

    // 4. GET ORDERS ASSIGNED TO THIS BOUTIQUE ONLY
    @GetMapping("/orders")
    public ResponseEntity<?> getBoutiqueOrders(@RequestHeader(value = "X-Manager-Id", required = false) Integer headerId,
                                              @RequestParam(value = "userId", required = false) Integer userId,
                                              @RequestParam(value = "managerId", required = false) Integer paramId) {
        Integer managerId = userId != null ? userId : (paramId != null ? paramId : headerId);
        LocalStore store = verifyManagerAndGetStore(managerId);
        if (store == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. You can only view orders assigned to your boutique."));
        }
        List<Order> orders = orderDao.getOrdersByStoreId(store.getStoreId());
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("orders", orders);
        return ResponseEntity.ok(resp);
    }

    // 4B. GET SINGLE ORDER DETAIL (STORE ISOLATION ENFORCED)
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<?> getBoutiqueOrderDetail(@PathVariable("orderId") String orderId,
                                                    @RequestHeader(value = "X-Manager-Id", required = false) Integer headerId,
                                                    @RequestParam(value = "userId", required = false) Integer userId,
                                                    @RequestParam(value = "managerId", required = false) Integer paramId) {
        Integer managerId = userId != null ? userId : (paramId != null ? paramId : headerId);
        LocalStore store = verifyManagerAndGetStore(managerId);
        if (store == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. Valid Boutique Manager authorization required."));
        }
        Order order = orderDao.getOrderById(orderId);
        if (order == null || (order.getStoreId() != null && !order.getStoreId().equals(store.getStoreId()))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. Order not found or not assigned to your boutique."));
        }
        return ResponseEntity.ok(Map.of("success", true, "order", order));
    }

    // 5. UPDATE ORDER PREPARATION STATUS (Permitted: "Store Confirmed", "Preparing Order", "Ready for Pickup")
    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<?> updatePreparationStatus(@PathVariable("orderId") String orderId,
                                                    @RequestHeader(value = "X-Manager-Id", required = false) Integer headerId,
                                                    @RequestBody Map<String, Object> payload) {
        Integer managerId = headerId;
        if (managerId == null && payload.containsKey("managerId")) {
            try { managerId = Integer.parseInt(payload.get("managerId").toString()); } catch (Exception ignored) {}
        }

        LocalStore store = verifyManagerAndGetStore(managerId);
        if (store == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied. You can only update orders for your assigned boutique."));
        }

        String rawStatus = (String) payload.get("status");
        if (rawStatus == null || rawStatus.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Status is required"));
        }

        String normalized = rawStatus.trim().toUpperCase();
        String validStatus;
        int statusCode;

        if (normalized.contains("PACKED") || normalized.contains("PACK")) {
            validStatus = "Packed";
            statusCode = 5;
        } else if (normalized.contains("READY") || normalized.contains("PICKUP")) {
            validStatus = "Ready for Pickup";
            statusCode = 6;
        } else if (normalized.contains("PREPARING")) {
            validStatus = "Preparing Your Order";
            statusCode = 4;
        } else if (normalized.contains("CONFIRM")) {
            validStatus = "Store Confirmed";
            statusCode = 3;
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid boutique status transition. Permitted: 'Store Confirmed', 'Preparing Your Order', 'Packed', 'Ready for Pickup'."));
        }

        String notes = payload.get("notes") != null ? payload.get("notes").toString() : "Boutique Manager updated order to " + validStatus;
        int rows = orderDao.updateOrderStatusByStore(orderId, store.getStoreId(), validStatus, statusCode, managerId, notes);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Order #" + orderId + " marked as " + validStatus, "status", validStatus));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Order not found or not assigned to your boutique"));
    }

    // 6. BOUTIQUE-SPECIFIC SUMMARY KPIS
    @GetMapping("/stats")
    public ResponseEntity<?> getBoutiqueStats(@RequestHeader(value = "X-Manager-Id", required = false) Integer headerId,
                                             @RequestParam(value = "userId", required = false) Integer userId,
                                             @RequestParam(value = "managerId", required = false) Integer paramId) {
        Integer managerId = userId != null ? userId : (paramId != null ? paramId : headerId);
        LocalStore store = verifyManagerAndGetStore(managerId);
        if (store == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. Valid Boutique Manager authorization required."));
        }

        int storeId = store.getStoreId();
        Map<String, Object> stats = new HashMap<>();
        stats.put("store", store);

        Integer totalItemsInStock = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(COALESCE(stock_qty, stock_quantity)), 0) FROM store_product WHERE store_id = ?", Integer.class, storeId);
        Integer assignedOrders = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE store_id = ?", Integer.class, storeId);
        Integer pendingOrders = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE store_id = ? AND LOWER(status) IN ('order confirmed', 'store confirmed', 'preparing order')", Integer.class, storeId);
        Integer readyOrders = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE store_id = ? AND LOWER(status) = 'ready for pickup'", Integer.class, storeId);
        BigDecimal boutiqueRevenue = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(total_amount), 0.00) FROM orders WHERE store_id = ? AND LOWER(payment_status) = 'paid'", BigDecimal.class, storeId);
        Integer lowStockCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM store_product WHERE store_id = ? AND COALESCE(stock_qty, stock_quantity) < 5", Integer.class, storeId);
        Integer productCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM store_product WHERE store_id = ?", Integer.class, storeId);

        stats.put("totalStockUnits", totalItemsInStock != null ? totalItemsInStock : 0);
        stats.put("totalOrders", assignedOrders != null ? assignedOrders : 0);
        stats.put("assignedOrders", assignedOrders != null ? assignedOrders : 0);
        stats.put("preparingOrders", pendingOrders != null ? pendingOrders : 0);
        stats.put("readyOrders", readyOrders != null ? readyOrders : 0);
        stats.put("totalRevenue", boutiqueRevenue != null ? boutiqueRevenue : BigDecimal.ZERO);
        stats.put("totalProducts", productCount != null ? productCount : 0);
        stats.put("lowStockItems", lowStockCount != null ? lowStockCount : 0);

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("stats", stats);
        return ResponseEntity.ok(resp);
    }
}
