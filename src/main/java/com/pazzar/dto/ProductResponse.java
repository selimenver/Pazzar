
package com.pazzar.dto;

import com.pazzar.entities.Product;

public class ProductResponse {

    private Integer id;
    private String name;
    private String description;
    private Integer stock;
    private Double price;
    private UserResponse owner;

    public ProductResponse(Product product) {
        this.id = product.getId();
        this.name = product.getName();
        this.description = product.getDescription();
        this.stock = product.getStock();
        this.price = product.getPrice();

        this.owner = new UserResponse(
                product.getOwner().getId(),
                product.getOwner().getUsername(),
                product.getOwner().getEmail()
        );
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Integer getStock() {
        return stock;
    }

    public Double getPrice() {
        return price;
    }

    public UserResponse getOwner() {
        return owner;
    }
}
