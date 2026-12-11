package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.sql.Timestamp;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class VirtualTryOn {
    private Integer tryOnId;
    private Integer userId;
    private Integer productId;
    private String productName;
    private String productImage;
    private String inputImagePath;
    private String resultImagePath;
    private String status;
    private Timestamp createdAt;

    public VirtualTryOn() {}

    public Integer getTryOnId() { return tryOnId; }
    public void setTryOnId(Integer tryOnId) { this.tryOnId = tryOnId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductImage() { return productImage; }
    public void setProductImage(String productImage) { this.productImage = productImage; }

    public String getInputImagePath() { return inputImagePath; }
    public void setInputImagePath(String inputImagePath) { this.inputImagePath = inputImagePath; }

    public String getResultImagePath() { return resultImagePath; }
    public void setResultImagePath(String resultImagePath) { this.resultImagePath = resultImagePath; }

    public String getStatus() { return status != null ? status : "Completed (Prototype)"; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
