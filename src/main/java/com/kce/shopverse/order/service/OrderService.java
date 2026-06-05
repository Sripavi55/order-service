package com.kce.shopverse.order.service;

import java.util.List;

import com.kce.shopverse.order.dto.CreateOrderRequest;
import com.kce.shopverse.order.dto.OrderResponse;
import com.kce.shopverse.order.dto.SellerAnalyticsDTO;
import com.kce.shopverse.order.model.Order;
import com.kce.shopverse.order.model.OrderStatus;
import org.springframework.data.domain.Page;

public interface OrderService {

    OrderResponse placeOrder(CreateOrderRequest request);

    List<Order> getAllOrders();

    Order getOrderById(String id);
    SellerAnalyticsDTO getAdminStats();
    List<Order> getOrdersByBuyer(String buyerEmail);

    List<Order> getOrdersBySeller(String sellerEmail);
    Order requestRefund(String orderId, String reason);
    Order approveRefund(String orderId);
    Order rejectRefund(String orderId);
    Order updateOrderStatus(String id, OrderStatus status);

    void cancelOrder(String id);

    SellerAnalyticsDTO getSellerStats(String sellerEmail);

    Page<Order> getOrdersByBuyer(String buyerEmail, int page, int size);

    // 🔥 NEW (Buyer Stats)
    SellerAnalyticsDTO getBuyerStats(String buyerEmail);
 // ADD THIS AT BOTTOM
    Order getLatestOrderForUser(String buyerEmail);

	void sendOrderConfirmationEmail(String id);
	
	Order generateShipment(String orderId);
	
}