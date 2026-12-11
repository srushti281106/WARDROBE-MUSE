package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.sql.Timestamp;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Product {
    private Integer productId;
    private Integer id;
    private String name;
    private String brand;
    private Integer categoryId;
    private String category;
    private String style;
    private String colour;
    private String color;
    private BigDecimal price;
    private BigDecimal oldPrice;
    private String discount;
    private Double rating;
    private Integer reviewsCount;
    private String description;
    private String image;
    private String imageUrl;
    private String imagesJson;
    private String sizes;
    private Integer stock;
    private Boolean isExpress;
    private String collection;
    private String badge;
    private Timestamp createdAt;

    public Product() {}

    public Integer getProductId() { return productId != null ? productId : id; }
    public void setProductId(Integer productId) {
        this.productId = productId;
        if (this.id == null) this.id = productId;
    }

    public Integer getId() { return id != null ? id : productId; }
    public void setId(Integer id) {
        this.id = id;
        if (this.productId == null) this.productId = id;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand != null ? brand : "Wardrobe Muse"; }
    public void setBrand(String brand) { this.brand = brand; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }

    public String getColour() { return colour != null ? colour : color; }
    public void setColour(String colour) {
        this.colour = colour;
        if (this.color == null) this.color = colour;
    }

    public String getColor() { return color != null ? color : colour; }
    public void setColor(String color) {
        this.color = color;
        if (this.colour == null) this.colour = color;
    }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getOldPrice() { return oldPrice; }
    public void setOldPrice(BigDecimal oldPrice) { this.oldPrice = oldPrice; }

    public String getDiscount() { return discount; }
    public void setDiscount(String discount) { this.discount = discount; }

    public Double getRating() { return rating != null ? rating : 4.8; }
    public void setRating(Double rating) { this.rating = rating; }

    public Integer getReviewsCount() { return reviewsCount != null ? reviewsCount : 0; }
    public void setReviewsCount(Integer reviewsCount) { this.reviewsCount = reviewsCount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImage() { return image != null ? image : imageUrl; }
    public void setImage(String image) {
        this.image = image;
        if (this.imageUrl == null) this.imageUrl = image;
    }

    public String getImageUrl() { return imageUrl != null ? imageUrl : image; }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        if (this.image == null) this.image = imageUrl;
    }

    public String getImagesJson() { return imagesJson; }
    public void setImagesJson(String imagesJson) { this.imagesJson = imagesJson; }

    public String getSizes() { return sizes != null ? sizes : "XS,S,M,L,XL"; }
    public void setSizes(String sizes) { this.sizes = sizes; }

    public Integer getStock() { return stock != null ? stock : 10; }
    public void setStock(Integer stock) { this.stock = stock; }

    public Boolean getIsExpress() { return isExpress != null ? isExpress : true; }
    public void setIsExpress(Boolean express) { isExpress = express; }

    public String getCollection() { return collection != null ? collection : "best"; }
    public void setCollection(String collection) { this.collection = collection; }

    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
