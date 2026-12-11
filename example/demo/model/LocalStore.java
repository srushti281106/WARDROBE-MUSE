package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocalStore {
    private Integer storeId;
    private Integer id;
    private String name;
    private String ownerName;
    private String email;
    private String phone;
    private String address;
    private String city;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String status;
    private String pincode;
    private BigDecimal distanceKm;
    private Integer prepTimeMins;
    private Boolean expressAvailable;
    private Integer managerUserId;
    private String managerName;

    public LocalStore() {}

    public Integer getStoreId() { return storeId != null ? storeId : id; }
    public void setStoreId(Integer storeId) {
        this.storeId = storeId;
        if (this.id == null) this.id = storeId;
    }

    public Integer getId() { return id != null ? id : storeId; }
    public void setId(Integer id) {
        this.id = id;
        if (this.storeId == null) this.storeId = id;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStoreName() { return name; }
    public void setStoreName(String storeName) { this.name = storeName; }

    public String getOwnerName() { return ownerName != null ? ownerName : "Store Owner"; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getEmail() { return email != null ? email : "boutique@wardrobemuse.com"; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city != null ? city : "Mumbai"; }
    public void setCity(String city) { this.city = city; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    public String getStatus() { return status != null ? status : "Open Now"; }
    public void setStatus(String status) { this.status = status; }

    public String getPincode() { return pincode != null ? pincode : "400001"; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }

    public BigDecimal getDeliveryRadiusKm() { return distanceKm != null ? distanceKm : new BigDecimal("5.0"); }
    public void setDeliveryRadiusKm(BigDecimal deliveryRadiusKm) { this.distanceKm = deliveryRadiusKm; }

    public Integer getPrepTimeMins() { return prepTimeMins != null ? prepTimeMins : 8; }
    public void setPrepTimeMins(Integer prepTimeMins) { this.prepTimeMins = prepTimeMins; }

    public Boolean getExpressAvailable() { return expressAvailable != null ? expressAvailable : true; }
    public void setExpressAvailable(Boolean expressAvailable) { this.expressAvailable = expressAvailable; }

    public Integer getManagerUserId() { return managerUserId; }
    public void setManagerUserId(Integer managerUserId) { this.managerUserId = managerUserId; }

    public String getManagerName() { return managerName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }
}
