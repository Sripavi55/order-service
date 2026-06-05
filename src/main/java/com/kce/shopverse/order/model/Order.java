package com.kce.shopverse.order.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "orders")
public class Order {

    @Id
    private String id;

    /* ================= BUYER ================= */
    private String buyerEmail;
    private String buyerName;

    /* ================= ITEMS ================= */
    private List<OrderItem> items;

    /* ================= SHIPPING ================= */
    private ShippingAddress shippingAddress;

    /* ================= MONEY ================= */
    private double subtotal;
    private double gst;
    private double delivery;
    private double totalAmount;

    /* ================= COMMISSION ================= */
    private double commissionPercentage;
    private double platformCommission;
    private double sellerEarning;
    private String payoutStatus; // PENDING / PAID / CANCELLED

    /* ================= PAYMENT ================= */
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;

    /* ================= STATUS ================= */
    private OrderStatus status;
    private LocalDateTime orderDate;

    /* ================= SHIPPING TRACKING ================= */
    private String trackingNumber;
    private String courierPartner;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;
    /* ================= REFUND ================= */
    private String refundStatus; // NONE / REQUESTED / APPROVED / REJECTED / PROCESSED
    private String refundReason;
    private LocalDateTime refundRequestedAt;
    private LocalDateTime refundProcessedAt;

    /* ================= GETTERS & SETTERS ================= */

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBuyerEmail() { return buyerEmail; }
    public void setBuyerEmail(String buyerEmail) { this.buyerEmail = buyerEmail; }

    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public ShippingAddress getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(ShippingAddress shippingAddress) { this.shippingAddress = shippingAddress; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getGst() { return gst; }
    public void setGst(double gst) { this.gst = gst; }

    public double getDelivery() { return delivery; }
    public void setDelivery(double delivery) { this.delivery = delivery; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getCommissionPercentage() { return commissionPercentage; }
    public void setCommissionPercentage(double commissionPercentage) { this.commissionPercentage = commissionPercentage; }

    public double getPlatformCommission() { return platformCommission; }
    public void setPlatformCommission(double platformCommission) { this.platformCommission = platformCommission; }

    public double getSellerEarning() { return sellerEarning; }
    public void setSellerEarning(double sellerEarning) { this.sellerEarning = sellerEarning; }

    public String getPayoutStatus() { return payoutStatus; }
    public void setPayoutStatus(String payoutStatus) { this.payoutStatus = payoutStatus; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }

    public String getCourierPartner() { return courierPartner; }
    public void setCourierPartner(String courierPartner) { this.courierPartner = courierPartner; }

    public LocalDateTime getShippedAt() { return shippedAt; }
    public void setShippedAt(LocalDateTime shippedAt) { this.shippedAt = shippedAt; }

    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }
    public String getRefundStatus() { return refundStatus; }
    public void setRefundStatus(String refundStatus) { this.refundStatus = refundStatus; }

    public String getRefundReason() { return refundReason; }
    public void setRefundReason(String refundReason) { this.refundReason = refundReason; }

    public LocalDateTime getRefundRequestedAt() { return refundRequestedAt; }
    public void setRefundRequestedAt(LocalDateTime refundRequestedAt) { this.refundRequestedAt = refundRequestedAt; }

    public LocalDateTime getRefundProcessedAt() { return refundProcessedAt; }
    public void setRefundProcessedAt(LocalDateTime refundProcessedAt) { this.refundProcessedAt = refundProcessedAt; }
}