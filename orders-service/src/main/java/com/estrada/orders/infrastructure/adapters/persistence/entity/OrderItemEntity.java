package com.estrada.orders.infrastructure.adapters.persistence.entity;

import java.math.BigDecimal;

public class OrderItemEntity {
    private String sku;
    private Long quantity;
    private BigDecimal unitPrice;
    private String currency;

    // Getters y Setters standard
    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}


