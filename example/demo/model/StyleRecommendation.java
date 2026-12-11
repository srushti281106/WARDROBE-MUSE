package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.sql.Timestamp;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StyleRecommendation {
    private Integer recommendationId;
    private Integer userId;
    private String occasion;
    private String style;
    private String colour;
    private BigDecimal budget;
    private Integer recommendedProductId;
    private Product product;
    private Timestamp createdAt;

    public StyleRecommendation() {}

    public Integer getRecommendationId() { return recommendationId; }
    public void setRecommendationId(Integer recommendationId) { this.recommendationId = recommendationId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }

    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }

    public String getColour() { return colour; }
    public void setColour(String colour) { this.colour = colour; }

    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }

    public Integer getRecommendedProductId() { return recommendedProductId; }
    public void setRecommendedProductId(Integer recommendedProductId) { this.recommendedProductId = recommendedProductId; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
