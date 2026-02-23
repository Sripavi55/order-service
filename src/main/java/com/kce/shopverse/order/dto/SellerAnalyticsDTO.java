package com.kce.shopverse.order.dto;

import java.util.List;

public class SellerAnalyticsDTO {

    private long totalOrders;
    private long delivered;
    private long shipped;
    private long cancelled;
    private double totalRevenue;

    private List<MonthlyRevenueDTO> monthlyRevenue;

	public long getTotalOrders() {
		return totalOrders;
	}

	public void setTotalOrders(long totalOrders) {
		this.totalOrders = totalOrders;
	}

	public long getDelivered() {
		return delivered;
	}

	public void setDelivered(long delivered) {
		this.delivered = delivered;
	}

	public long getShipped() {
		return shipped;
	}

	public void setShipped(long shipped) {
		this.shipped = shipped;
	}

	public long getCancelled() {
		return cancelled;
	}

	public void setCancelled(long cancelled) {
		this.cancelled = cancelled;
	}

	public double getTotalRevenue() {
		return totalRevenue;
	}

	public void setTotalRevenue(double totalRevenue) {
		this.totalRevenue = totalRevenue;
	}

	public List<MonthlyRevenueDTO> getMonthlyRevenue() {
		return monthlyRevenue;
	}

	public void setMonthlyRevenue(List<MonthlyRevenueDTO> monthlyRevenue) {
		this.monthlyRevenue = monthlyRevenue;
	}
    

    // getters & setters
}