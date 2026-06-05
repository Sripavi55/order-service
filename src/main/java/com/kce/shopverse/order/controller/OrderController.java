package com.kce.shopverse.order.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.kce.shopverse.order.dto.CreateOrderRequest;
import com.kce.shopverse.order.dto.OrderResponse;
import com.kce.shopverse.order.dto.SellerAnalyticsDTO;
import com.kce.shopverse.order.model.Order;
import com.kce.shopverse.order.model.OrderStatus;
import com.kce.shopverse.order.service.OrderService;
import com.kce.shopverse.order.service.AnalyticsService;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService service;

    @Autowired
    private AnalyticsService analyticsService;

    @PostMapping
    public OrderResponse placeOrder(@RequestBody CreateOrderRequest request) {
        OrderResponse response = service.placeOrder(request);

        analyticsService.recordNewOrder(response.getAmount());

        return response;
    }

    @GetMapping("/buyer/{buyerEmail}")
    public Page<Order> getBuyerOrders(
            @PathVariable String buyerEmail,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return service.getOrdersByBuyer(buyerEmail, page, size);
    }

    @GetMapping("/seller/{sellerEmail}")
    public List<Order> getSellerOrders(@PathVariable String sellerEmail) {
        return service.getOrdersBySeller(sellerEmail);
    }

    @GetMapping("/seller/{sellerEmail}/stats")
    public SellerAnalyticsDTO getSellerStats(
            @PathVariable String sellerEmail) {

        return service.getSellerStats(sellerEmail);
    }

    @GetMapping("/buyer/{buyerEmail}/stats")
    public SellerAnalyticsDTO getBuyerStats(
            @PathVariable String buyerEmail) {

        return service.getBuyerStats(buyerEmail);
    }

    @GetMapping("/latest")
    public ResponseEntity<?> getLatestOrder(Authentication authentication) {

        String userEmail = authentication.getName();

        Order latestOrder = service.getLatestOrderForUser(userEmail);

        if (latestOrder == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(latestOrder);
    }

    @PostMapping("/{id}/send-confirmation-email")
    public ResponseEntity<?> sendConfirmationEmail(@PathVariable String id) {
        service.sendOrderConfirmationEmail(id);
        return ResponseEntity.ok("Email sent");
    }

    @PutMapping("/{id}/generate-shipment")
    public Order generateShipment(@PathVariable String id) {
        return service.generateShipment(id);
    }

    @PutMapping("/{id}/status")
    public Order updateStatus(@PathVariable String id,
                              @RequestParam OrderStatus status) {

        Order order = service.updateOrderStatus(id, status);

        if (status == OrderStatus.DELIVERED) {
            analyticsService.recordCompletedOrder(order.getTotalAmount());
        }

        if (status == OrderStatus.CANCELLED) {
            analyticsService.recordCancelledOrder(order.getTotalAmount());
        }

        return order;
    }

    @DeleteMapping("/{id}")
    public void cancelOrder(@PathVariable String id) {
        service.cancelOrder(id);
    }

    @GetMapping("/id/{id}")
    public Order getOrder(@PathVariable String id) {
        return service.getOrderById(id);
    }

    @GetMapping("/admin/all")
    public List<Order> getAllOrders() {
        return service.getAllOrders();
    }

    @GetMapping("/admin/stats")
    public SellerAnalyticsDTO getAdminStats() {
        return service.getAdminStats();
    }

    @PutMapping("/{id}/request-refund")
    public Order requestRefund(
            @PathVariable String id,
            @RequestParam String reason) {
        return service.requestRefund(id, reason);
    }

    @PutMapping("/{id}/approve-refund")
    public Order approveRefund(@PathVariable String id) {
        return service.approveRefund(id);
    }

    @PutMapping("/{id}/reject-refund")
    public Order rejectRefund(@PathVariable String id) {
        return service.rejectRefund(id);
    }

}