package com.cafeteria.model;

import java.time.LocalDateTime;

public class TransactionLog {

    private int logId;
    private Integer orderId;
    private String action;
    private String description;
    private LocalDateTime createdAt;

    public TransactionLog() {
    }

    public TransactionLog(int logId, Integer orderId, String action,
                          String description, LocalDateTime createdAt) {
        this.logId = logId;
        this.orderId = orderId;
        this.action = action;
        this.description = description;
        this.createdAt = createdAt;
    }

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
