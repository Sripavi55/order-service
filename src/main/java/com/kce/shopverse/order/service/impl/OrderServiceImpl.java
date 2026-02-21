package com.kce.shopverse.order.service.impl;

import com.kce.shopverse.order.dto.CreateOrderRequest;
import com.kce.shopverse.order.dto.OrderResponse;
import com.kce.shopverse.order.model.Order;
import com.kce.shopverse.order.model.OrderStatus;
import com.kce.shopverse.order.repository.OrderRepository;
import com.kce.shopverse.order.service.OrderService;
import com.kce.shopverse.order.service.AnalyticsService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository repository;

    @Autowired
    private AnalyticsService analyticsService;   // 🔥 ADD THIS

    /* ================= PLACE ORDER ================= */
    @Override
    public OrderResponse placeOrder(CreateOrderRequest request) {

        Order order = new Order();
        order.setBuyerEmail(request.getBuyerEmail());
        order.setBuyerName(request.getBuyerName());
        order.setItems(request.getItems());
        order.setAddress(request.getAddress());
        order.setAmount(request.getAmount());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setStatus(OrderStatus.PLACED);
        order.setOrderDate(LocalDateTime.now());

        Order savedOrder = repository.save(order);

        // 🔥 UPDATE ANALYTICS
        analyticsService.recordNewOrder(savedOrder.getAmount());

        OrderResponse response = new OrderResponse();
        response.setId(savedOrder.getId());
        response.setBuyerEmail(savedOrder.getBuyerEmail());
        response.setAmount(savedOrder.getAmount());
        response.setStatus(savedOrder.getStatus());
        response.setOrderDate(savedOrder.getOrderDate());

        return response;
    }

    /* ================= GET ALL ================= */
    @Override
    public List<Order> getAllOrders() {
        return repository.findAll();
    }

    /* ================= GET BY ID ================= */
    @Override
    public Order getOrderById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order Not Found"));
    }

    /* ================= GET BY BUYER ================= */
    @Override
    public List<Order> getOrdersByBuyer(String buyerEmail) {
        return repository.findByBuyerEmail(buyerEmail);
    }

    /* ================= GET BY SELLER ================= */
    @Override
    public List<Order> getOrdersBySeller(String sellerEmail) {
        return repository.findByItemsSellerEmail(sellerEmail);
    }

    /* ================= UPDATE STATUS ================= */
    @Override
    public Order updateOrderStatus(String id, OrderStatus status) {

        Order order = getOrderById(id);
        OrderStatus oldStatus = order.getStatus();

        order.setStatus(status);
        Order updated = repository.save(order);

        // 🔥 Analytics update when delivered
        if (status == OrderStatus.DELIVERED &&
            oldStatus != OrderStatus.DELIVERED) {

            analyticsService.recordCompletedOrder(order.getAmount());
        }

        // 🔥 Analytics update when cancelled
        if (status == OrderStatus.CANCELLED &&
            oldStatus != OrderStatus.CANCELLED) {

            analyticsService.recordCancelledOrder(order.getAmount());
        }

        return updated;
    }

    /* ================= CANCEL ORDER ================= */
    @Override
    public void cancelOrder(String id) {

        Order order = getOrderById(id);

        if (order.getStatus() != OrderStatus.CANCELLED) {

            order.setStatus(OrderStatus.CANCELLED);
            repository.save(order);

            analyticsService.recordCancelledOrder(order.getAmount());
        }
    }
}