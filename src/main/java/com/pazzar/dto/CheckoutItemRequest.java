
package com.pazzar.dto;

public class CheckoutItemRequest {

    private Integer productId;
    private Integer quantity;

    public CheckoutItemRequest() {
    }

    public Integer getProductId() {
        return productId;
    }

    public Integer getQuantity() {
        return quantity;
    }
}
