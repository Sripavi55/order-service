package com.kce.shopverse.order.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.kce.shopverse.order.dto.CreateOrderRequest;
import com.kce.shopverse.order.dto.OrderResponse;
import com.kce.shopverse.order.model.Order;
import com.kce.shopverse.order.model.OrderStatus;   
import com.kce.shopverse.order.service.OrderService;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService service;

    @PostMapping
    public OrderResponse placeOrder(@RequestBody CreateOrderRequest request) {
        return service.placeOrder(request);
    }

    @GetMapping("/{id}")
    public Order getOrder(@PathVariable String id) {
        return service.getOrderById(id);
    }

    @GetMapping("/buyer/{buyerId}")
    public List<Order> getBuyerOrders(@PathVariable String buyerId) {
        return service.getOrdersByBuyer(buyerId);
    }

    @GetMapping("/seller/{sellerId}")
    public List<Order> getSellerOrders(@PathVariable String sellerId) {
        return service.getOrdersBySeller(sellerId);
    }
    @GetMapping
    public List<Order> getAllOrders() {
        return service.getAllOrders();
    }

    @PutMapping("/{id}/status")
    public Order updateStatus(@PathVariable String id,
                              @RequestParam OrderStatus status) {
        return service.updateOrderStatus(id, status);
    }
}
