package com.example.demo.model;

import java.sql.Timestamp;

public class OrderTracking {
    private Integer trackingId;
    private String orderId;
    private String status;
    private Integer statusCode;
    private String updatedByRole; // CUSTOMER, SYSTEM, ADMIN, BOUTIQUE_MANAGER, DELIVERY_PARTNER
    private Integer updatedById;
    private String notes;
    private String location;
    private Timestamp createdAt;

    public OrderTracking() {}

    public OrderTracking(String orderId, String status, Integer statusCode, String updatedByRole, String notes) {
        this.orderId = orderId;
        this.status = status;
        this.statusCode = statusCode;
        this.updatedByRole = updatedByRole;
        this.notes = notes;
    }

    public Integer getTrackingId() {
        return trackingId;
    }

    public void setTrackingId(Integer trackingId) {
        this.trackingId = trackingId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public String getUpdatedByRole() {
        return updatedByRole;
    }

    public void setUpdatedByRole(String updatedByRole) {
        this.updatedByRole = updatedByRole;
    }

    public Integer getUpdatedById() {
        return updatedById;
    }

    public void setUpdatedById(Integer updatedById) {
        this.updatedById = updatedById;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
