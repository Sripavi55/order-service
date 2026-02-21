package com.kce.shopverse.order.analytics;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kce.shopverse.order.model.Order;
import com.kce.shopverse.order.model.OrderStatus;
import com.kce.shopverse.order.repository.OrderRepository;

@Service
public class AnalyticsService {

    @Autowired
    private OrderRepository repository;

    public Map<String, Object> getOrderAnalytics() {

        List<Order> orders = repository.findAll();

        double totalRevenue = 0;
        int totalOrders = orders.size();
        int completedOrders = 0;
        int cancelledOrders = 0;

        for (Order order : orders) {

            // ✅ FIXED FIELD NAME
            totalRevenue += order.getAmount();

            if (order.getStatus() == OrderStatus.DELIVERED) {
                completedOrders++;
            }

            if (order.getStatus() == OrderStatus.CANCELLED) {
                cancelledOrders++;
            }
        }

        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalOrders", totalOrders);
        analytics.put("totalRevenue", totalRevenue);
        analytics.put("completedOrders", completedOrders);
        analytics.put("cancelledOrders", cancelledOrders);

        return analytics;
    }
}