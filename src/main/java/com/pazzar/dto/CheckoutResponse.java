
package com.pazzar.dto;

import com.pazzar.entities.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CheckoutResponse {

    private Integer orderId;
    private BigDecimal total;
    private LocalDateTime createdAt;

    public CheckoutResponse(Order order) {
        this.orderId = order.getId();
        this.total = order.getTotal();
        this.createdAt = order.getCreatedAt();
    }

    public Integer getOrderId() {
        return orderId;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
