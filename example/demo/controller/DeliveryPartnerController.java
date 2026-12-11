package com.example.demo.controller;

import com.example.demo.dao.StoreDao;
import com.example.demo.dao.UserDao;
import com.example.demo.model.Delivery;
import com.example.demo.model.DeliveryPartner;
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
@RequestMapping("/api/delivery")
@CrossOrigin(origins = "*")
public class DeliveryPartnerController {

    private final UserDao userDao;
    private final StoreDao storeDao;
    private final JdbcTemplate jdbcTemplate;

    public DeliveryPartnerController(UserDao userDao, StoreDao storeDao, JdbcTemplate jdbcTemplate) {
        this.userDao = userDao;
        this.storeDao = storeDao;
        this.jdbcTemplate = jdbcTemplate;
    }

    private DeliveryPartner verifyPartner(Integer partnerUserId) {
        if (partnerUserId == null) return null;
        User user = userDao.getUserById(partnerUserId);
        if (user == null || (!"delivery_partner".equalsIgnoreCase(user.getRole()) && !"delivery".equalsIgnoreCase(user.getRole()))) {
            return null;
        }
        if (user.getStatus() != null && "Inactive".equalsIgnoreCase(user.getStatus())) {
            return null;
        }
        DeliveryPartner partner = storeDao.getPartnerByUserId(partnerUserId);
        if (partner == null) {
            partner = storeDao.getPartnerById(partnerUserId);
        }
        if (partner != null && partner.getStatus() != null && "Inactive".equalsIgnoreCase(partner.getStatus())) {
            return null;
        }
        return partner;
    }

    // 1. GET LOGGED-IN PARTNER PROFILE & ACTIVE DELIVERIES
    @GetMapping("/profile")
    public ResponseEntity<?> getPartnerProfile(@RequestHeader(value = "X-Partner-Id", required = false) Integer headerId,
                                              @RequestParam(value = "userId", required = false) Integer userId,
                                              @RequestParam(value = "partnerId", required = false) Integer paramId) {
        Integer effectiveId = userId != null ? userId : (paramId != null ? paramId : headerId);
        DeliveryPartner partner = verifyPartner(effectiveId);
        if (partner == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. Valid Delivery Partner authorization required."));
        }
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("partner", partner);
        return ResponseEntity.ok(resp);
    }

    // 2. GET ASSIGNED DELIVERIES FOR THIS PARTNER ONLY
    @GetMapping("/assignments")
    public ResponseEntity<?> getAssignedDeliveries(@RequestHeader(value = "X-Partner-Id", required = false) Integer headerId,
                                                  @RequestParam(value = "userId", required = false) Integer userId,
                                                  @RequestParam(value = "partnerId", required = false) Integer paramId) {
        Integer effectiveId = userId != null ? userId : (paramId != null ? paramId : headerId);
        DeliveryPartner partner = verifyPartner(effectiveId);
        if (partner == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. Valid Delivery Partner authorization required."));
        }
        List<Delivery> deliveries = storeDao.getDeliveriesByPartnerId(partner.getPartnerId());
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("assignments", deliveries);
        return ResponseEntity.ok(resp);
    }

    // 3. UPDATE DELIVERY STATUS (Permitted: "Accepted", "Out for Delivery", "Delivered")
    @PutMapping("/assignments/{deliveryId}/status")
    public ResponseEntity<?> updateDeliveryStatus(@PathVariable("deliveryId") int deliveryId,
                                                 @RequestHeader(value = "X-Partner-Id", required = false) Integer headerId,
                                                 @RequestParam(value = "userId", required = false) Integer userIdParam,
                                                 @RequestBody Map<String, Object> payload) {
        Integer userId = userIdParam != null ? userIdParam : headerId;
        if (userId == null && payload.containsKey("userId")) {
            try { userId = Integer.parseInt(payload.get("userId").toString()); } catch (Exception ignored) {}
        }
        if (userId == null && payload.containsKey("partnerId")) {
            try { userId = Integer.parseInt(payload.get("partnerId").toString()); } catch (Exception ignored) {}
        }

        DeliveryPartner partner = verifyPartner(userId);
        if (partner == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. Valid Delivery Partner authorization required."));
        }

        // Verify this delivery actually belongs to this partner
        Integer assignedPartnerId = null;
        try {
            assignedPartnerId = jdbcTemplate.queryForObject(
                "SELECT partner_id FROM delivery WHERE delivery_id = ?", Integer.class, deliveryId);
        } catch (Exception e) {
            try {
                assignedPartnerId = jdbcTemplate.queryForObject(
                    "SELECT partner_id FROM delivery WHERE order_id = ?", Integer.class, deliveryId);
            } catch (Exception ignored) {}
        }

        if (assignedPartnerId == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "Delivery record not found"));
        }

        if (!assignedPartnerId.equals(partner.getPartnerId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. You cannot modify deliveries assigned to another rider."));
        }

        String rawStatus = (String) payload.get("status");
        if (rawStatus == null || rawStatus.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Status is required"));
        }

        String normalized = rawStatus.trim().toUpperCase();
        String validStatus;
        if (normalized.contains("DELIVERED")) {
            validStatus = "Delivered";
        } else if (normalized.contains("OUT")) {
            validStatus = "Out for Delivery";
        } else if (normalized.contains("PICK")) {
            validStatus = "Picked Up by Delivery Partner";
        } else if (normalized.contains("ACCEPT")) {
            validStatus = "Accepted";
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Invalid rider status transition. Permitted: 'Accepted', 'Picked Up by Delivery Partner', 'Out for Delivery', 'Delivered'."));
        }

        int rows = storeDao.updateDeliveryStatus(deliveryId, validStatus);
        if (rows > 0) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Delivery status updated to " + validStatus, "status", validStatus));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", "Delivery record not found"));
    }

    // 4. PARTNER DASHBOARD STATS
    @GetMapping("/stats")
    public ResponseEntity<?> getPartnerStats(@RequestHeader(value = "X-Partner-Id", required = false) Integer headerId,
                                            @RequestParam(value = "userId", required = false) Integer userId,
                                            @RequestParam(value = "partnerId", required = false) Integer paramId) {
        Integer effectiveId = userId != null ? userId : (paramId != null ? paramId : headerId);
        DeliveryPartner partner = verifyPartner(effectiveId);
        if (partner == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied. Valid Delivery Partner authorization required."));
        }

        int pid = partner.getPartnerId();
        Map<String, Object> stats = new HashMap<>();
        stats.put("partner", partner);
        stats.put("partnerName", partner.getName());
        stats.put("vehicleType", partner.getVehicleType());

        Integer activeDeliveries = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM delivery WHERE partner_id = ? AND LOWER(status) IN ('assigned', 'accepted', 'out for delivery')", Integer.class, pid);
        Integer completedToday = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM delivery WHERE partner_id = ? AND LOWER(status) = 'delivered'", Integer.class, pid);
        Integer totalAssigned = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM delivery WHERE partner_id = ?", Integer.class, pid);

        stats.put("totalAssigned", totalAssigned != null ? totalAssigned : 0);
        stats.put("activeRuns", activeDeliveries != null ? activeDeliveries : 0);
        stats.put("completedDeliveries", completedToday != null ? completedToday : 0);
        stats.put("rating", partner.getRating() != null ? partner.getRating() : new BigDecimal("4.9"));

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("stats", stats);
        return ResponseEntity.ok(resp);
    }
}
