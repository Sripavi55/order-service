package com.kce.shopverse.order.service;

import java.util.List;

import com.kce.shopverse.order.dto.CreateOrderRequest;
import com.kce.shopverse.order.dto.OrderResponse;
import com.kce.shopverse.order.model.Order;
import com.kce.shopverse.order.model.OrderStatus;

public interface OrderService {

    OrderResponse placeOrder(CreateOrderRequest request);

    List<Order> getAllOrders();

    Order getOrderById(String id);

    List<Order> getOrdersByBuyer(String buyerEmail);

    List<Order> getOrdersBySeller(String sellerEmail);

    Order updateOrderStatus(String id, OrderStatus status);

    void cancelOrder(String id);
}