package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.sql.Timestamp;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SizeRecommendation {
    private Integer sizeId;
    private Integer userId;
    private BigDecimal bust;
    private BigDecimal waist;
    private BigDecimal hip;
    private String recommendedSize;
    private Timestamp createdAt;

    public SizeRecommendation() {}

    public Integer getSizeId() { return sizeId; }
    public void setSizeId(Integer sizeId) { this.sizeId = sizeId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public BigDecimal getBust() { return bust; }
    public void setBust(BigDecimal bust) { this.bust = bust; }

    public BigDecimal getWaist() { return waist; }
    public void setWaist(BigDecimal waist) { this.waist = waist; }

    public BigDecimal getHip() { return hip; }
    public void setHip(BigDecimal hip) { this.hip = hip; }

    public String getRecommendedSize() { return recommendedSize; }
    public void setRecommendedSize(String recommendedSize) { this.recommendedSize = recommendedSize; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
