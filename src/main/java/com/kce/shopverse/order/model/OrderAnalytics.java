package com.kce.shopverse.order.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "order_analytics")
public class OrderAnalytics {

    @Id
    private String id;

    private long totalOrders;
    private long completedOrders;
    private long cancelledOrders;
    private double totalRevenue;

    public OrderAnalytics() {
    }

    public OrderAnalytics(long totalOrders,
                          long completedOrders,
                          long cancelledOrders,
                          double totalRevenue) {
        this.totalOrders = totalOrders;
        this.completedOrders = completedOrders;
        this.cancelledOrders = cancelledOrders;
        this.totalRevenue = totalRevenue;
    }

    // 🔥 IMPORTANT: Add this setter
    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(long totalOrders) {
        this.totalOrders = totalOrders;
    }

    public long getCompletedOrders() {
        return completedOrders;
    }

    public void setCompletedOrders(long completedOrders) {
        this.completedOrders = completedOrders;
    }

    public long getCancelledOrders() {
        return cancelledOrders;
    }

    public void setCancelledOrders(long cancelledOrders) {
        this.cancelledOrders = cancelledOrders;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}
