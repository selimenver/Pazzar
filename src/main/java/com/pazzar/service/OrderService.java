
package com.pazzar.service;

import com.pazzar.dto.CheckoutRequest;
import com.pazzar.dto.CheckoutItemRequest;
import com.pazzar.entities.*;
import com.pazzar.repositories.OrderRepository;
import com.pazzar.repositories.ProductRepository;
import com.pazzar.repositories.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Order checkout(CheckoutRequest request) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User buyer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Your cart is empty."
            );
        }

        Order order = new Order();
        order.setBuyer(buyer);

        BigDecimal total = BigDecimal.ZERO;
        Set<Integer> productIds = new HashSet<>();

        for (CheckoutItemRequest item : request.getItems()) {

            if (item.getProductId() == null ||
                    item.getQuantity() == null ||
                    item.getQuantity() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid cart item."
                );
            }

            if (!productIds.add(item.getProductId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate products are not allowed."
                );
            }

            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Product not found."
                    ));

            if (product.getOwner().getId().equals(buyer.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "You cannot buy your own product."
                );
            }

            if (product.getStock() < item.getQuantity()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Not enough stock for " + product.getName()
                );
            }

            BigDecimal price = BigDecimal.valueOf(product.getPrice());

            BigDecimal subtotal = price.multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            total = total.add(subtotal);

            product.setStock(product.getStock() - item.getQuantity());

            OrderItem orderItem = new OrderItem(
                    order,
                    product,
                    item.getQuantity(),
                    price
            );

            order.getItems().add(orderItem);
        }

        order.setTotal(total);

        return orderRepository.save(order);
    }
}
