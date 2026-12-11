package com.example.demo.model;

import java.time.LocalDateTime;
import java.util.List;

public class Offer {
    private int offerId;
    private String title;
    private String couponCode;
    private String description;
    private String discountType; // PERCENTAGE or FIXED
    private double discountValue;
    private double minOrderAmount;
    private Double maxDiscountAmount; // nullable
    private LocalDateTime startDate;
    private LocalDateTime expiryDate;
    private Integer usageLimit; // nullable
    private Integer perCustomerLimit; // nullable
    private List<Integer> applicableProducts; // nullable (JSON stored)
    private List<Integer> applicableCategories; // nullable
    private List<Integer> applicableBoutiques; // nullable
    private boolean newCustomerOnly;
    private boolean stackable;
    private boolean active;
    private Integer createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Getters and Setters
    public int getOfferId() { return offerId; }
    public void setOfferId(int offerId) { this.offerId = offerId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDiscountType() { return discountType; }
    public void setDiscountType(String discountType) { this.discountType = discountType; }
    public double getDiscountValue() { return discountValue; }
    public void setDiscountValue(double discountValue) { this.discountValue = discountValue; }
    public double getMinOrderAmount() { return minOrderAmount; }
    public void setMinOrderAmount(double minOrderAmount) { this.minOrderAmount = minOrderAmount; }
    public Double getMaxDiscountAmount() { return maxDiscountAmount; }
    public void setMaxDiscountAmount(Double maxDiscountAmount) { this.maxDiscountAmount = maxDiscountAmount; }
    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
    public LocalDateTime getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; }
    public Integer getUsageLimit() { return usageLimit; }
    public void setUsageLimit(Integer usageLimit) { this.usageLimit = usageLimit; }
    public Integer getPerCustomerLimit() { return perCustomerLimit; }
    public void setPerCustomerLimit(Integer perCustomerLimit) { this.perCustomerLimit = perCustomerLimit; }
    public List<Integer> getApplicableProducts() { return applicableProducts; }
    public void setApplicableProducts(List<Integer> applicableProducts) { this.applicableProducts = applicableProducts; }
    public List<Integer> getApplicableCategories() { return applicableCategories; }
    public void setApplicableCategories(List<Integer> applicableCategories) { this.applicableCategories = applicableCategories; }
    public List<Integer> getApplicableBoutiques() { return applicableBoutiques; }
    public void setApplicableBoutiques(List<Integer> applicableBoutiques) { this.applicableBoutiques = applicableBoutiques; }
    public boolean isNewCustomerOnly() { return newCustomerOnly; }
    public void setNewCustomerOnly(boolean newCustomerOnly) { this.newCustomerOnly = newCustomerOnly; }
    public boolean isStackable() { return stackable; }
    public void setStackable(boolean stackable) { this.stackable = stackable; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Integer getCreatedBy() { return createdBy; }
    public void setCreatedBy(Integer createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
