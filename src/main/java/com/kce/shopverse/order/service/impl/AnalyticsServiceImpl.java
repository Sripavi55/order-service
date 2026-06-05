package com.kce.shopverse.order.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kce.shopverse.order.model.OrderAnalytics;
import com.kce.shopverse.order.repository.OrderAnalyticsRepository;
import com.kce.shopverse.order.service.AnalyticsService;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    @Autowired
    private OrderAnalyticsRepository repository;

    private static final String ANALYTICS_ID = "GLOBAL";

    private OrderAnalytics getOrCreateAnalytics() {
        return repository.findById(ANALYTICS_ID)
                .orElseGet(() -> {
                    OrderAnalytics analytics =
                            new OrderAnalytics(0, 0, 0, 0);
                    analytics.setId(ANALYTICS_ID);
                    return repository.save(analytics);
                });
    }

    @Override
    public OrderAnalytics getAnalytics() {
        return getOrCreateAnalytics();
    }

    /* ================= NEW ORDER ================= */
    // 🔥 DO NOT ADD REVENUE HERE
    @Override
    public void recordNewOrder(double amount) {

        OrderAnalytics analytics = getOrCreateAnalytics();

        analytics.setTotalOrders(
                analytics.getTotalOrders() + 1
        );

        repository.save(analytics);
    }

    /* ================= ORDER DELIVERED ================= */
    // 🔥 ADD REVENUE ONLY WHEN DELIVERED
    @Override
    public void recordCompletedOrder(double amount) {

        OrderAnalytics analytics = getOrCreateAnalytics();

        analytics.setCompletedOrders(
                analytics.getCompletedOrders() + 1
        );

        analytics.setTotalRevenue(
                analytics.getTotalRevenue() + amount
        );

        repository.save(analytics);
    }

    /* ================= ORDER CANCELLED ================= */
    @Override
    public void recordCancelledOrder(double amount) {

        OrderAnalytics analytics = getOrCreateAnalytics();

        analytics.setCancelledOrders(
                analytics.getCancelledOrders() + 1
        );

        repository.save(analytics);
    }
}