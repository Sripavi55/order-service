package com.kce.shopverse.order.service;

import com.kce.shopverse.order.model.OrderAnalytics;

public interface AnalyticsService {

    OrderAnalytics getAnalytics();

    void recordNewOrder(double amount);

    void recordCompletedOrder(double amount);

    void recordCancelledOrder(double amount);
}
