package com.pazzar.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;


@Entity
public class Product {
    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank(message = "Product cannot be empty.")
    private String name;
    private String description;
    @PositiveOrZero(message="stock count must be either positive or zero.")
    private Integer stock;
    @Positive(message = "price must be positive.")
    private Double price;

    public Product() {
    }
    public Product(Double price, Integer stock, String name) { //i dont want the description to be mandatory.
        this.price = price;
        this.stock = stock;
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public void setId(Integer id) {
        this.id = id;
    }
}
