package com.example.demo.controller;

import com.example.demo.dao.OrderDao;
import com.example.demo.dao.PaymentDao;
import com.example.demo.dao.StoreDao;
import com.example.demo.dao.UserDao;
import com.example.demo.model.DeliveryPartner;
import com.example.demo.model.Invoice;
import com.example.demo.model.Order;
import com.example.demo.model.PaymentTransaction;
import com.example.demo.model.User;
import com.example.demo.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderDao orderDao;
    private final PaymentDao paymentDao;
    private final UserDao userDao;
    private final StoreDao storeDao;

    public PaymentController(PaymentService paymentService, OrderDao orderDao, PaymentDao paymentDao,
            UserDao userDao, StoreDao storeDao) {
        this.paymentService = paymentService;
        this.orderDao = orderDao;
        this.paymentDao = paymentDao;
        this.userDao = userDao;
        this.storeDao = storeDao;
    }

    private boolean isAdmin(Integer userId) {
        if (userId == null) {
            return false;
        }
        User user = userDao.getUserById(userId);
        return user != null && "admin".equalsIgnoreCase(user.getRole());
    }

    private String getTrimmedOrNull(Map<String, Object> map, String key) {
        if (map == null || key == null) {
            return null;
        }
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        String result = value.toString().trim();
        return result.isEmpty() ? null : result;
    }

    private Integer parseIntegerOrNull(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.valueOf(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseIntOrDefault(Object value, int fallback) {
        Integer parsed = parseIntegerOrNull(value);
        return parsed != null ? parsed : fallback;
    }

    private Order buildOrderFromPayload(Map<String, Object> map) {
        Order order = new Order();
        String orderId = getTrimmedOrNull(map, "orderId");
        if (orderId != null) {
            order.setOrderId(orderId);
        }
        order.setUserId(parseIntOrDefault(map.get("userId"), 1));

        String customerName = getTrimmedOrNull(map, "customerName");
        order.setCustomerName(customerName != null ? customerName : "");

        String customerEmail = getTrimmedOrNull(map, "customerEmail");
        order.setCustomerEmail(customerEmail != null ? customerEmail : "customer@wardrobemuse.com");

        String customerPhone = getTrimmedOrNull(map, "customerPhone");
        order.setCustomerPhone(customerPhone != null ? customerPhone : "");

        String deliveryAddress = getTrimmedOrNull(map, "deliveryAddress");
        order.setDeliveryAddress(deliveryAddress != null ? deliveryAddress : "");

        String deliveryType = getTrimmedOrNull(map, "deliveryType");
        order.setDeliveryType(deliveryType != null ? deliveryType : "Express (Target ≈20 Mins)");

        order.setEstimatedMinutes(parseIntOrDefault(map.get("estimatedMinutes"), 20));
        order.setStoreId(parseIntOrDefault(map.get("storeId"), 1));
        order.setPartnerId(parseIntOrDefault(map.get("partnerId"), 101));
        return order;
    }

    // 1. PUBLIC PAYMENT CONFIGURATION (DEMO UPI + COD)
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getPaymentConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("currency", paymentService.getCurrency());
        config.put("paymentMode", "DEMO");
        config.put("demoUpiEnabled", true);
        config.put("demoNotice", "Demo Payment – No real money will be transferred");
        config.put("supportedUpiApps", PaymentService.DEMO_UPI_APPS);
        config.put("supportedMethods", List.of("UPI_DEMO", "COD"));
        config.put("freeDeliveryThreshold", PaymentService.FREE_DELIVERY_THRESHOLD);
        config.put("standardDeliveryFee", PaymentService.STANDARD_DELIVERY_FEE);
        return ResponseEntity.ok(config);
    }

    // 2. PLACE DEMO UPI ORDER (BACKEND-CALCULATED TOTAL, PAYMENT STATUS = PAID_DEMO, GENERATES INVOICE)
    @PostMapping("/upi/demo-order")
    @SuppressWarnings("unchecked")
    public ResponseEntity<Map<String, Object>> createUpiDemoOrder(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Object rawItemsObj = request.get("items");
            List<Map<String, Object>> items = rawItemsObj instanceof List
                    ? (List<Map<String, Object>>) rawItemsObj
                    : null;
            String promoCode = Objects.toString(request.get("promoCode"), "");
            String upiApp = Objects.toString(request.get("upiApp"), "Google Pay");

            Order orderReq = buildOrderFromPayload(request);
            if (orderReq.getCustomerName() == null || orderReq.getCustomerName().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Customer name is required."));
            }
            if (orderReq.getCustomerPhone() == null || orderReq.getCustomerPhone().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Customer phone number is required."));
            }
            if (orderReq.getDeliveryAddress() == null || orderReq.getDeliveryAddress().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Delivery address is required."));
            }

            Map<String, Object> createdResult = paymentService.createUpiDemoOrder(orderReq, items, promoCode, upiApp);
            Order created = (Order) createdResult.get("order");
            if (created == null) {
                throw new IllegalStateException("Order creation did not return a valid order record.");
            }
            Invoice invoice = (Invoice) createdResult.get("invoice");

            response.put("success", true);
            response.put("demoPayment", true);
            response.put("order", created);
            response.put("invoice", invoice);
            response.put("orderId", created.getOrderId());
            response.put("invoiceNumber", invoice != null ? invoice.getInvoiceNumber() : created.getInvoiceNumber());
            response.put("subtotal", created.getSubtotal());
            response.put("discount", created.getDiscount());
            response.put("deliveryCharges", created.getDeliveryCharges());
            response.put("totalAmount", created.getTotalAmount());
            response.put("paymentMethod", created.getPaymentMethod());
            response.put("paymentStatus", created.getPaymentStatus());
            response.put("message", "Demo Payment Successful – No real money was transferred.");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", "Error processing demo payment: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 3. CONFIRM COD CASH COLLECTION (AUTHORIZED ADMIN OR ASSIGNED DELIVERY PARTNER ONLY; COD ORDERS ONLY)
    @PostMapping("/cod/confirm-collection/{orderId}")
    public ResponseEntity<Map<String, Object>> confirmCodCollection(
            @PathVariable("orderId") String orderId,
            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
            @RequestHeader(value = "X-Partner-Id", required = false) Integer partnerHeaderId,
            @RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Integer effectiveAdminId = adminId;
            Integer effectivePartnerId = partnerHeaderId;
            String note = null;
            if (body != null) {
                if (effectiveAdminId == null) {
                    effectiveAdminId = parseIntegerOrNull(body.get("adminId"));
                }
                if (effectivePartnerId == null) {
                    effectivePartnerId = parseIntegerOrNull(body.get("partnerId"));
                }
                if (effectivePartnerId == null) {
                    effectivePartnerId = parseIntegerOrNull(body.get("userId"));
                }
                note = getTrimmedOrNull(body, "note");
            }

            Order order = orderDao.getOrderByOrderId(orderId);
            if (order == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Order not found."));
            }

            String collectorRole = null;
            Integer collectorUserId = null;

            if (isAdmin(effectiveAdminId)) {
                collectorRole = "ADMIN";
                collectorUserId = effectiveAdminId;
            } else if (effectivePartnerId != null) {
                User partnerUser = userDao.getUserById(effectivePartnerId);
                if (partnerUser != null && ("delivery_partner".equalsIgnoreCase(partnerUser.getRole())
                        || "delivery".equalsIgnoreCase(partnerUser.getRole()))) {
                    DeliveryPartner dp = storeDao.getPartnerByUserId(effectivePartnerId);
                    if (dp == null) {
                        dp = storeDao.getPartnerById(effectivePartnerId);
                    }
                    if (dp != null && order.getPartnerId() != null && order.getPartnerId().equals(dp.getPartnerId())) {
                        collectorRole = "DELIVERY_PARTNER";
                        collectorUserId = effectivePartnerId;
                    }
                }
            }

            if (collectorRole == null || collectorUserId == null) {
                response.put("success", false);
                response.put("message",
                        "Access denied. Only an authorized Admin or the assigned Delivery Partner can confirm COD cash collection.");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            int verifiedCollectorId = collectorUserId;
            Map<String, Object> res = paymentService.confirmCodCashCollection(
                    orderId, verifiedCollectorId, collectorRole, note);
            response.put("success", true);
            response.put("message", "COD cash collection confirmed. Order marked PAID and invoice updated.");
            response.put("order", res.get("order"));
            response.put("invoice", res.get("invoice"));
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (NoSuchElementException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", "Error confirming COD collection: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 4. GET PAYMENT STATUS FOR ORDER (OWNER OR ADMIN)
    @GetMapping("/status/{orderId}")
    public ResponseEntity<?> getPaymentStatus(
            @PathVariable("orderId") String orderId,
            @RequestParam(value = "userId", required = false) Integer userId,
            @RequestHeader(value = "X-User-Id", required = false) Integer headerUserId,
            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId) {
        Order order = orderDao.getOrderByOrderId(orderId);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Order not found: " + orderId));
        }
        Integer effectiveUserId = userId != null ? userId : headerUserId;
        if (!isAdmin(adminId) && effectiveUserId != null && order.getUserId() != null
                && !effectiveUserId.equals(order.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Access denied."));
        }
        PaymentTransaction pt = paymentDao.getLatestPaymentForOrder(orderId);
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("orderId", order.getOrderId());
        res.put("paymentMethod", order.getPaymentMethod());
        res.put("paymentStatus", order.getPaymentStatus());
        res.put("invoiceNumber", order.getInvoiceNumber());
        res.put("payment", pt);
        return ResponseEntity.ok(res);
    }

    // 5. GET ALL PAYMENTS (ADMIN ONLY)
    @GetMapping("/all")
    public ResponseEntity<?> getAllPayments(
            @RequestHeader(value = "X-Admin-Id", required = false) Integer adminId,
            @RequestParam(value = "adminId", required = false) Integer paramAdminId) {
        Integer id = adminId != null ? adminId : paramAdminId;
        if (!isAdmin(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Access denied. Admin authorization required."));
        }
        List<PaymentTransaction> list = paymentDao.getAllPayments();
        Map<String, Object> kpis = paymentDao.getPaymentKPIs();
        return ResponseEntity.ok(Map.of("success", true, "payments", list, "kpis", kpis));
    }
}
