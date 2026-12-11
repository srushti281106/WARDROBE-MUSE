package com.example.demo.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private Integer id;
    private String orderId;
    private Integer userId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String deliveryAddress;
    private String paymentMethod;
    private String paymentStatus;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal deliveryCharges;
    private String promoCode;
    private BigDecimal totalAmount;
    private String upiTransactionId;
    private String paymentScreenshotPath;
    private Timestamp paymentSubmittedAt;
    private Timestamp paymentVerifiedAt;
    private Integer paymentVerifiedBy;
    private String paymentRejectionReason;
    private String invoiceNumber;
    private Integer cashCollectedBy;
    private Timestamp cashCollectedAt;
    private String deliveryType;
    private Integer estimatedMinutes;
    private String status;
    private Integer statusCode;
    private Integer storeId;
    private Integer partnerId;
    private Timestamp createdAt;

    private List<OrderItem> items = new ArrayList<>();
    private LocalStore store;
    private DeliveryPartner partner;
    private List<OrderTracking> trackingHistory = new ArrayList<>();
    private PaymentTransaction payment;

    public Order() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) { this.discount = discount; }

    public BigDecimal getDeliveryCharges() { return deliveryCharges; }
    public void setDeliveryCharges(BigDecimal deliveryCharges) { this.deliveryCharges = deliveryCharges; }

    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getUpiTransactionId() { return upiTransactionId; }
    public void setUpiTransactionId(String upiTransactionId) { this.upiTransactionId = upiTransactionId; }

    public String getPaymentScreenshotPath() { return paymentScreenshotPath; }
    public void setPaymentScreenshotPath(String paymentScreenshotPath) { this.paymentScreenshotPath = paymentScreenshotPath; }

    public Timestamp getPaymentSubmittedAt() { return paymentSubmittedAt; }
    public void setPaymentSubmittedAt(Timestamp paymentSubmittedAt) { this.paymentSubmittedAt = paymentSubmittedAt; }

    public Timestamp getPaymentVerifiedAt() { return paymentVerifiedAt; }
    public void setPaymentVerifiedAt(Timestamp paymentVerifiedAt) { this.paymentVerifiedAt = paymentVerifiedAt; }

    public Integer getPaymentVerifiedBy() { return paymentVerifiedBy; }
    public void setPaymentVerifiedBy(Integer paymentVerifiedBy) { this.paymentVerifiedBy = paymentVerifiedBy; }

    public String getPaymentRejectionReason() { return paymentRejectionReason; }
    public void setPaymentRejectionReason(String paymentRejectionReason) { this.paymentRejectionReason = paymentRejectionReason; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public Integer getCashCollectedBy() { return cashCollectedBy; }
    public void setCashCollectedBy(Integer cashCollectedBy) { this.cashCollectedBy = cashCollectedBy; }

    public Timestamp getCashCollectedAt() { return cashCollectedAt; }
    public void setCashCollectedAt(Timestamp cashCollectedAt) { this.cashCollectedAt = cashCollectedAt; }

    public String getStoreName() { return store != null ? store.getName() : null; }
    public String getPartnerName() { return partner != null ? partner.getName() : null; }
    public String getShippingAddress() { return deliveryAddress; }

    public String getDeliveryType() { return deliveryType; }
    public void setDeliveryType(String deliveryType) { this.deliveryType = deliveryType; }

    public Integer getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(Integer estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getStatusCode() { return statusCode; }
    public void setStatusCode(Integer statusCode) { this.statusCode = statusCode; }

    public Integer getStoreId() { return storeId; }
    public void setStoreId(Integer storeId) { this.storeId = storeId; }

    public Integer getPartnerId() { return partnerId; }
    public void setPartnerId(Integer partnerId) { this.partnerId = partnerId; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public LocalStore getStore() { return store; }
    public void setStore(LocalStore store) { this.store = store; }

    public DeliveryPartner getPartner() { return partner; }
    public void setPartner(DeliveryPartner partner) { this.partner = partner; }

    public List<OrderTracking> getTrackingHistory() { return trackingHistory; }
    public void setTrackingHistory(List<OrderTracking> trackingHistory) { this.trackingHistory = trackingHistory; }

    public PaymentTransaction getPayment() { return payment; }
    public void setPayment(PaymentTransaction payment) { this.payment = payment; }
}
