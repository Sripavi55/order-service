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
@CrossOrigin(origins = "http://localhost:5173")  // ✅ ADD THIS
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService service;

    /* ================= PLACE ORDER ================= */
    @PostMapping
    public OrderResponse placeOrder(@RequestBody CreateOrderRequest request) {
        return service.placeOrder(request);
    }

    /* ================= GET ORDER BY ID ================= */
    @GetMapping("/{id}")
    public Order getOrder(@PathVariable String id) {
        return service.getOrderById(id);
    }

    /* ================= GET ORDERS BY BUYER EMAIL ================= */
    @GetMapping("/buyer/{buyerEmail}")
    public List<Order> getBuyerOrders(@PathVariable String buyerEmail) {
        return service.getOrdersByBuyer(buyerEmail);
    }

    /* ================= GET ORDERS BY SELLER EMAIL ================= */
    @GetMapping("/seller/{sellerEmail}")
    public List<Order> getSellerOrders(@PathVariable String sellerEmail) {
        return service.getOrdersBySeller(sellerEmail);
    }

    /* ================= GET ALL ORDERS ================= */
    @GetMapping
    public List<Order> getAllOrders() {
        return service.getAllOrders();
    }

    /* ================= UPDATE STATUS ================= */
    @PutMapping("/{id}/status")
    public Order updateStatus(@PathVariable String id,
                              @RequestParam OrderStatus status) {
        return service.updateOrderStatus(id, status);
    }

    /* ================= CANCEL ORDER ================= */
    @DeleteMapping("/{id}")
    public void cancelOrder(@PathVariable String id) {
        service.cancelOrder(id);
    }
}