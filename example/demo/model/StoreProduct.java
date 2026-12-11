package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.sql.Timestamp;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StoreProduct {
    private Integer storeProductId;
    private Integer id;
    private Integer storeId;
    private String storeName;
    private Integer productId;
    private String productName;
    private String productImage;
    private String size;
    private Integer stockQty;
    private BigDecimal storePrice;
    private Timestamp updatedAt;

    public StoreProduct() {}

    public Integer getStoreProductId() { return storeProductId != null ? storeProductId : id; }
    public void setStoreProductId(Integer storeProductId) {
        this.storeProductId = storeProductId;
        if (this.id == null) this.id = storeProductId;
    }

    public Integer getId() { return id != null ? id : storeProductId; }
    public void setId(Integer id) {
        this.id = id;
        if (this.storeProductId == null) this.storeProductId = id;
    }

    public Integer getStoreId() { return storeId; }
    public void setStoreId(Integer storeId) { this.storeId = storeId; }

    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductImage() { return productImage; }
    public void setProductImage(String productImage) { this.productImage = productImage; }

    public String getSize() { return size != null ? size : "All Sizes"; }
    public void setSize(String size) { this.size = size; }

    public Integer getStockQty() { return stockQty; }
    public void setStockQty(Integer stockQty) { this.stockQty = stockQty; }

    public BigDecimal getStorePrice() { return storePrice; }
    public void setStorePrice(BigDecimal storePrice) { this.storePrice = storePrice; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    // Frontend compatibility aliases
    public String getName() { return productName; }
    public String getImageUrl() { return productImage; }
    public BigDecimal getPrice() { return storePrice; }
    public Integer getStockQuantity() { return stockQty; }
    public String getAvailableSizes() { return size; }
}
