package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryPartner {
    private Integer partnerId;
    private Integer id;
    private String name;
    private String phone;
    private String email;
    private String vehicleType;
    private String vehicle;
    private String availability;
    private BigDecimal rating;
    private Boolean available;
    private Integer userId;
    private String deliveryArea = "Downtown Core";
    private String status = "Active";

    public DeliveryPartner() {}

    public Integer getPartnerId() { return partnerId != null ? partnerId : id; }
    public void setPartnerId(Integer partnerId) {
        this.partnerId = partnerId;
        if (this.id == null) this.id = partnerId;
    }

    public Integer getId() { return id != null ? id : partnerId; }
    public void setId(Integer id) {
        this.id = id;
        if (this.partnerId == null) this.partnerId = id;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email != null ? email : "rider@musedelivery.com"; }
    public void setEmail(String email) { this.email = email; }

    public String getVehicleType() { return vehicleType != null ? vehicleType : vehicle; }
    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
        if (this.vehicle == null) this.vehicle = vehicleType;
    }

    public String getVehicle() { return vehicle != null ? vehicle : vehicleType; }
    public void setVehicle(String vehicle) {
        this.vehicle = vehicle;
        if (this.vehicleType == null) this.vehicleType = vehicle;
    }

    public String getAvailability() { return availability != null ? availability : (Boolean.TRUE.equals(available) ? "Available" : "Offline"); }
    public void setAvailability(String availability) { this.availability = availability; }

    public BigDecimal getRating() { return rating != null ? rating : new BigDecimal("4.9"); }
    public void setRating(BigDecimal rating) { this.rating = rating; }

    public Boolean getAvailable() { return available != null ? available : true; }
    public void setAvailable(Boolean available) { this.available = available; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getDeliveryArea() { return deliveryArea != null ? deliveryArea : "Downtown Core"; }
    public void setDeliveryArea(String deliveryArea) { this.deliveryArea = deliveryArea; }

    public String getStatus() { return status != null ? status : "Active"; }
    public void setStatus(String status) { this.status = status; }
}
