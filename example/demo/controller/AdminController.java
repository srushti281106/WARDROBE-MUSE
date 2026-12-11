package com.example.demo.controller;

import com.example.demo.dao.CategoryDao;
import com.example.demo.dao.InvoiceDao;
import com.example.demo.dao.OrderDao;
import com.example.demo.dao.PaymentDao;
import com.example.demo.dao.ProductDao;
import com.example.demo.dao.StoreDao;
import com.example.demo.dao.UserDao;
import com.example.demo.model.*;
import com.example.demo.service.PasswordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final UserDao userDao;
    private final ProductDao productDao;
    private final OrderDao orderDao;
    private final CategoryDao categoryDao;
    private final StoreDao storeDao;
    private final JdbcTemplate jdbcTemplate;
    private final PasswordService passwordService;
    private final PaymentDao paymentDao;
    private final InvoiceDao invoiceDao;

    public AdminController(UserDao userDao, ProductDao productDao, OrderDao orderDao,
                           CategoryDao categoryDao, StoreDao storeDao,
                           JdbcTemplate jdbcTemplate, PasswordService passwordService,
                           PaymentDao paymentDao, InvoiceDao invoiceDao) {
        this.userDao = userDao;
        this.productDao = productDao;
        this.orderDao = orderDao;
        this.categoryDao = categoryDao;
        this.storeDao = storeDao;
        this.jdbcTemplate = jdbcTemplate;
        this.passwordService = passwordService;
        this.paymentDao = paymentDao;
        this.invoiceDao = invoiceDao;
    }

    private boolean verifyAdmin(Integer adminId) {
        if (adminId == null) return false;
        User user = userDao.getUserById(adminId);
        return user != null && "admin".equalsIgnoreCase(user.getRole());
    }

    // 0. SAFE SETUP FOR FIRST ADMINISTRATOR (NO HARDCODED CREDENTIALS)
    @PostMapping("/setup-initial-admin")
    public ResponseEntity<Map<String, Object>> setupInitialAdmin(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        int adminCount = userDao.countAdmins();
        if (adminCount > 0) {
            response.put("success", false);
            response.put("message", "An administrator already exists. Please log in or use administrative delegation.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        String name = payload.get("fullName");
        String email = payload.get("email");
        String password = payload.get("password");
        String phone = payload.get("phone");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Email and secure password are required for initial administrator setup.");
            return ResponseEntity.badRequest().body(response);
        }

        User admin = new User();
        admin.setFullName(name != null ? name.trim() : "System Administrator");
        admin.setEmail(email.trim());
        admin.setPassword(passwordService.encode(password));
        admin.setPhone(phone != null ? phone.trim() : "+91 98200 00001");
        admin.setRole("admin");
        admin.setNearestBoutiqueId(1);

        int rows = userDao.insertUser(admin);
        if (rows > 0) {
            User created = userDao.getUserByEmail(email.trim());
            if (created != null) created.setPassword(null);
            response.put("success", true);
            response.put("message", "First administrator configured successfully! Please sign in.");
            response.put("user", created);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        response.put("success", false);
        response.put("message", "Failed to create administrator record.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    // A. DASHBOARD OVERVIEW & COMPREHENSIVE KPIS
    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                              @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        Map<String, Object> stats = new HashMap<>();

        Integer totalUsers = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
        Integer totalCustomers = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE LOWER(role) = 'customer'", Integer.class);
        Integer totalBoutiques = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM local_store", Integer.class);
        Integer totalProducts = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM product", Integer.class);
        Integer totalOrders = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
        Integer totalPartners = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM delivery_partner", Integer.class);

        Integer successfulPayments = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE UPPER(payment_status) IN ('PAID', 'PAID_DEMO')", Integer.class);
        Integer pendingPayments = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE UPPER(payment_status) = 'PENDING'", Integer.class);

        Integer pendingDeliveries = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE LOWER(status) NOT IN ('delivered', 'cancelled')", Integer.class);

        Integer pendingOrders = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE LOWER(status) IN ('order placed', 'payment confirmed', 'order confirmed', 'store confirmed', 'preparing your order', 'preparing order', 'packed', 'ready for pickup')", Integer.class);
        Integer shippedOrders = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE LOWER(status) IN ('shipped', 'picked up by delivery partner', 'picked up', 'in transit')", Integer.class);
        Integer outForDeliveryOrders = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE LOWER(status) = 'out for delivery'", Integer.class);
        Integer deliveredOrders = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE LOWER(status) = 'delivered'", Integer.class);
        Integer cancelledOrders = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE LOWER(status) = 'cancelled'", Integer.class);

        BigDecimal totalSales = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(total_amount), 0.00) FROM orders WHERE UPPER(payment_status) IN ('PAID', 'PAID_DEMO')", BigDecimal.class);

        stats.put("totalUsers", totalUsers != null ? totalUsers : 0);
        stats.put("totalCustomers", totalCustomers != null ? totalCustomers : (totalUsers != null ? totalUsers : 0));
        stats.put("totalBoutiques", totalBoutiques != null ? totalBoutiques : 0);
        stats.put("totalProducts", totalProducts != null ? totalProducts : 0);
        stats.put("totalOrders", totalOrders != null ? totalOrders : 0);
        stats.put("totalPartners", totalPartners != null ? totalPartners : 0);
        stats.put("successfulPayments", successfulPayments != null ? successfulPayments : 0);
        stats.put("pendingPayments", pendingPayments != null ? pendingPayments : 0);
        stats.put("pendingDeliveries", pendingDeliveries != null ? pendingDeliveries : 0);

        stats.put("pendingOrders", pendingOrders != null ? pendingOrders : 0);
        stats.put("shippedOrders", shippedOrders != null ? shippedOrders : 0);
        stats.put("outForDeliveryOrders", outForDeliveryOrders != null ? outForDeliveryOrders : 0);
        stats.put("deliveredOrders", deliveredOrders != null ? deliveredOrders : 0);
        stats.put("cancelledOrders", cancelledOrders != null ? cancelledOrders : 0);
        stats.put("totalSales", totalSales != null ? totalSales : BigDecimal.ZERO);

        return ResponseEntity.ok(stats);
    }

    // B. USER MANAGEMENT (Passwords are completely masked)
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                        @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        List<User> users = userDao.getAllUsers();
        for (User u : users) {
            u.setPassword(null);
        }
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{userId}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable("userId") int targetUserId,
                                            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                            @RequestBody Map<String, String> body) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        String role = body.get("role");
        if (role == null || role.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Role is required"));
        }

        int rows = userDao.updateUserRole(targetUserId, role.trim().toLowerCase());
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "User role updated successfully to " + role));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable("userId") int targetUserId,
                                        @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        if (adminId != null && adminId == targetUserId) {
            return ResponseEntity.badRequest().body(Map.of("error", "You cannot delete your own administrative account"));
        }
        int rows = userDao.deleteUser(targetUserId);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "User account removed"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
    }

    // B2. CUSTOMER MANAGEMENT (SEARCH, PROFILE, ACTIVE/DEACTIVE STATUS, ORDER HISTORY)
    @GetMapping("/customers")
    public ResponseEntity<?> getCustomersAdmin(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                              @RequestParam(value = "adminId", required = false) Integer paramAdminId,
                                              @RequestParam(value = "search", required = false) String search) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        List<User> list = userDao.getAllUsers();
        List<User> customers = new ArrayList<>();
        for (User u : list) {
            if ("customer".equalsIgnoreCase(u.getRole())) {
                u.setPassword(null);
                if (search != null && !search.trim().isEmpty()) {
                    String q = search.trim().toLowerCase();
                    boolean matches = (u.getFullName() != null && u.getFullName().toLowerCase().contains(q)) ||
                                      (u.getEmail() != null && u.getEmail().toLowerCase().contains(q)) ||
                                      (u.getPhone() != null && u.getPhone().toLowerCase().contains(q));
                    if (matches) customers.add(u);
                } else {
                    customers.add(u);
                }
            }
        }
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/customers/{id}")
    public ResponseEntity<?> getCustomerByIdAdmin(@PathVariable("id") int customerId,
                                                  @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        User u = userDao.getUserById(customerId);
        if (u == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Customer not found"));
        u.setPassword(null);
        return ResponseEntity.ok(u);
    }

    @PutMapping("/customers/{id}/status")
    public ResponseEntity<?> updateCustomerStatus(@PathVariable("id") int customerId,
                                                  @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                                  @RequestBody Map<String, String> body) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        String status = body.get("status");
        if (status == null || status.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Status is required (Active or Inactive)"));
        }
        String validStatus = "Inactive".equalsIgnoreCase(status.trim()) ? "Inactive" : "Active";
        int rows = jdbcTemplate.update("UPDATE users SET status = ? WHERE id = ? OR user_id = ?", validStatus, customerId, customerId);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Customer account marked as " + validStatus, "status", validStatus));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Customer record not found"));
    }

    @GetMapping("/customers/{id}/orders")
    public ResponseEntity<?> getCustomerOrdersAdmin(@PathVariable("id") int customerId,
                                                    @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        List<Order> orders = orderDao.getOrdersByUserId(customerId);
        return ResponseEntity.ok(orders);
    }

    // C. BOUTIQUES / LOCAL STORES MANAGEMENT (CRUD)
    @GetMapping({"/stores", "/boutiques"})
    public ResponseEntity<?> getAllStoresAdmin(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                              @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        return ResponseEntity.ok(storeDao.getAllStores());
    }

    @GetMapping({"/stores/{id}", "/boutiques/{id}"})
    public ResponseEntity<?> getStoreByIdAdmin(@PathVariable("id") int storeId,
                                               @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        LocalStore s = storeDao.getStoreById(storeId);
        if (s == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Boutique not found"));
        return ResponseEntity.ok(s);
    }

    @GetMapping({"/stores/{id}/products", "/boutiques/{id}/products"})
    public ResponseEntity<?> getStoreProductsAdmin(@PathVariable("id") int storeId,
                                                   @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        return ResponseEntity.ok(storeDao.getStoreProducts(storeId));
    }

    @GetMapping({"/stores/{id}/orders", "/boutiques/{id}/orders"})
    public ResponseEntity<?> getStoreOrdersAdmin(@PathVariable("id") int storeId,
                                                 @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        return ResponseEntity.ok(orderDao.getOrdersByStoreId(storeId));
    }

    @PostMapping({"/stores", "/boutiques"})
    public ResponseEntity<?> addStore(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                      @RequestBody LocalStore store) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        if (store.getName() == null || store.getName().trim().isEmpty() ||
            store.getAddress() == null || store.getAddress().trim().isEmpty() ||
            store.getPhone() == null || store.getPhone().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Boutique name, address, and phone number are required."));
        }

        int rows = storeDao.insertStore(store);
        if (rows > 0) {
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true, "message", "Boutique registered successfully"));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Failed to register boutique"));
    }

    @PutMapping({"/stores/{id}", "/boutiques/{id}"})
    public ResponseEntity<?> updateStore(@PathVariable("id") int storeId,
                                         @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                         @RequestBody LocalStore store) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        store.setStoreId(storeId);
        store.setId(storeId);
        int rows = storeDao.updateStore(store);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Boutique details updated successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Boutique record not found"));
    }

    @DeleteMapping({"/stores/{id}", "/boutiques/{id}"})
    public ResponseEntity<?> deleteStore(@PathVariable("id") int storeId,
                                         @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        try {
            Integer activeCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM orders WHERE store_id = ? AND LOWER(status) NOT IN ('delivered', 'cancelled')",
                    Integer.class, storeId);
            if (activeCount != null && activeCount > 0) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "Cannot safely delete boutique: There are " + activeCount + " active orders pending. Reassign them before deletion."));
            }

            jdbcTemplate.update("UPDATE orders SET store_id = NULL WHERE store_id = ?", storeId);
            jdbcTemplate.update("UPDATE order_item SET store_id = NULL WHERE store_id = ?", storeId);
            jdbcTemplate.update("UPDATE users SET nearest_boutique_id = 1 WHERE nearest_boutique_id = ?", storeId);
            jdbcTemplate.update("DELETE FROM store_product WHERE store_id = ?", storeId);

            int rows = storeDao.deleteStore(storeId);
            if (rows > 0) {
                return ResponseEntity.ok(Map.of("success", true, "message", "Boutique safely deleted."));
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Boutique record not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "error", "Error safely deleting boutique: " + e.getMessage()));
        }
    }

    // D. BOUTIQUE MANAGER ACCOUNTS & STORE ASSIGNMENT
    @GetMapping("/managers")
    public ResponseEntity<?> getManagers(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                         @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        String sql = "SELECT u.id, u.full_name, u.email, u.phone, u.role, COALESCE(u.status, 'Active') AS status, " +
                     "u.nearest_boutique_id, s.store_id, s.name AS store_name, s.address AS store_address " +
                     "FROM users u " +
                     "LEFT JOIN local_store s ON s.manager_user_id = u.id OR s.store_id = u.nearest_boutique_id " +
                     "WHERE LOWER(u.role) IN ('store_manager', 'manager') " +
                     "ORDER BY u.id ASC";
        List<Map<String, Object>> managers = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", rs.getInt("id"));
            m.put("userId", rs.getInt("id"));
            m.put("fullName", rs.getString("full_name"));
            m.put("email", rs.getString("email"));
            m.put("phone", rs.getString("phone"));
            m.put("role", rs.getString("role"));
            m.put("status", rs.getString("status"));
            int storeId = rs.getInt("store_id");
            if (storeId == 0) storeId = rs.getInt("nearest_boutique_id");
            m.put("storeId", storeId > 0 ? storeId : null);
            m.put("storeName", rs.getString("store_name"));
            m.put("storeAddress", rs.getString("store_address"));
            return m;
        });
        return ResponseEntity.ok(managers);
    }

    @PostMapping({"/managers", "/create-manager"})
    public ResponseEntity<?> createManagerAccount(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                                  @RequestBody Map<String, Object> payload) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        String name = (String) payload.get("fullName");
        if (name == null) name = (String) payload.get("name");
        String email = (String) payload.get("email");
        String phone = (String) payload.get("phone");
        String password = (String) payload.get("password");
        String status = (String) payload.getOrDefault("status", "Active");
        Integer storeId = payload.get("storeId") != null ? Integer.parseInt(payload.get("storeId").toString()) : 1;

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email and password are required"));
        }

        User existing = userDao.getUserByEmail(email.trim());
        if (existing != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Email already registered"));
        }

        User manager = new User();
        manager.setFullName(name != null ? name.trim() : "Boutique Manager");
        manager.setEmail(email.trim());
        manager.setPhone(phone != null ? phone.trim() : "+91 98201 00000");
        manager.setPassword(passwordService.encode(password));
        manager.setRole("store_manager");
        manager.setStatus(status != null ? status : "Active");
        manager.setNearestBoutiqueId(storeId);

        int rows = userDao.insertUser(manager);
        if (rows > 0) {
            User created = userDao.getUserByEmail(email.trim());
            if (created != null && storeId != null) {
                storeDao.assignManagerToStore(storeId, created.getId());
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true, "message", "Boutique manager account created and assigned!"));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Failed to create manager account"));
    }

    @PutMapping("/managers/{id}")
    public ResponseEntity<?> updateManagerAccount(@PathVariable("id") int managerId,
                                                  @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                                  @RequestBody Map<String, Object> payload) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        String name = (String) payload.get("fullName");
        String email = (String) payload.get("email");
        String phone = (String) payload.get("phone");
        String status = (String) payload.get("status");
        String password = (String) payload.get("password");
        Integer storeId = payload.get("storeId") != null ? Integer.parseInt(payload.get("storeId").toString()) : null;

        User user = userDao.getUserById(managerId);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Manager not found"));
        }

        userDao.updateStaffUser(managerId,
                name != null ? name.trim() : user.getFullName(),
                email != null ? email.trim() : user.getEmail(),
                phone != null ? phone.trim() : user.getPhone(),
                status != null ? status : user.getStatus(),
                storeId);

        if (password != null && !password.trim().isEmpty()) {
            userDao.updatePassword(managerId, password.trim());
        }

        if (storeId != null) {
            storeDao.assignManagerToStore(storeId, managerId);
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "Manager account updated successfully"));
    }

    @PutMapping("/managers/{id}/status")
    public ResponseEntity<?> updateManagerStatus(@PathVariable("id") int managerId,
                                                 @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                                 @RequestBody Map<String, String> payload) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        String status = payload.get("status");
        if (status == null || status.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Status is required"));
        }

        int rows = userDao.updateUserStatus(managerId, status.trim());
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Manager status updated to " + status));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Manager not found"));
    }

    @PostMapping("/stores/{storeId}/assign-manager")
    public ResponseEntity<?> assignManagerToStore(@PathVariable("storeId") int storeId,
                                                  @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                                  @RequestBody Map<String, Integer> payload) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        Integer managerUserId = payload.get("managerUserId");
        if (managerUserId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "managerUserId is required"));
        }

        int rows = storeDao.assignManagerToStore(storeId, managerUserId);
        if (rows > 0) {
            userDao.updateUserRole(managerUserId, "store_manager");
            return ResponseEntity.ok(Map.of("success", true, "message", "Manager assigned to boutique successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Store not found"));
    }

    private String saveUploadedImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        String original = file.getOriginalFilename();
        if (original == null || original.trim().isEmpty()) {
            original = "product_" + System.currentTimeMillis() + ".jpg";
        }

        // Clean and sanitize filename
        original = Paths.get(original).getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");
        String lower = original.toLowerCase();
        if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg") && !lower.endsWith(".png") && !lower.endsWith(".webp")) {
            throw new IllegalArgumentException("Unsupported file type (" + original + "). Only JPG, JPEG, PNG, and WebP are allowed.");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File size exceeds 10MB limit.");
        }

        List<Path> targetDirs = List.of(
            Paths.get("D:/UDP/wardrobe_muse/demo/src/main/resources/static/images"),
            Paths.get("D:/UDP/wardrobe_muse/demo/target/classes/static/images")
        );

        for (Path dir : targetDirs) {
            try {
                if (!Files.exists(dir)) {
                    Files.createDirectories(dir);
                }
                Path dest = dir.resolve(original);
                Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception ignored) {}
        }

        return "images/" + original;
    }

    // E. PRODUCTS & CATEGORIES MANAGEMENT
    @GetMapping("/products")
    public ResponseEntity<?> getAllProducts(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                           @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        return ResponseEntity.ok(productDao.getAllProducts());
    }

    @PostMapping("/products")
    public ResponseEntity<?> addProduct(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                       @RequestBody Product product) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        int rows = productDao.insertProduct(product);
        if (rows > 0) {
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true, "message", "Product added successfully", "product", product));
        }
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to add product"));
    }

    @PostMapping(value = "/products/form", consumes = {"multipart/form-data"})
    public ResponseEntity<?> addProductMultipart(
            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam("price") BigDecimal price,
            @RequestParam(value = "stock", defaultValue = "10") Integer stock,
            @RequestParam(value = "sizes", defaultValue = "XS, S, M, L, XL") String sizes,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            @RequestParam(value = "mainImage", required = false) MultipartFile mainImage,
            @RequestParam(value = "extraImage1", required = false) MultipartFile extraImage1,
            @RequestParam(value = "extraImage2", required = false) MultipartFile extraImage2) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        if (name == null || name.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Product name is required."));
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "A valid positive price is required."));
        }

        try {
            List<String> images = new ArrayList<>();
            String mainPath = saveUploadedImage(mainImage);
            if (mainPath != null) {
                images.add(mainPath);
            } else if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                mainPath = imageUrl.trim();
                images.add(mainPath);
            } else {
                mainPath = "images/new2-01.jpg";
                images.add(mainPath);
            }

            String extra1 = saveUploadedImage(extraImage1);
            if (extra1 != null) images.add(extra1);

            String extra2 = saveUploadedImage(extraImage2);
            if (extra2 != null) images.add(extra2);

            Product p = new Product();
            p.setName(name.trim());
            p.setCategory(category.trim().toLowerCase());
            p.setPrice(price);
            p.setStock(stock != null ? stock : 10);
            p.setSizes(sizes != null ? sizes.trim() : "XS, S, M, L, XL");
            p.setDescription(description != null ? description.trim() : "");
            p.setImage(mainPath);
            p.setImageUrl(mainPath);
            p.setBrand("Wardrobe Muse");
            p.setRating(4.9);
            p.setIsExpress(true);

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < images.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append("\"").append(images.get(i)).append("\"");
            }
            sb.append("]");
            p.setImagesJson(sb.toString());

            int rows = productDao.insertProduct(p);
            if (rows > 0) {
                return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true, "message", "Product added successfully with gallery!", "product", p));
            }
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to add product to catalog."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Error uploading product images: " + e.getMessage()));
        }
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable("id") int id,
                                          @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                          @RequestBody Product product) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        product.setId(id);
        product.setProductId(id);
        int rows = productDao.updateProduct(product);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Product updated successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "message", "Product not found"));
    }

    @PutMapping(value = "/products/{id}/form", consumes = {"multipart/form-data"})
    public ResponseEntity<?> updateProductMultipart(
            @PathVariable("id") int id,
            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam("price") BigDecimal price,
            @RequestParam(value = "stock", defaultValue = "10") Integer stock,
            @RequestParam(value = "sizes", defaultValue = "XS, S, M, L, XL") String sizes,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            @RequestParam(value = "mainImage", required = false) MultipartFile mainImage,
            @RequestParam(value = "extraImage1", required = false) MultipartFile extraImage1,
            @RequestParam(value = "extraImage2", required = false) MultipartFile extraImage2) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        Product existing = productDao.getProductById(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "message", "Product not found"));
        }

        try {
            List<String> images = new ArrayList<>();
            String mainPath = saveUploadedImage(mainImage);
            if (mainPath != null) {
                images.add(mainPath);
            } else if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                mainPath = imageUrl.trim();
                images.add(mainPath);
            } else {
                mainPath = existing.getImage();
                if (mainPath != null) images.add(mainPath);
            }

            String extra1 = saveUploadedImage(extraImage1);
            if (extra1 != null) images.add(extra1);

            String extra2 = saveUploadedImage(extraImage2);
            if (extra2 != null) images.add(extra2);

            existing.setName(name != null ? name.trim() : existing.getName());
            existing.setCategory(category != null ? category.trim().toLowerCase() : existing.getCategory());
            if (price != null) existing.setPrice(price);
            if (stock != null) existing.setStock(stock);
            if (sizes != null) existing.setSizes(sizes.trim());
            if (description != null) existing.setDescription(description.trim());
            if (mainPath != null) {
                existing.setImage(mainPath);
                existing.setImageUrl(mainPath);
            }

            if (!images.isEmpty()) {
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < images.size(); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append("\"").append(images.get(i)).append("\"");
                }
                sb.append("]");
                existing.setImagesJson(sb.toString());
            }

            int rows = productDao.updateProduct(existing);
            if (rows > 0) {
                return ResponseEntity.ok(Map.of("success", true, "message", "Product updated successfully with gallery!", "product", existing));
            }
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to update product"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Error updating product: " + e.getMessage()));
        }
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable("id") int id,
                                          @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        int rows = productDao.deleteProduct(id);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Product deleted successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "message", "Product not found"));
    }

    @PutMapping("/products/{id}/stock")
    public ResponseEntity<?> updateStock(@PathVariable("id") int id,
                                        @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                        @RequestBody Map<String, Integer> stockMap) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        Integer stock = stockMap.get("stock");
        if (stock == null || stock < 0) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Valid stock quantity required"));
        }
        int rows = productDao.updateStock(id, stock);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Stock updated successfully", "stock", stock));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "message", "Product not found"));
    }

    @GetMapping("/categories")
    public ResponseEntity<?> getAllCategories(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                             @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        return ResponseEntity.ok(categoryDao.getAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<?> addCategory(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                        @RequestBody Category category) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Category name is required."));
        }
        if (category.getCode() == null || category.getCode().trim().isEmpty()) {
            category.setCode(category.getName().toLowerCase().replaceAll("[^a-z0-9]", "-"));
        }

        Category existing = categoryDao.getCategoryByCode(category.getCode().trim());
        if (existing != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("success", false, "message", "Category code already exists."));
        }

        int rows = categoryDao.insertCategory(category);
        if (rows > 0) {
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true, "message", "Category created successfully"));
        }
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Failed to create category"));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable("id") int id,
                                           @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                           @RequestBody Category category) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        category.setId(id);
        int rows = categoryDao.updateCategory(category);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Category updated successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "message", "Category not found"));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable("id") int id,
                                           @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        int result = categoryDao.deleteCategory(id);
        if (result == -1) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Cannot delete category: products are assigned to it."));
        }
        if (result > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Category deleted successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "message", "Category not found"));
    }

    // F. ORDER MANAGEMENT & DELIVERY ASSIGNMENT
    @GetMapping("/orders")
    public ResponseEntity<?> getAllOrders(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                          @RequestParam(value = "adminId", required = false) Integer paramAdminId,
                                          @RequestParam(value = "search", required = false) String search,
                                          @RequestParam(value = "status", required = false) String statusFilter) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        List<Order> allOrders = orderDao.getAllOrders();
        if ((search == null || search.trim().isEmpty()) && (statusFilter == null || statusFilter.trim().isEmpty())) {
            return ResponseEntity.ok(allOrders);
        }

        List<Order> filtered = new ArrayList<>();
        String q = search != null ? search.trim().toLowerCase() : null;
        String sf = statusFilter != null ? statusFilter.trim().toLowerCase() : null;

        for (Order o : allOrders) {
            boolean matchesSearch = true;
            if (q != null && !q.isEmpty()) {
                matchesSearch = (o.getOrderId() != null && o.getOrderId().toLowerCase().contains(q)) ||
                                (o.getCustomerName() != null && o.getCustomerName().toLowerCase().contains(q)) ||
                                (o.getCustomerEmail() != null && o.getCustomerEmail().toLowerCase().contains(q)) ||
                                (o.getCustomerPhone() != null && o.getCustomerPhone().toLowerCase().contains(q));
            }

            boolean matchesStatus = true;
            if (sf != null && !sf.isEmpty() && !"all".equalsIgnoreCase(sf)) {
                matchesStatus = o.getStatus() != null && o.getStatus().toLowerCase().contains(sf);
            }

            if (matchesSearch && matchesStatus) {
                filtered.add(o);
            }
        }
        return ResponseEntity.ok(filtered);
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<?> getOrderDetailsAdmin(@PathVariable("orderId") String orderId,
                                                  @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        Order order = orderDao.getOrderByOrderId(orderId);
        if (order == null) order = orderDao.getOrderById(orderId);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Order not found with ID: " + orderId));
        }
        return ResponseEntity.ok(order);
    }

    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable("orderId") String orderId,
                                              @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                              @RequestBody Map<String, Object> body) {
        Integer id = adminId;
        if (id == null && body.containsKey("adminId")) {
            try { id = Integer.parseInt(body.get("adminId").toString()); } catch (Exception ignored) {}
        }

        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Access denied. Admin authorization required."));
        }

        Order existing = orderDao.getOrderByOrderId(orderId);
        if (existing == null) existing = orderDao.getOrderById(orderId);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "message", "Order not found"));
        }

        // Requirement: "Admin cannot mark an unpaid order as paid manually without a verified payment/refund workflow."
        if (body.containsKey("paymentStatus")) {
            String newPayStatus = body.get("paymentStatus").toString().trim().toUpperCase();
            if ("PAID".equalsIgnoreCase(newPayStatus) && !"PAID".equalsIgnoreCase(existing.getPaymentStatus())) {
                PaymentTransaction pt = paymentDao.getLatestPaymentForOrder(existing.getOrderId());
                if (pt == null || !"Successful".equalsIgnoreCase(pt.getStatus())) {
                    return ResponseEntity.badRequest().body(Map.of(
                            "success", false,
                            "message", "Admin cannot mark an unpaid order as paid without verified payment gateway transaction. Please verify payment first."));
                }
                orderDao.updatePaymentStatus(existing.getOrderId(), "PAID");
            }
        }

        String rawStatus = (String) body.get("status");
        if (rawStatus == null || rawStatus.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Status is required"));
        }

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
        int rows = orderDao.updateOrderStatus(existing.getOrderId(), status, statusCode, "ADMIN", id, notes);
        if (rows > 0) {
            try {
                jdbcTemplate.update("UPDATE delivery SET status = ? WHERE order_id = (SELECT COALESCE(order_id, id) FROM orders WHERE order_id = ? OR id = ? LIMIT 1)", status, existing.getOrderId(), existing.getOrderId());
            } catch (Exception ignored) {}
            return ResponseEntity.ok(Map.of("success", true, "message", "Order status updated to " + status, "status", status, "statusCode", statusCode));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Failed to update order status"));
    }

    @RequestMapping(value = "/orders/{orderId}/assign-partner", method = {RequestMethod.POST, RequestMethod.PUT})
    public ResponseEntity<?> assignDeliveryPartner(@PathVariable("orderId") String orderId,
                                                  @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                                  @RequestBody Map<String, Integer> payload) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        Integer partnerId = payload.get("partnerId");
        if (partnerId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "partnerId is required"));
        }

        int rows = orderDao.assignDeliveryPartner(orderId, partnerId);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Delivery partner assigned successfully to Order #" + orderId));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Order not found with ID: " + orderId));
    }

    // F2. INVOICE AND PAYMENT MONITORING
    @GetMapping("/invoices")
    public ResponseEntity<?> getAllInvoicesAdmin(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        return ResponseEntity.ok(invoiceDao.getAllInvoices());
    }

    @GetMapping("/payments")
    public ResponseEntity<?> getAllPaymentsAdmin(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        List<PaymentTransaction> list = paymentDao.getAllPayments();
        Map<String, Object> kpis = paymentDao.getPaymentKPIs();
        return ResponseEntity.ok(Map.of("success", true, "payments", list, "kpis", kpis));
    }

    // G. DELIVERY PARTNERS MANAGEMENT
    @GetMapping({"/partners", "/delivery-partners"})
    public ResponseEntity<?> getAllPartnersAdmin(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                                @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        return ResponseEntity.ok(storeDao.getAllPartners());
    }

    @PostMapping({"/partners", "/delivery-partners"})
    public ResponseEntity<?> createDeliveryPartnerAdmin(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                                        @RequestBody Map<String, Object> payload) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        String name = (String) payload.get("name");
        String email = (String) payload.get("email");
        String phone = (String) payload.get("phone");
        String password = (String) payload.get("password");
        String vehicle = (String) payload.get("vehicle");
        if (vehicle == null) vehicle = (String) payload.get("vehicleType");
        String deliveryArea = (String) payload.get("deliveryArea");
        String status = (String) payload.getOrDefault("status", "Active");

        if (name == null || phone == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Name and phone are required"));
        }

        if (password == null || password.trim().isEmpty()) {
            password = "password123";
        }
        if (email == null || email.trim().isEmpty()) {
            email = name.trim().toLowerCase().replaceAll("[^a-z0-9]", "") + "@musedelivery.com";
        }

        User partnerUser = new User();
        partnerUser.setFullName(name.trim());
        partnerUser.setEmail(email.trim());
        partnerUser.setPhone(phone.trim());
        partnerUser.setPassword(passwordService.encode(password));
        partnerUser.setRole("delivery_partner");
        partnerUser.setStatus(status != null ? status : "Active");
        partnerUser.setNearestBoutiqueId(1);

        userDao.insertUser(partnerUser);
        User createdUser = userDao.getUserByEmail(email.trim());

        DeliveryPartner dp = new DeliveryPartner();
        dp.setName(name.trim());
        dp.setEmail(email.trim());
        dp.setPhone(phone.trim());
        dp.setVehicleType(vehicle != null ? vehicle.trim() : "EV Scooter");
        dp.setVehicle(vehicle != null ? vehicle.trim() : "EV Scooter");
        dp.setDeliveryArea(deliveryArea != null ? deliveryArea.trim() : "Downtown Core");
        dp.setStatus(status != null ? status : "Active");
        dp.setAvailability("Inactive".equalsIgnoreCase(status) ? "Offline" : "Available");
        dp.setAvailable(!"Inactive".equalsIgnoreCase(status));
        if (createdUser != null) dp.setUserId(createdUser.getId());

        int rows = storeDao.createDeliveryPartner(dp);
        if (rows > 0) {
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true, "message", "Delivery partner created successfully!"));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Failed to create delivery partner record"));
    }

    @PutMapping("/partners/{id}")
    public ResponseEntity<?> updateDeliveryPartnerAdmin(@PathVariable("id") int partnerId,
                                                        @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                                        @RequestBody Map<String, Object> payload) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        DeliveryPartner existing = storeDao.getPartnerById(partnerId);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Delivery partner not found"));
        }

        String name = (String) payload.get("name");
        String email = (String) payload.get("email");
        String phone = (String) payload.get("phone");
        String vehicle = (String) payload.get("vehicle");
        if (vehicle == null) vehicle = (String) payload.get("vehicleType");
        String deliveryArea = (String) payload.get("deliveryArea");
        String status = (String) payload.get("status");
        String password = (String) payload.get("password");

        if (name != null) existing.setName(name.trim());
        if (email != null) existing.setEmail(email.trim());
        if (phone != null) existing.setPhone(phone.trim());
        if (vehicle != null) {
            existing.setVehicleType(vehicle.trim());
            existing.setVehicle(vehicle.trim());
        }
        if (deliveryArea != null) existing.setDeliveryArea(deliveryArea.trim());
        if (status != null) {
            existing.setStatus(status.trim());
            existing.setAvailability("Inactive".equalsIgnoreCase(status) ? "Offline" : "Available");
            existing.setAvailable(!"Inactive".equalsIgnoreCase(status));
        }

        storeDao.updateDeliveryPartner(existing);

        // Synchronize linked user if exists
        if (existing.getUserId() != null && existing.getUserId() > 0) {
            userDao.updateStaffUser(existing.getUserId(), existing.getName(), existing.getEmail(), existing.getPhone(), existing.getStatus(), null);
            if (password != null && !password.trim().isEmpty()) {
                userDao.updatePassword(existing.getUserId(), password.trim());
            }
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "Delivery partner updated successfully"));
    }

    @PutMapping("/partners/{id}/status")
    public ResponseEntity<?> updatePartnerStatusAdmin(@PathVariable("id") int partnerId,
                                                      @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                                      @RequestBody Map<String, String> payload) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        String status = payload.get("status");
        if (status == null || status.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Status is required"));
        }

        int rows = storeDao.updatePartnerStatus(partnerId, status.trim());
        DeliveryPartner dp = storeDao.getPartnerById(partnerId);
        if (dp != null && dp.getUserId() != null) {
            userDao.updateUserStatus(dp.getUserId(), status.trim());
        }

        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Partner status updated to " + status));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Delivery partner not found"));
    }

    @GetMapping({"/partners/{id}/deliveries", "/delivery-partners/{id}/deliveries"})
    public ResponseEntity<?> getPartnerDeliveriesAdmin(@PathVariable("id") int partnerId,
                                                       @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        if (!verifyAdmin(adminId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }
        return ResponseEntity.ok(storeDao.getDeliveriesByPartnerId(partnerId));
    }

    // H. SALES & REVENUE REPORTS
    @GetMapping("/reports")
    public ResponseEntity<?> getSalesReport(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                           @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied. Admin authorization required."));
        }

        Map<String, Object> report = new HashMap<>();

        BigDecimal totalSales = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(total_amount), 0.00) FROM orders WHERE UPPER(payment_status) IN ('PAID', 'PAID_DEMO')", BigDecimal.class);
        Integer totalOrders = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);

        BigDecimal aov = BigDecimal.ZERO;
        if (totalOrders != null && totalOrders > 0 && totalSales != null) {
            aov = totalSales.divide(new BigDecimal(totalOrders), 2, java.math.RoundingMode.HALF_UP);
        }

        List<Map<String, Object>> storeBreakdown = jdbcTemplate.queryForList(
                "SELECT s.name AS store_name, COUNT(o.id) AS order_count, COALESCE(SUM(o.total_amount), 0.00) AS store_revenue " +
                "FROM local_store s " +
                "LEFT JOIN orders o ON o.store_id = s.store_id OR o.store_id = s.id " +
                "GROUP BY s.id, s.name");

        report.put("totalRevenue", totalSales != null ? totalSales : BigDecimal.ZERO);
        report.put("totalOrders", totalOrders != null ? totalOrders : 0);
        report.put("averageOrderValue", aov);
        report.put("storeBreakdown", storeBreakdown);

        return ResponseEntity.ok(report);
    }

    // =========================================================================
    // I. CREATE NEW CLIENT / USER ACCOUNT (PERSIST TO MYSQL WITH BCRYPT)
    // =========================================================================

    @PostMapping("/users")
    public ResponseEntity<?> createClientAdmin(@RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
                                               @RequestBody Map<String, Object> payload) {
        Integer id = adminId;
        if (id == null && payload.containsKey("adminId")) {
            try { id = Integer.parseInt(payload.get("adminId").toString()); } catch (Exception ignored) {}
        }
        if (!verifyAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Access denied. Admin authorization required."));
        }

        String fullName = payload.get("fullName") != null ? payload.get("fullName").toString().trim() : null;
        if (fullName == null || fullName.isEmpty()) {
            fullName = payload.get("name") != null ? payload.get("name").toString().trim() : null;
        }
        String firstName = payload.get("firstName") != null ? payload.get("firstName").toString().trim() : null;
        String lastName = payload.get("lastName") != null ? payload.get("lastName").toString().trim() : null;
        String email = payload.get("email") != null ? payload.get("email").toString().trim() : null;
        String phone = payload.get("phone") != null ? payload.get("phone").toString().trim() : null;
        String password = payload.get("password") != null ? payload.get("password").toString() : null;
        String role = payload.get("role") != null ? payload.get("role").toString().trim().toLowerCase() : "customer";
        
        Integer boutiqueId = 1;
        if (payload.get("nearestBoutiqueId") != null) {
            try { boutiqueId = Integer.parseInt(payload.get("nearestBoutiqueId").toString().trim()); } catch (Exception ignored) {}
        }

        if (fullName == null || fullName.isEmpty()) {
            if (firstName != null && !firstName.isEmpty()) {
                fullName = (firstName + " " + (lastName != null ? lastName : "")).trim();
            }
        } else {
            if (firstName == null || firstName.isEmpty()) {
                String[] parts = fullName.split("\\s+", 2);
                firstName = parts[0];
                if (parts.length > 1 && (lastName == null || lastName.isEmpty())) {
                    lastName = parts[1];
                }
            }
        }

        if (fullName == null || fullName.isEmpty() || email == null || email.isEmpty() || password == null || password.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Full name, email, and password are required."));
        }

        if (phone == null || phone.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number is required."));
        }

        if (password.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Password must be at least 6 characters."));
        }

        if (!email.contains("@") || !email.contains(".")) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Please enter a valid email address."));
        }

        // Duplicate email validation
        User existing = userDao.getUserByEmail(email);
        if (existing != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("success", false, "message", "A user account with this email already exists."));
        }

        User newUser = new User();
        newUser.setFullName(fullName);
        newUser.setFirstName(firstName);
        newUser.setLastName(lastName != null ? lastName : "");
        newUser.setEmail(email);
        newUser.setPhone(phone);
        newUser.setPassword(passwordService.encode(password));
        newUser.setRole(role);
        newUser.setStatus("Active");
        newUser.setNearestBoutiqueId(boutiqueId);

        int rows = userDao.insertUser(newUser);
        if (rows > 0) {
            User created = userDao.getUserByEmail(email);
            if (created != null) {
                created.setPassword(null);
                try {
                    jdbcTemplate.update("INSERT IGNORE INTO wishlist (user_id) VALUES (?)", created.getId());
                    jdbcTemplate.update("INSERT IGNORE INTO cart (user_id) VALUES (?)", created.getId());
                } catch (Exception ignored) {}
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Client account created successfully!",
                "user", created
            ));
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", "Failed to create client account."));
    }
}
