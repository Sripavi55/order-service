package com.kce.shopverse.order.service.impl;

import java.time.LocalDateTime;
import java.util.Map;          // ✅ ADD THIS
import java.util.HashMap;      // ✅ ADD THIS

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.kce.shopverse.order.model.Order;
import com.kce.shopverse.order.repository.OrderRepository;
import com.kce.shopverse.order.service.AnalyticsService;

import java.util.HashMap;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.kce.shopverse.order.dto.CreateOrderRequest;
import com.kce.shopverse.order.dto.OrderResponse;
import com.kce.shopverse.order.dto.ProductResponse;
import com.kce.shopverse.order.model.Order;
import com.kce.shopverse.order.model.OrderStatus;
import com.kce.shopverse.order.repository.OrderRepository;
import com.kce.shopverse.order.service.AnalyticsService;
import com.kce.shopverse.order.service.OrderService;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository repository;
    @Autowired
    private RestTemplate restTemplate;

    private void sendNotification(Order order) {

        String url = "http://localhost:8084/api/notifications";

        Map<String, Object> notification = new HashMap<>();
        notification.put("userId", order.getBuyerId());
        notification.put("message", "Your order has been placed successfully!");
        notification.put("type", "ORDER");

        restTemplate.postForObject(url, notification, Object.class);
    }


    @Autowired
    private AnalyticsService analyticsService;

    @Override
    public OrderResponse placeOrder(CreateOrderRequest request) {

        String productUrl = "http://localhost:8082/api/products/" 
                + request.getProductId();

        ProductResponse product =
                restTemplate.getForObject(productUrl, ProductResponse.class);

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        double totalAmount =
                product.getPrice() * request.getQuantity();
  
        String reduceUrl = "http://localhost:8082/api/products/reduce-stock?productId="
                + request.getProductId()
                + "&quantity=" + request.getQuantity();

        restTemplate.postForObject(reduceUrl, null, String.class);


        Order order = new Order();
        order.setBuyerId(request.getBuyerId());
        order.setSellerId(request.getSellerId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PLACED);
        order.setOrderDate(LocalDateTime.now());

        Order savedOrder = repository.save(order);

        analyticsService.recordNewOrder(totalAmount);

        OrderResponse response = new OrderResponse();
        response.setId(savedOrder.getId());
        response.setBuyerId(savedOrder.getBuyerId());
        response.setSellerId(savedOrder.getSellerId());
        response.setProductId(savedOrder.getProductId());
        response.setQuantity(savedOrder.getQuantity());
        response.setTotalAmount(savedOrder.getTotalAmount());
        response.setStatus(savedOrder.getStatus());
        response.setOrderDate(savedOrder.getOrderDate());

        return response;
    }

    @Override
    public List<Order> getAllOrders() {
        return repository.findAll();
    }

    @Override
    public Order getOrderById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order Not Found"));
    }

    @Override
    public List<Order> getOrdersByBuyer(String buyerId) {
        return repository.findByBuyerId(buyerId);
    }

    @Override
    public List<Order> getOrdersBySeller(String sellerId) {
        return repository.findBySellerId(sellerId);
    }

    @Override
    public Order updateOrderStatus(String id, OrderStatus status) {

        Order order = getOrderById(id);

        OrderStatus previousStatus = order.getStatus();

        order.setStatus(status);

        Order updatedOrder = repository.save(order);

        if (status == OrderStatus.DELIVERED &&
            previousStatus != OrderStatus.DELIVERED) {

            analyticsService.recordCompletedOrder(
                    updatedOrder.getTotalAmount());
        }

        return updatedOrder;
    }

    // ===========================
    // CANCEL ORDER
    // ===========================
    @Override
    public void cancelOrder(String id) {

        Order order = getOrderById(id);

        order.setStatus(OrderStatus.CANCELLED);

        repository.save(order);

        // ✅ Update analytics
        analyticsService.recordCancelledOrder(
                order.getTotalAmount());
    }
}
