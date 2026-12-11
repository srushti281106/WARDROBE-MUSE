package com.example.demo.service;

import com.example.demo.dao.CartDao;
import com.example.demo.dao.InvoiceDao;
import com.example.demo.dao.OfferDao;
import com.example.demo.dao.OrderDao;
import com.example.demo.dao.PaymentDao;
import com.example.demo.dao.ProductDao;
import com.example.demo.model.Invoice;
import com.example.demo.model.Offer;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.PaymentTransaction;
import com.example.demo.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    public static final BigDecimal FREE_DELIVERY_THRESHOLD = new BigDecimal("999.00");
    public static final BigDecimal STANDARD_DELIVERY_FEE = new BigDecimal("50.00");
    public static final List<String> DEMO_UPI_APPS = List.of("Google Pay", "PhonePe", "Paytm", "BHIM");

    private final ProductDao productDao;
    private final OfferDao offerDao;
    private final OrderDao orderDao;
    private final PaymentDao paymentDao;
    private final InvoiceDao invoiceDao;
    private final CartDao cartDao;

    public PaymentService(ProductDao productDao, OfferDao offerDao, OrderDao orderDao,
            PaymentDao paymentDao, InvoiceDao invoiceDao, CartDao cartDao) {
        this.productDao = productDao;
        this.offerDao = offerDao;
        this.orderDao = orderDao;
        this.paymentDao = paymentDao;
        this.invoiceDao = invoiceDao;
        this.cartDao = cartDao;
    }

    public String getCurrency() {
        return "INR";
    }

    public static class PricingResult {
        public List<OrderItem> validatedItems = new ArrayList<>();
        public BigDecimal subtotal = BigDecimal.ZERO;
        public BigDecimal productSavings = BigDecimal.ZERO;
        public BigDecimal discount = BigDecimal.ZERO;
        public BigDecimal deliveryCharges = BigDecimal.ZERO;
        public BigDecimal totalAmount = BigDecimal.ZERO;
        public String appliedPromoCode = null;
        public Integer appliedOfferId = null;
    }

    /**
     * Recalculates item totals, subtotal, coupon discount, delivery charges, and
     * final payable amount
     * strictly from database product prices and valid coupon rules.
     */
    public PricingResult calculateTrustedPricing(List<Map<String, Object>> rawItems, String promoCode, Integer userId,
            Integer storeId) {
        if (rawItems == null || rawItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "Your shopping bag is empty. Add at least one item before placing an order.");
        }

        PricingResult result = new PricingResult();
        List<Integer> productIds = new ArrayList<>();
        List<Integer> categoryIds = new ArrayList<>();

        for (Map<String, Object> raw : rawItems) {
            Object pidObj = raw.get("productId") != null ? raw.get("productId") : raw.get("id");
            if (pidObj == null) {
                throw new IllegalArgumentException("Invalid cart item: missing product ID.");
            }
            int productId;
            if (pidObj instanceof Number num) {
                productId = num.intValue();
            } else {
                try {
                    productId = Integer.parseInt(pidObj.toString().trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid product ID: " + pidObj);
                }
            }

            int qty = 1;
            Object qtyObj = raw.get("qty") != null ? raw.get("qty") : raw.get("quantity");
            if (qtyObj != null) {
                if (qtyObj instanceof Number num) {
                    qty = num.intValue();
                } else {
                    try {
                        qty = Integer.parseInt(qtyObj.toString().trim());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Invalid quantity for product #" + productId);
                    }
                }
            }
            if (qty < 1 || qty > 50) {
                throw new IllegalArgumentException("Quantity must be between 1 and 50 for product #" + productId);
            }

            Product dbProduct = productDao.getProductById(productId);
            if (dbProduct == null || dbProduct.getPrice() == null) {
                throw new IllegalArgumentException("Product #" + productId + " does not exist in catalog.");
            }

            BigDecimal unitPrice = dbProduct.getPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);

            if (dbProduct.getOldPrice() != null && dbProduct.getOldPrice().compareTo(unitPrice) > 0) {
                BigDecimal lineSaving = dbProduct.getOldPrice().subtract(unitPrice)
                        .multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);
                result.productSavings = result.productSavings.add(lineSaving);
            }

            Object rawSizeObj = raw.get("size");
            String rawSize = rawSizeObj != null ? rawSizeObj.toString().trim() : "";
            Object rawColorObj = raw.get("color");
            String rawColor = rawColorObj != null ? rawColorObj.toString().trim() : "";

            OrderItem item = new OrderItem();
            item.setProductId(dbProduct.getId());
            item.setName(dbProduct.getName());
            item.setImage(dbProduct.getImage() != null ? dbProduct.getImage() : "images/gown.jpg");
            item.setSize(!rawSize.isEmpty() ? rawSize : "M");
            item.setColor(!rawColor.isEmpty()
                    ? rawColor
                    : (dbProduct.getColor() != null ? dbProduct.getColor() : "Classic"));
            item.setPrice(unitPrice);
            item.setQty(qty);
            item.setItemTotal(lineTotal);
            item.setStoreId(storeId != null && storeId > 0 ? storeId : 1);

            result.validatedItems.add(item);
            result.subtotal = result.subtotal.add(lineTotal);
            productIds.add(dbProduct.getId());
            if (dbProduct.getCategoryId() != null)
                categoryIds.add(dbProduct.getCategoryId());
        }

        result.subtotal = result.subtotal.setScale(2, RoundingMode.HALF_UP);

        String trimmedPromo = promoCode != null ? promoCode.trim().toUpperCase() : "";
        if (!trimmedPromo.isEmpty()) {
            boolean applied = false;
            try {
                Optional<Offer> dbOffer = offerDao.validateCoupon(
                        trimmedPromo,
                        userId != null ? userId : 1,
                        result.subtotal.doubleValue(),
                        productIds,
                        categoryIds,
                        storeId != null ? storeId : 1);
                if (dbOffer.isPresent()) {
                    Offer o = dbOffer.get();
                    BigDecimal disc;
                    if ("PERCENTAGE".equalsIgnoreCase(o.getDiscountType())
                            || "PERCENT".equalsIgnoreCase(o.getDiscountType())) {
                        disc = result.subtotal.multiply(BigDecimal.valueOf(o.getDiscountValue()))
                                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                    } else {
                        disc = BigDecimal.valueOf(o.getDiscountValue()).setScale(2, RoundingMode.HALF_UP);
                    }
                    Double maxDiscount = o.getMaxDiscountAmount();
                    if (maxDiscount != null && disc.doubleValue() > maxDiscount) {
                        disc = BigDecimal.valueOf(maxDiscount).setScale(2, RoundingMode.HALF_UP);
                    }
                    if (disc.compareTo(result.subtotal) > 0)
                        disc = result.subtotal;
                    result.discount = disc.setScale(2, RoundingMode.HALF_UP);
                    result.appliedPromoCode = trimmedPromo;
                    result.appliedOfferId = o.getOfferId();
                    applied = true;
                }
            } catch (DataAccessException e) {
                log.debug("Coupon lookup skipped for {}: {}", trimmedPromo, e.getMessage());
            }

            if (!applied) {
                if ("MUSE10".equalsIgnoreCase(trimmedPromo)) {
                    result.discount = result.subtotal.multiply(new BigDecimal("0.10")).setScale(2,
                            RoundingMode.HALF_UP);
                    result.appliedPromoCode = "MUSE10";
                } else {
                    throw new IllegalArgumentException("Invalid or expired coupon code: " + trimmedPromo);
                }
            }
        }

        result.deliveryCharges = result.subtotal.compareTo(FREE_DELIVERY_THRESHOLD) >= 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : STANDARD_DELIVERY_FEE.setScale(2, RoundingMode.HALF_UP);

        BigDecimal payable = result.subtotal.subtract(result.discount).add(result.deliveryCharges);
        if (payable.compareTo(BigDecimal.ZERO) < 0)
            payable = BigDecimal.ZERO;
        result.totalAmount = payable.setScale(2, RoundingMode.HALF_UP);

        return result;
    }

    public PricingResult calculateTrustedPricingFromOrderItems(List<OrderItem> orderItems, String promoCode,
            Integer userId, Integer storeId) {
        List<Map<String, Object>> raw = new ArrayList<>();
        if (orderItems != null) {
            for (OrderItem oi : orderItems) {
                Map<String, Object> m = new HashMap<>();
                Integer oiQty = oi.getQty();
                m.put("productId", oi.getProductId());
                m.put("qty", oiQty != null ? oiQty : 1);
                m.put("size", oi.getSize());
                m.put("color", oi.getColor());
                raw.add(m);
            }
        }
        return calculateTrustedPricing(raw, promoCode, userId, storeId);
    }

    public String generateUniqueOrderId() {
        for (int attempt = 0; attempt < 10; attempt++) {
            int rand = 100000 + ThreadLocalRandom.current().nextInt(900000);
            String candidate = "WM-2026-" + rand;
            if (orderDao.getOrderByOrderId(candidate) == null) {
                return candidate;
            }
        }
        return "WM-2026-" + (System.currentTimeMillis() % 1000000L);
    }

    private String normalizeUpiApp(String rawApp) {
        if (rawApp == null || rawApp.isBlank())
            return "Google Pay";
        for (String allowed : DEMO_UPI_APPS) {
            if (allowed.equalsIgnoreCase(rawApp.trim()))
                return allowed;
        }
        String lower = rawApp.trim().toLowerCase();
        if (lower.contains("gpay") || lower.contains("google"))
            return "Google Pay";
        if (lower.contains("phone"))
            return "PhonePe";
        if (lower.contains("paytm"))
            return "Paytm";
        if (lower.contains("bhim"))
            return "BHIM";
        return "Google Pay";
    }

    /**
     * Simulated Demo UPI Payment:
     * - Recalculates exact totals from DB product prices & coupons.
     * - Saves order in MySQL with paymentStatus = PAID_DEMO (clearly identifiable
     * demo status; no real bank transfer).
     * - Generates and stores the invoice immediately.
     */
    @Transactional
    public Map<String, Object> createUpiDemoOrder(Order orderReq, List<Map<String, Object>> rawItems, String promoCode,
            String rawUpiApp) {
        PricingResult pricing = (rawItems != null && !rawItems.isEmpty())
                ? calculateTrustedPricing(rawItems, promoCode, orderReq.getUserId(), orderReq.getStoreId())
                : calculateTrustedPricingFromOrderItems(orderReq.getItems(), promoCode, orderReq.getUserId(),
                        orderReq.getStoreId());

        String orderId = (orderReq.getOrderId() != null && !orderReq.getOrderId().isBlank())
                ? orderReq.getOrderId().trim()
                : generateUniqueOrderId();

        Order existing = orderDao.getOrderByOrderId(orderId);
        if (existing != null) {
            Invoice existingInv = invoiceDao.createOrGetInvoiceForOrder(existing);
            Map<String, Object> existingResult = new HashMap<>();
            existingResult.put("order", existing);
            existingResult.put("invoice", existingInv);
            return existingResult;
        }

        String upiApp = normalizeUpiApp(rawUpiApp);

        orderReq.setOrderId(orderId);
        orderReq.setItems(pricing.validatedItems);
        orderReq.setSubtotal(pricing.subtotal);
        orderReq.setDiscount(pricing.discount);
        orderReq.setDeliveryCharges(pricing.deliveryCharges);
        orderReq.setPromoCode(pricing.appliedPromoCode);
        orderReq.setTotalAmount(pricing.totalAmount);

        orderReq.setPaymentMethod("UPI (" + upiApp + " - Demo)");
        orderReq.setPaymentStatus("PAID_DEMO");
        orderReq.setStatus("Order Confirmed");
        orderReq.setStatusCode(3);

        Order created = orderDao.createOrder(orderReq);

        PaymentTransaction pt = new PaymentTransaction();
        pt.setPaymentId("demo_upi_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        pt.setOrderId(created.getOrderId());
        pt.setUserId(created.getUserId());
        pt.setPaymentMethod("UPI (" + upiApp + " - Demo)");
        pt.setAmount(created.getTotalAmount());
        pt.setCurrency(getCurrency());
        pt.setStatus("PAID_DEMO");
        pt.setErrorDescription("Demo Payment – No real money transferred (" + upiApp + ")");
        paymentDao.createPayment(pt);

        Invoice invoice = invoiceDao.createOrGetInvoiceForOrder(created);
        if (invoice != null && invoice.getInvoiceNumber() != null) {
            orderDao.updateInvoiceNumber(created.getOrderId(), invoice.getInvoiceNumber());
        }

        Integer createdUserId = created.getUserId();
        Integer appliedOfferId = pricing.appliedOfferId;
        if (appliedOfferId != null && createdUserId != null) {
            try {
                offerDao.recordUsage(appliedOfferId, created.getOrderId(), createdUserId,
                        pricing.discount.doubleValue());
            } catch (DataAccessException e) {
                log.debug("Coupon usage recording skipped for order {}: {}", created.getOrderId(), e.getMessage());
            }
        }

        if (createdUserId != null) {
            try {
                cartDao.clearCart(createdUserId);
            } catch (DataAccessException e) {
                log.debug("Cart clear skipped for user {}: {}", createdUserId, e.getMessage());
            }
        }

        Order finalOrder = orderDao.getOrderByOrderId(created.getOrderId());
        Map<String, Object> result = new HashMap<>();
        result.put("order", finalOrder);
        result.put("invoice", invoice);
        return result;
    }

    /**
     * Cash on Delivery Order:
     * - Recalculates exact totals from DB product prices & coupons.
     * - Always starts with paymentStatus = PENDING (NEVER auto-marked paid).
     */
    @Transactional
    public Order createCodOrder(Order orderReq, List<Map<String, Object>> rawItems, String promoCode) {
        PricingResult pricing = (rawItems != null && !rawItems.isEmpty())
                ? calculateTrustedPricing(rawItems, promoCode, orderReq.getUserId(), orderReq.getStoreId())
                : calculateTrustedPricingFromOrderItems(orderReq.getItems(), promoCode, orderReq.getUserId(),
                        orderReq.getStoreId());

        String orderId = (orderReq.getOrderId() != null && !orderReq.getOrderId().isBlank())
                ? orderReq.getOrderId().trim()
                : generateUniqueOrderId();

        Order existing = orderDao.getOrderByOrderId(orderId);
        if (existing != null) {
            return existing;
        }

        orderReq.setOrderId(orderId);
        orderReq.setItems(pricing.validatedItems);
        orderReq.setSubtotal(pricing.subtotal);
        orderReq.setDiscount(pricing.discount);
        orderReq.setDeliveryCharges(pricing.deliveryCharges);
        orderReq.setPromoCode(pricing.appliedPromoCode);
        orderReq.setTotalAmount(pricing.totalAmount);

        orderReq.setPaymentMethod("COD");
        orderReq.setPaymentStatus("PENDING");
        orderReq.setStatus("Order Confirmed");
        orderReq.setStatusCode(3);

        Order created = orderDao.createOrder(orderReq);

        PaymentTransaction pt = new PaymentTransaction();
        pt.setPaymentId("pay_cod_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        pt.setOrderId(created.getOrderId());
        pt.setUserId(created.getUserId());
        pt.setPaymentMethod("COD");
        pt.setAmount(created.getTotalAmount());
        pt.setCurrency(getCurrency());
        pt.setStatus("PENDING");
        pt.setErrorDescription("Cash on Delivery order placed — awaiting cash collection on delivery");
        paymentDao.createPayment(pt);

        Invoice codInvoice = invoiceDao.createOrGetInvoiceForOrder(created);
        if (codInvoice != null && codInvoice.getInvoiceNumber() != null) {
            orderDao.updateInvoiceNumber(created.getOrderId(), codInvoice.getInvoiceNumber());
        }

        Integer createdUserId = created.getUserId();
        Integer appliedOfferId = pricing.appliedOfferId;
        if (appliedOfferId != null && createdUserId != null) {
            try {
                offerDao.recordUsage(appliedOfferId, created.getOrderId(), createdUserId,
                        pricing.discount.doubleValue());
            } catch (DataAccessException e) {
                log.debug("Coupon usage recording skipped for order {}: {}", created.getOrderId(), e.getMessage());
            }
        }

        if (createdUserId != null) {
            try {
                cartDao.clearCart(createdUserId);
            } catch (DataAccessException e) {
                log.debug("Cart clear skipped for user {}: {}", createdUserId, e.getMessage());
            }
        }

        return orderDao.getOrderByOrderId(created.getOrderId());
    }

    /**
     * Marks a COD order as PAID once cash is collected by an authorized Admin or
     * assigned Delivery Partner.
     */
    @Transactional
    public Map<String, Object> confirmCodCashCollection(String orderId, int collectorUserId, String collectorRole,
            String note) {
        Order order = orderDao.getOrderByOrderId(orderId);
        if (order == null) {
            throw new NoSuchElementException("Order not found: " + orderId);
        }

        String method = order.getPaymentMethod() != null ? order.getPaymentMethod().toUpperCase() : "";
        if (!method.contains("COD")) {
            throw new IllegalArgumentException(
                    "Cash collection confirmation is only permitted for Cash on Delivery (COD) orders.");
        }

        String currentStatus = order.getPaymentStatus() != null ? order.getPaymentStatus().toUpperCase() : "";
        if ("PAID".equals(currentStatus)) {
            Invoice inv = invoiceDao.createOrGetInvoiceForOrder(order);
            Map<String, Object> alreadyResult = new HashMap<>();
            alreadyResult.put("order", order);
            alreadyResult.put("invoice", inv);
            alreadyResult.put("alreadyPaid", true);
            return alreadyResult;
        }

        String auditNote = (note != null && !note.trim().isEmpty())
                ? note.trim()
                : ("COD cash collected by " + collectorRole + " (User #" + collectorUserId + ")");

        orderDao.markCodCashCollected(order.getOrderId(), collectorUserId, collectorRole, null, auditNote);
        int updatedPay = paymentDao.markOrderPaymentVerified(order.getOrderId(), collectorUserId, auditNote);
        if (updatedPay == 0) {
            PaymentTransaction pt = new PaymentTransaction();
            pt.setPaymentId("pay_cod_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
            pt.setOrderId(order.getOrderId());
            pt.setUserId(order.getUserId());
            pt.setPaymentMethod("COD");
            pt.setAmount(order.getTotalAmount());
            pt.setCurrency(getCurrency());
            pt.setStatus("PAID");
            pt.setVerifiedBy(collectorUserId);
            pt.setVerificationNote(auditNote);
            pt.setErrorDescription(auditNote);
            paymentDao.createPayment(pt);
        }

        Order updated = orderDao.getOrderByOrderId(order.getOrderId());
        Invoice paidInvoice = invoiceDao.createOrGetInvoiceForOrder(updated);
        if (paidInvoice != null && paidInvoice.getInvoiceNumber() != null) {
            orderDao.updateInvoiceNumber(updated.getOrderId(), paidInvoice.getInvoiceNumber());
            updated.setInvoiceNumber(paidInvoice.getInvoiceNumber());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("order", updated);
        result.put("invoice", paidInvoice);
        result.put("alreadyPaid", false);
        return result;
    }

    public boolean canAccessInvoice(Order order) {
        if (order == null)
            return false;
        String payStatus = order.getPaymentStatus() != null ? order.getPaymentStatus().toUpperCase() : "PENDING";
        String method = order.getPaymentMethod() != null ? order.getPaymentMethod().toUpperCase() : "COD";
        if ("PAID".equals(payStatus) || "PAID_DEMO".equals(payStatus))
            return true;
        return method.contains("COD") && "PENDING".equals(payStatus);
    }
}
