
package com.pazzar.controller;

import com.pazzar.dto.CheckoutRequest;
import com.pazzar.dto.CheckoutResponse;
import com.pazzar.entities.Order;
import com.pazzar.service.OrderService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public CheckoutResponse checkout(@RequestBody CheckoutRequest request) {

        Order order = orderService.checkout(request);

        return new CheckoutResponse(order);
    }
}
