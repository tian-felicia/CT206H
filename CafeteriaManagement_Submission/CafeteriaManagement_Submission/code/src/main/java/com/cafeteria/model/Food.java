package com.cafeteria.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Food {

    private int foodId;
    private int categoryId;
    private String foodName;
    private BigDecimal price;
    private String status; // AVAILABLE | SOLD_OUT | DISCONTINUED
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Food() {
    }

    public Food(int foodId, int categoryId, String foodName,
                BigDecimal price, String status) {
        this.foodId = foodId;
        this.categoryId = categoryId;
        this.foodName = foodName;
        this.price = price;
        this.status = status;
    }

    public int getFoodId() {
        return foodId;
    }

    public void setFoodId(int foodId) {
        this.foodId = foodId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
