package com.kce.shopverse.order.dto;

public class MonthlyRevenueDTO {

    private String month;
    private double revenue;
    private long orders;

    public MonthlyRevenueDTO() {}

    public MonthlyRevenueDTO(String month, double revenue, long orders) {
        this.month = month;
        this.revenue = revenue;
        this.orders = orders;
    }

	public String getMonth() {
		return month;
	}

	public void setMonth(String month) {
		this.month = month;
	}

	public double getRevenue() {
		return revenue;
	}

	public void setRevenue(double revenue) {
		this.revenue = revenue;
	}

	public long getOrders() {
		return orders;
	}

	public void setOrders(long orders) {
		this.orders = orders;
	}
    

    // getters & setters
}