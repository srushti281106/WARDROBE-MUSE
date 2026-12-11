package com.example.demo.controller;

import com.example.demo.dao.UserDao;
import com.example.demo.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private static final Pattern MOBILE_NUMBER_PATTERN = Pattern.compile("^[0-9]{10}$");
    private static final Pattern PINCODE_PATTERN = Pattern.compile("^[0-9]{6}$");
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[^A-Za-z0-9\\s]");

    private volatile boolean addressSchemaChecked = false;

    private final UserDao userDao;
    private final JdbcTemplate jdbcTemplate;

    public UserController(UserDao userDao, JdbcTemplate jdbcTemplate) {
        this.userDao = userDao;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Validates a 10-digit numeric-only mobile number (0-9).
     * Returns null when valid, or an explanatory error message when invalid.
     */
    private String validateMobileNumber(String rawPhone) {
        if (rawPhone == null || rawPhone.isEmpty()) {
            return "Mobile number is required (10 digits, 0-9 only).";
        }
        if (!rawPhone.matches("^[0-9]+$")) {
            return "Mobile number must contain digits only (0-9). No letters, spaces, or symbols allowed.";
        }
        if (!MOBILE_NUMBER_PATTERN.matcher(rawPhone).matches()) {
            return "Mobile number must be exactly 10 digits.";
        }
        return null;
    }

    /**
     * Validates password strength requirements and lists any missing requirements.
     * Returns null when valid, or a clear error message explaining what is missing.
     */
    private String validatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return "Password is required.";
        }
        List<String> missing = new ArrayList<>();
        if (password.length() < 8) {
            missing.add("at least 8 characters");
        }
        if (!UPPERCASE_PATTERN.matcher(password).find()) {
            missing.add("one uppercase letter (A-Z)");
        }
        if (!LOWERCASE_PATTERN.matcher(password).find()) {
            missing.add("one lowercase letter (a-z)");
        }
        if (!DIGIT_PATTERN.matcher(password).find()) {
            missing.add("one digit (0-9)");
        }
        if (!SPECIAL_CHAR_PATTERN.matcher(password).find()) {
            missing.add("one special character (e.g. @, #, $, %, !, *)");
        }
        if (!missing.isEmpty()) {
            return "Password is missing: " + String.join(", ", missing) + ".";
        }
        return null;
    }

    @GetMapping
    public List<User> getAllUsers() {
        List<User> users = userDao.getAllUsers();
        for (User u : users) {
            u.setPassword(null);
        }
        return users;
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable("id") int id) {
        User user = userDao.getUserById(id);
        if (user != null) {
            user.setPassword(null);
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(@RequestBody(required = false) Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();

        if (payload == null || payload.isEmpty()) {
            response.put("success", false);
            response.put("message", "Registration details are required.");
            return ResponseEntity.badRequest().body(response);
        }

        // 1. Accept either 'fullName' or 'name' property
        String fullName = payload.get("fullName") != null ? payload.get("fullName").toString().trim() : null;
        if (fullName == null || fullName.isEmpty()) {
            fullName = payload.get("name") != null ? payload.get("name").toString().trim() : null;
        }

        String firstName = payload.get("firstName") != null ? payload.get("firstName").toString().trim() : null;
        String lastName = payload.get("lastName") != null ? payload.get("lastName").toString().trim() : null;
        String email = payload.get("email") != null ? payload.get("email").toString().trim() : null;
        String phone = payload.get("phone") != null ? payload.get("phone").toString() : null;
        String password = payload.get("password") != null ? payload.get("password").toString() : null;

        Integer boutiqueId = 1;
        if (payload.get("nearestBoutiqueId") != null) {
            try { boutiqueId = Integer.valueOf(payload.get("nearestBoutiqueId").toString().trim()); } catch (NumberFormatException ignored) {}
        } else if (payload.get("boutiqueId") != null) {
            try { boutiqueId = Integer.valueOf(payload.get("boutiqueId").toString().trim()); } catch (NumberFormatException ignored) {}
        }

        // 2. Reconcile firstName, lastName, and fullName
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

        // 3. Strict required-field, mobile number, and password validation
        if (fullName == null || fullName.isEmpty() ||
            email == null || email.isEmpty() ||
            password == null || password.isEmpty()) {
            response.put("success", false);
            response.put("message", "Name, email, and password are required.");
            return ResponseEntity.badRequest().body(response);
        }

        String mobileError = validateMobileNumber(phone);
        if (mobileError != null) {
            response.put("success", false);
            response.put("message", mobileError);
            return ResponseEntity.badRequest().body(response);
        }

        String passwordError = validatePasswordStrength(password);
        if (passwordError != null) {
            response.put("success", false);
            response.put("message", passwordError);
            return ResponseEntity.badRequest().body(response);
        }

        if (!email.contains("@") || !email.contains(".")) {
            response.put("success", false);
            response.put("message", "Please enter a valid email address.");
            return ResponseEntity.badRequest().body(response);
        }

        // 4. Duplicate email validation
        User existing = userDao.getUserByEmail(email);
        if (existing != null) {
            response.put("success", false);
            response.put("message", "Email is already registered. Please sign in.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        // 5. Construct user model - strictly customer role for public registration
        User user = new User();
        user.setFullName(fullName);
        user.setFirstName(firstName);
        user.setLastName(lastName != null ? lastName : "");
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);
        user.setRole("customer");
        user.setNearestBoutiqueId(boutiqueId);

        int rows = userDao.insertUser(user);
        if (rows > 0) {
            User created = userDao.getUserByEmail(email);
            if (created != null) {
                created.setPassword(null); // Never expose password in API response
                try {
                    jdbcTemplate.update("INSERT IGNORE INTO wishlist (user_id) VALUES (?)", created.getId());
                    jdbcTemplate.update("INSERT IGNORE INTO cart (user_id) VALUES (?)", created.getId());
                } catch (Exception ignored) {}
            }
            response.put("success", true);
            response.put("message", "Account registered successfully!");
            response.put("user", created);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        response.put("success", false);
        response.put("message", "Failed to register account.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    // GENERAL VERIFIED LOGIN — Authenticates with BCrypt and returns verified role
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(@RequestBody(required = false) Map<String, String> credentials) {
        Map<String, Object> response = new HashMap<>();
        if (credentials == null) {
            response.put("success", false);
            response.put("message", "Email and password are required.");
            return ResponseEntity.badRequest().body(response);
        }
        String email = credentials.get("email");
        String password = credentials.get("password");

        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            response.put("success", false);
            response.put("message", "Email and password are required.");
            return ResponseEntity.badRequest().body(response);
        }

        User user = userDao.authenticate(email.trim(), password);
        if (user == null) {
            User exists = userDao.getUserByEmail(email.trim());
            if (exists == null) {
                response.put("success", false);
                response.put("message", "Account not found. Please register first.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        if (user.getStatus() != null && "Inactive".equalsIgnoreCase(user.getStatus())) {
            response.put("success", false);
            response.put("message", "Your account has been deactivated. Please contact the administrator.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        user.setPassword(null); // Never return password
        response.put("success", true);
        response.put("message", "Login successful!");
        response.put("user", user);
        response.put("role", user.getRole());
        return ResponseEntity.ok(response);
    }

    // DEDICATED ADMIN LOGIN
    @PostMapping("/admin-login")
    public ResponseEntity<Map<String, Object>> adminLogin(@RequestBody Map<String, String> credentials) {
        Map<String, Object> response = new HashMap<>();
        String email = credentials.get("email");
        String password = credentials.get("password");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Admin email and password are required.");
            return ResponseEntity.badRequest().body(response);
        }

        User user = userDao.authenticate(email.trim(), password);
        if (user == null) {
            User exists = userDao.getUserByEmail(email.trim());
            if (exists == null) {
                response.put("success", false);
                response.put("message", "Admin account not found.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            response.put("success", false);
            response.put("message", "Invalid admin email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        if (user.getStatus() != null && "Inactive".equalsIgnoreCase(user.getStatus())) {
            response.put("success", false);
            response.put("message", "Your account has been deactivated. Please contact the administrator.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        if (!"admin".equalsIgnoreCase(user.getRole())) {
            response.put("success", false);
            response.put("message", "Access denied. Admin authorization required.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        user.setPassword(null);
        response.put("success", true);
        response.put("message", "Admin access verified!");
        response.put("user", user);
        return ResponseEntity.ok(response);
    }

    // DEDICATED BOUTIQUE MANAGER LOGIN
    @PostMapping("/manager-login")
    public ResponseEntity<Map<String, Object>> managerLogin(@RequestBody Map<String, String> credentials) {
        Map<String, Object> response = new HashMap<>();
        String email = credentials.get("email");
        String password = credentials.get("password");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Store manager email and password are required.");
            return ResponseEntity.badRequest().body(response);
        }

        User user = userDao.authenticate(email.trim(), password);
        if (user == null) {
            response.put("success", false);
            response.put("message", "Invalid credentials.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        if (user.getStatus() != null && "Inactive".equalsIgnoreCase(user.getStatus())) {
            response.put("success", false);
            response.put("message", "Your account has been deactivated. Please contact the administrator.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        if (!"store_manager".equalsIgnoreCase(user.getRole()) && !"manager".equalsIgnoreCase(user.getRole())) {
            response.put("success", false);
            response.put("message", "Access denied. Boutique Manager authorization required.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        user.setPassword(null);
        response.put("success", true);
        response.put("message", "Boutique Manager access verified!");
        response.put("user", user);

        // Attach store details if available
        try {
            List<Map<String, Object>> stores = jdbcTemplate.queryForList(
                "SELECT COALESCE(store_id, id) AS storeId, name AS storeName FROM local_store WHERE manager_user_id = ? LIMIT 1",
                user.getId()
            );
            if (!stores.isEmpty()) {
                response.put("storeId", stores.get(0).get("storeId"));
                response.put("storeName", stores.get(0).get("storeName"));
            }
        } catch (Exception ignored) {}

        return ResponseEntity.ok(response);
    }

    // DEDICATED DELIVERY PARTNER LOGIN
    @PostMapping("/delivery-login")
    public ResponseEntity<Map<String, Object>> deliveryLogin(@RequestBody Map<String, String> credentials) {
        Map<String, Object> response = new HashMap<>();
        String email = credentials.get("email");
        String password = credentials.get("password");

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Delivery partner email and password are required.");
            return ResponseEntity.badRequest().body(response);
        }

        User user = userDao.authenticate(email.trim(), password);
        if (user == null) {
            response.put("success", false);
            response.put("message", "Invalid credentials.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        if (user.getStatus() != null && "Inactive".equalsIgnoreCase(user.getStatus())) {
            response.put("success", false);
            response.put("message", "Your account has been deactivated. Please contact the administrator.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        if (!"delivery_partner".equalsIgnoreCase(user.getRole()) && !"delivery".equalsIgnoreCase(user.getRole())) {
            response.put("success", false);
            response.put("message", "Access denied. Delivery Partner authorization required.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        user.setPassword(null);
        response.put("success", true);
        response.put("message", "Delivery Partner access verified!");
        response.put("user", user);

        // Attach partner details if available
        try {
            List<Map<String, Object>> partners = jdbcTemplate.queryForList(
                "SELECT COALESCE(partner_id, id) AS partnerId, vehicle_type AS vehicleType FROM delivery_partner WHERE user_id = ? OR phone = ? LIMIT 1",
                user.getId(), user.getPhone()
            );
            if (!partners.isEmpty()) {
                response.put("partnerId", partners.get(0).get("partnerId"));
                response.put("vehicleType", partners.get(0).get("vehicleType"));
            }
        } catch (Exception ignored) {}

        return ResponseEntity.ok(response);
    }

    // PROFILE UPDATE & AVATAR
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateProfile(@PathVariable("id") int id, @RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        user.setId(id);
        user.setUserId(id);
        int rows = userDao.updateUserProfile(user);
        if (rows > 0) {
            User updated = userDao.getUserById(id);
            if (updated != null) updated.setPassword(null);
            response.put("success", true);
            response.put("message", "Profile updated successfully!");
            response.put("user", updated);
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "User not found.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @RequestMapping(value = {"/{id}/avatar", "/{id}/profile-image"}, method = {RequestMethod.POST, RequestMethod.PUT})
    public ResponseEntity<Map<String, Object>> updateAvatar(@PathVariable("id") int id, @RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        String avatarData = null;
        if (body != null) {
            if (body.get("profileImage") != null) avatarData = body.get("profileImage").toString();
            else if (body.get("avatar") != null) avatarData = body.get("avatar").toString();
            else if (body.get("image") != null) avatarData = body.get("image").toString();
            else if (body.get("imageUrl") != null) avatarData = body.get("imageUrl").toString();
        }
        if (avatarData == null || avatarData.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Avatar image data is required.");
            return ResponseEntity.badRequest().body(response);
        }

        int rows = userDao.updateProfileImage(id, avatarData.trim());
        if (rows > 0) {
            response.put("success", true);
            response.put("message", "Profile photo updated successfully!");
            response.put("profileImage", avatarData.trim());
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "Failed to update profile photo.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // ADDRESS MANAGEMENT (Structured Fields + Strict Ownership Verification)
    private void ensureAddressSchema() {
        if (addressSchemaChecked) {
            return;
        }
        synchronized (this) {
            if (addressSchemaChecked) {
                return;
            }
            String[] ddlStatements = {
                "ALTER TABLE address ADD COLUMN IF NOT EXISTS full_name VARCHAR(120) DEFAULT NULL",
                "ALTER TABLE address ADD COLUMN IF NOT EXISTS phone VARCHAR(20) DEFAULT NULL",
                "ALTER TABLE address ADD COLUMN IF NOT EXISTS house_no VARCHAR(100) DEFAULT NULL",
                "ALTER TABLE address ADD COLUMN IF NOT EXISTS street_area VARCHAR(255) DEFAULT NULL",
                "ALTER TABLE address ADD COLUMN IF NOT EXISTS landmark VARCHAR(150) DEFAULT NULL",
                "ALTER TABLE address ADD COLUMN IF NOT EXISTS state VARCHAR(80) DEFAULT NULL",
                "ALTER TABLE address ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
            };
            for (String ddl : ddlStatements) {
                try {
                    jdbcTemplate.execute(ddl);
                } catch (Exception ignored) {}
            }
            addressSchemaChecked = true;
        }
    }

    private String cleanDigits(String raw) {
        return raw == null ? "" : raw.replaceAll("[^0-9]", "");
    }

    private String strVal(Object obj) {
        return obj == null ? "" : obj.toString().trim();
    }

    private Integer parseRequesterUserId(String headerUserId, Map<String, Object> body) {
        if (headerUserId != null && !headerUserId.trim().isEmpty()) {
            try {
                return Integer.valueOf(headerUserId.trim());
            } catch (NumberFormatException ignored) {}
        }
        if (body != null && body.get("requesterUserId") != null) {
            try {
                return Integer.valueOf(body.get("requesterUserId").toString().trim());
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }

    private Map<String, Object> formatAddressRow(Map<String, Object> row, User fallbackUser) {
        Map<String, Object> addr = new HashMap<>();
        Object idObj = row.get("id") != null ? row.get("id") : row.get("address_id");
        addr.put("id", idObj);
        addr.put("addressId", idObj);
        addr.put("userId", row.get("user_id"));
        addr.put("title", strVal(row.get("title")).isEmpty() ? "Home" : strVal(row.get("title")));

        String fullName = strVal(row.get("full_name"));
        if (fullName.isEmpty() && fallbackUser != null) {
            fullName = fallbackUser.getFullName() != null && !fallbackUser.getFullName().trim().isEmpty()
                    ? fallbackUser.getFullName().trim()
                    : ((fallbackUser.getFirstName() != null ? fallbackUser.getFirstName() : "") + " "
                       + (fallbackUser.getLastName() != null ? fallbackUser.getLastName() : "")).trim();
        }

        String phone = strVal(row.get("phone"));
        if (phone.isEmpty() && fallbackUser != null && fallbackUser.getPhone() != null) {
            String d = cleanDigits(fallbackUser.getPhone());
            phone = d.length() >= 10 ? d.substring(d.length() - 10) : d;
        }

        String addressLine = strVal(row.get("address_line"));
        String houseNo = strVal(row.get("house_no"));
        String streetArea = strVal(row.get("street_area"));
        String landmark = strVal(row.get("landmark"));
        if (houseNo.isEmpty() && streetArea.isEmpty() && !addressLine.isEmpty()) {
            String[] parts = addressLine.split(",", 2);
            houseNo = parts[0].trim();
            streetArea = parts.length > 1 ? parts[1].trim() : parts[0].trim();
        }

        String city = strVal(row.get("city"));
        String state = strVal(row.get("state"));
        String pincode = strVal(row.get("pincode"));

        List<String> formattedParts = new ArrayList<>();
        if (!houseNo.isEmpty()) formattedParts.add(houseNo);
        if (!streetArea.isEmpty() && !streetArea.equals(houseNo)) formattedParts.add(streetArea);
        if (!landmark.isEmpty()) formattedParts.add("Near " + landmark);
        String composedLine = formattedParts.isEmpty() ? addressLine : String.join(", ", formattedParts);

        StringBuilder fullFormatted = new StringBuilder(composedLine);
        if (!city.isEmpty()) {
            if (fullFormatted.length() > 0) fullFormatted.append(", ");
            fullFormatted.append(city);
        }
        if (!state.isEmpty()) {
            if (fullFormatted.length() > 0) fullFormatted.append(", ");
            fullFormatted.append(state);
        }
        if (!pincode.isEmpty()) {
            if (fullFormatted.length() > 0) fullFormatted.append(" - ");
            fullFormatted.append(pincode);
        }

        addr.put("fullName", fullName);
        addr.put("phone", phone);
        addr.put("houseNo", houseNo);
        addr.put("streetArea", streetArea);
        addr.put("landmark", landmark);
        addr.put("city", city);
        addr.put("state", state);
        addr.put("pincode", pincode);
        addr.put("addressLine", composedLine);
        addr.put("address_line", composedLine);
        addr.put("formattedAddress", fullFormatted.toString());
        addr.put("isPrimary", row.get("is_primary"));
        addr.put("isDefault", row.get("is_default"));
        return addr;
    }

    @GetMapping("/{id}/address")
    public ResponseEntity<Map<String, Object>> getPrimaryAddress(@PathVariable("id") int userId) {
        ensureAddressSchema();
        Map<String, Object> response = new HashMap<>();
        User user = userDao.getUserById(userId);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        String sql = "SELECT * FROM address WHERE user_id = ? ORDER BY is_primary DESC, is_default DESC, id DESC LIMIT 1";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, userId);
        response.put("success", true);
        if (rows.isEmpty()) {
            response.put("hasAddress", false);
            response.put("address", null);
        } else {
            response.put("hasAddress", true);
            response.put("address", formatAddressRow(rows.get(0), user));
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/addresses")
    public ResponseEntity<?> getUserAddresses(@PathVariable("id") int userId) {
        ensureAddressSchema();
        User user = userDao.getUserById(userId);
        String sql = "SELECT * FROM address WHERE user_id = ? ORDER BY is_primary DESC, is_default DESC, id DESC";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, userId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> enriched = new HashMap<>(row);
            enriched.putAll(formatAddressRow(row, user));
            result.add(enriched);
        }
        return ResponseEntity.ok(result);
    }

    @PutMapping({"/{id}/address", "/{id}/addresses/{addressId}"})
    public ResponseEntity<Map<String, Object>> saveOrUpdateAddress(
            @PathVariable("id") int userId,
            @PathVariable(value = "addressId", required = false) Integer addressId,
            @RequestHeader(value = "X-User-Id", required = false) String requesterHeader,
            @RequestBody(required = false) Map<String, Object> body) {
        ensureAddressSchema();
        Map<String, Object> response = new HashMap<>();

        if (body == null || body.isEmpty()) {
            response.put("success", false);
            response.put("message", "Address details are required.");
            return ResponseEntity.badRequest().body(response);
        }

        // Strict customer ownership check: only the currently logged-in customer can edit their own address
        Integer requesterId = parseRequesterUserId(requesterHeader, body);
        if (requesterId == null || requesterId != userId) {
            response.put("success", false);
            response.put("message", "Unauthorized: you can only edit your own saved address.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        User user = userDao.getUserById(userId);
        if (user == null) {
            response.put("success", false);
            response.put("message", "Customer account not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        String fullName = strVal(body.get("fullName"));
        String phone = strVal(body.get("phone"));
        String houseNo = strVal(body.get("houseNo"));
        String streetArea = strVal(body.get("streetArea"));
        String landmark = strVal(body.get("landmark"));
        String city = strVal(body.get("city"));
        String state = strVal(body.get("state"));
        String pincode = strVal(body.get("pincode"));
        String title = strVal(body.get("title"));
        if (title.isEmpty()) {
            title = "Home (Primary)";
        }

        if (fullName.isEmpty()) {
            response.put("success", false);
            response.put("message", "Full Name is required.");
            return ResponseEntity.badRequest().body(response);
        }
        String phoneError = validateMobileNumber(phone);
        if (phoneError != null) {
            response.put("success", false);
            response.put("message", phoneError);
            return ResponseEntity.badRequest().body(response);
        }
        if (houseNo.isEmpty()) {
            response.put("success", false);
            response.put("message", "House/Flat Number is required.");
            return ResponseEntity.badRequest().body(response);
        }
        if (streetArea.isEmpty()) {
            response.put("success", false);
            response.put("message", "Street/Area is required.");
            return ResponseEntity.badRequest().body(response);
        }
        if (city.isEmpty()) {
            response.put("success", false);
            response.put("message", "City is required.");
            return ResponseEntity.badRequest().body(response);
        }
        if (state.isEmpty()) {
            response.put("success", false);
            response.put("message", "State is required.");
            return ResponseEntity.badRequest().body(response);
        }
        if (!PINCODE_PATTERN.matcher(pincode).matches()) {
            response.put("success", false);
            response.put("message", "PIN Code must be exactly 6 digits (0-9 only).");
            return ResponseEntity.badRequest().body(response);
        }

        StringBuilder addressLineBuilder = new StringBuilder();
        addressLineBuilder.append(houseNo).append(", ").append(streetArea);
        if (!landmark.isEmpty()) {
            addressLineBuilder.append(", Near ").append(landmark);
        }
        String addressLine = addressLineBuilder.toString();

        Integer targetAddressId = addressId;
        if (targetAddressId == null && body.get("id") != null) {
            try {
                targetAddressId = Integer.valueOf(body.get("id").toString().trim());
            } catch (NumberFormatException ignored) {}
        }

        if (targetAddressId != null) {
            // Verify this specific address belongs to this user
            List<Map<String, Object>> ownerCheck = jdbcTemplate.queryForList(
                "SELECT id, user_id FROM address WHERE id = ? LIMIT 1", targetAddressId
            );
            if (ownerCheck.isEmpty()) {
                response.put("success", false);
                response.put("message", "Saved address record not found.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            int ownerId = ((Number) ownerCheck.get(0).get("user_id")).intValue();
            if (ownerId != userId) {
                response.put("success", false);
                response.put("message", "Unauthorized: you cannot edit another customer's address.");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }
        } else {
            // Reuse existing primary/latest address row to avoid duplicate address records
            List<Map<String, Object>> existingRows = jdbcTemplate.queryForList(
                "SELECT id FROM address WHERE user_id = ? ORDER BY is_primary DESC, is_default DESC, id ASC LIMIT 1",
                userId
            );
            if (!existingRows.isEmpty()) {
                targetAddressId = ((Number) existingRows.get(0).get("id")).intValue();
            }
        }

        if (targetAddressId != null) {
            jdbcTemplate.update(
                "UPDATE address SET title = ?, full_name = ?, phone = ?, house_no = ?, street_area = ?, landmark = ?, " +
                "address_line = ?, city = ?, state = ?, pincode = ?, is_primary = 1, is_default = 1 " +
                "WHERE id = ? AND user_id = ?",
                title, fullName, phone, houseNo, streetArea, landmark.isEmpty() ? null : landmark,
                addressLine, city, state, pincode, targetAddressId, userId
            );
        } else {
            org.springframework.jdbc.support.KeyHolder keyHolder = new org.springframework.jdbc.support.GeneratedKeyHolder();
            String finalTitle = title;
            String finalLandmark = landmark.isEmpty() ? null : landmark;
            jdbcTemplate.update(connection -> {
                java.sql.PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO address (user_id, title, full_name, phone, house_no, street_area, landmark, address_line, city, state, pincode, is_primary, is_default) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, 1)",
                    java.sql.Statement.RETURN_GENERATED_KEYS
                );
                ps.setInt(1, userId);
                ps.setString(2, finalTitle);
                ps.setString(3, fullName);
                ps.setString(4, phone);
                ps.setString(5, houseNo);
                ps.setString(6, streetArea);
                ps.setString(7, finalLandmark);
                ps.setString(8, addressLine);
                ps.setString(9, city);
                ps.setString(10, state);
                ps.setString(11, pincode);
                return ps;
            }, keyHolder);
            if (keyHolder.getKey() != null) {
                targetAddressId = keyHolder.getKey().intValue();
                try {
                    jdbcTemplate.update("UPDATE address SET address_id = ? WHERE id = ? AND address_id IS NULL", targetAddressId, targetAddressId);
                } catch (Exception ignored) {}
            }
        }

        List<Map<String, Object>> savedRows = jdbcTemplate.queryForList(
            "SELECT * FROM address WHERE id = ? AND user_id = ? LIMIT 1", targetAddressId, userId
        );
        Map<String, Object> savedAddress = savedRows.isEmpty() ? null : formatAddressRow(savedRows.get(0), user);

        response.put("success", true);
        response.put("message", "Address updated successfully!");
        response.put("address", savedAddress);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/addresses")
    public ResponseEntity<?> addAddress(
            @PathVariable("id") int userId,
            @RequestHeader(value = "X-User-Id", required = false) String requesterHeader,
            @RequestBody Map<String, Object> body) {
        ensureAddressSchema();
        Integer requesterId = parseRequesterUserId(requesterHeader, body);
        if (requesterId != null && requesterId != userId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Unauthorized: you can only manage your own addresses."));
        }
        String title = (String) body.getOrDefault("title", "Home");
        String addressLine = (String) body.get("addressLine");
        String city = (String) body.getOrDefault("city", "Mumbai");
        String pincode = (String) body.getOrDefault("pincode", "400001");
        boolean isDefault = body.get("isDefault") != null && Boolean.parseBoolean(body.get("isDefault").toString());

        if (addressLine == null || addressLine.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Address line is required"));
        }

        if (isDefault) {
            jdbcTemplate.update("UPDATE address SET is_default = 0, is_primary = 0 WHERE user_id = ?", userId);
        }

        String sql = "INSERT INTO address (user_id, title, address_line, city, pincode, is_default, is_primary) VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, userId, title, addressLine, city, pincode, isDefault, isDefault);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("success", true, "message", "Address saved successfully!"));
    }

    // =========================================================================
    // FORGOT PASSWORD FLOW (LOCAL DEV / DEMO MODE — NO EMAIL DEPENDENCY)
    // =========================================================================
    private static class ResetRequest {
        final String code;
        final long expiryTime;
        int attempts;

        ResetRequest(String code, long expiryTime) {
            this.code = code;
            this.expiryTime = expiryTime;
            this.attempts = 0;
        }
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, ResetRequest> resetCodes = new java.util.concurrent.ConcurrentHashMap<>();

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        String email = payload.get("email");

        if (email == null || email.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Please enter your registered email address.");
            return ResponseEntity.badRequest().body(response);
        }

        String normalizedEmail = email.trim().toLowerCase();
        User user = userDao.getUserByEmail(normalizedEmail);
        if (user == null) {
            response.put("success", false);
            response.put("message", "No account found with this email address. Please verify or create an account.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Generate a 6-digit verification code
        String code = String.format("%06d", new java.security.SecureRandom().nextInt(1000000));
        long expiryTime = System.currentTimeMillis() + (10 * 60 * 1000); // 10 minutes
        resetCodes.put(normalizedEmail, new ResetRequest(code, expiryTime));

        // Development/Demo console output
        System.out.println("=================================================================");
        System.out.println("[DEV DEMO] PASSWORD RESET REQUEST FOR: " + normalizedEmail);
        System.out.println("[DEV DEMO] VERIFICATION CODE: " + code);
        System.out.println("[DEV DEMO] EXPIRES IN: 10 MINUTES");
        System.out.println("=================================================================");

        response.put("success", true);
        response.put("message", "Reset code generated successfully.");
        response.put("devMode", true);
        response.put("demoCode", code); // Clearly provided for college demo & local testing interface
        response.put("expiresInMinutes", 10);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-reset-code")
    public ResponseEntity<Map<String, Object>> verifyResetCode(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        String email = payload.get("email");
        String code = payload.get("code");

        if (email == null || email.trim().isEmpty() || code == null || code.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Email and verification code are required.");
            return ResponseEntity.badRequest().body(response);
        }

        String normalizedEmail = email.trim().toLowerCase();
        ResetRequest req = resetCodes.get(normalizedEmail);

        if (req == null || System.currentTimeMillis() > req.expiryTime) {
            resetCodes.remove(normalizedEmail);
            response.put("success", false);
            response.put("message", "Verification code has expired or was not requested. Please request a new code.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        req.attempts++;
        if (req.attempts > 5) {
            resetCodes.remove(normalizedEmail);
            response.put("success", false);
            response.put("message", "Too many invalid attempts. For security, please request a new reset code.");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
        }

        if (!req.code.equals(code.trim())) {
            response.put("success", false);
            response.put("message", "Invalid verification code. Please check and try again (" + (5 - req.attempts) + " attempts remaining).");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        response.put("success", true);
        response.put("message", "Verification code confirmed! Please enter your new password.");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        String email = payload.get("email");
        String code = payload.get("code");
        String newPassword = payload.get("newPassword");

        if (email == null || email.trim().isEmpty() || code == null || code.trim().isEmpty() || newPassword == null || newPassword.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Email, verification code, and new password are required.");
            return ResponseEntity.badRequest().body(response);
        }

        String resetPassError = validatePasswordStrength(newPassword);
        if (resetPassError != null) {
            response.put("success", false);
            response.put("message", resetPassError);
            return ResponseEntity.badRequest().body(response);
        }

        String normalizedEmail = email.trim().toLowerCase();
        ResetRequest req = resetCodes.get(normalizedEmail);

        if (req == null || System.currentTimeMillis() > req.expiryTime) {
            resetCodes.remove(normalizedEmail);
            response.put("success", false);
            response.put("message", "Reset session has expired. Please request a new code.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (!req.code.equals(code.trim())) {
            response.put("success", false);
            response.put("message", "Invalid verification code.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        User user = userDao.getUserByEmail(normalizedEmail);
        if (user == null) {
            response.put("success", false);
            response.put("message", "Account not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Securely hash and update password using BCrypt via UserDao
        int rows = userDao.updatePassword(user.getId(), newPassword.trim());
        resetCodes.remove(normalizedEmail); // Invalidate code after successful reset

        if (rows > 0) {
            response.put("success", true);
            response.put("message", "Password has been updated successfully! You can now sign in with your new password.");
            return ResponseEntity.ok(response);
        }

        response.put("success", false);
        response.put("message", "Failed to update password. Please try again.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}

