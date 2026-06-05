package com.kce.shopverse.order.service.impl;

import com.kce.shopverse.order.dto.CreateOrderRequest;
import com.kce.shopverse.order.dto.OrderResponse;
import com.kce.shopverse.order.dto.SellerAnalyticsDTO;
import com.kce.shopverse.order.model.Order;
import com.kce.shopverse.order.model.OrderItem;
import com.kce.shopverse.order.model.OrderStatus;
import com.kce.shopverse.order.repository.OrderRepository;
import com.kce.shopverse.order.service.AnalyticsService;
import com.kce.shopverse.order.service.OrderService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository repository;

    @Autowired
    private AnalyticsService analyticsService;

    /* ================= NEW ================= */
    @Autowired
    private RestTemplate restTemplate;

    private static final double DEFAULT_COMMISSION_PERCENTAGE = 10.0;

    /* ================= PLACE ORDER ================= */

    @Override
    public OrderResponse placeOrder(CreateOrderRequest request) {

        Order order = new Order();

        order.setBuyerEmail(
                request.getBuyerEmail().toLowerCase()
        );

        order.setBuyerName(
                request.getBuyerName()
        );

        List<OrderItem> items = request.getItems();

        for (OrderItem item : items) {

            if (item.getTitle() == null ||
                    item.getTitle().trim().isEmpty()) {

                throw new RuntimeException(
                        "Product title missing for productId: "
                                + item.getProductId()
                );
            }

            if (item.getSellerEmail() == null ||
                    item.getSellerEmail().trim().isEmpty()) {

                throw new RuntimeException(
                        "Seller email missing for productId: "
                                + item.getProductId()
                );
            }

            item.setSellerEmail(
                    item.getSellerEmail().toLowerCase()
            );
        }

        order.setItems(items);

        order.setShippingAddress(
                request.getShippingAddress()
        );

        order.setSubtotal(
                request.getSubtotal()
        );

        order.setGst(
                request.getGst()
        );

        order.setDelivery(
                request.getDelivery()
        );

        order.setTotalAmount(
                request.getTotalAmount()
        );

        order.setPaymentMethod(
                request.getPaymentMethod()
        );

        order.setPaymentStatus("SUCCESS");

        order.setStatus(OrderStatus.PLACED);

        order.setOrderDate(LocalDateTime.now());

        Order savedOrder = repository.save(order);

        analyticsService.recordNewOrder(
                savedOrder.getTotalAmount()
        );

        OrderResponse response = new OrderResponse();

        response.setId(savedOrder.getId());

        response.setBuyerEmail(
                savedOrder.getBuyerEmail()
        );

        response.setAmount(
                savedOrder.getTotalAmount()
        );

        response.setStatus(
                savedOrder.getStatus()
        );

        response.setOrderDate(
                savedOrder.getOrderDate()
        );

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
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order Not Found"
                        ));
    }

    /* ================= GET BY BUYER ================= */

    @Override
    public List<Order> getOrdersByBuyer(String buyerEmail) {

        return repository.findByBuyerEmail(
                buyerEmail.toLowerCase()
        );
    }

    @Override
    public Page<Order> getOrdersByBuyer(
            String buyerEmail,
            int page,
            int size
    ) {

        Pageable pageable =
                PageRequest.of(page, size);

        return repository
                .findByBuyerEmailOrderByOrderDateDesc(
                        buyerEmail.toLowerCase(),
                        pageable
                );
    }

    /* ================= GET BY SELLER ================= */

    @Override
    public List<Order> getOrdersBySeller(
            String sellerEmail
    ) {

        return repository
                .findByItemsSellerEmailIgnoreCase(
                        sellerEmail
                );
    }

    /* ================= UPDATE STATUS ================= */

    @Override
    public Order updateOrderStatus(
            String id,
            OrderStatus status
    ) {

        Order order = getOrderById(id);

        OrderStatus oldStatus =
                order.getStatus();

        order.setStatus(status);

        /* ================= DELIVERED ================= */

        if (status == OrderStatus.DELIVERED &&
                oldStatus != OrderStatus.DELIVERED) {

            double total =
                    order.getTotalAmount();

            double platformCommission =
                    (total *
                            DEFAULT_COMMISSION_PERCENTAGE) / 100;

            double sellerEarning =
                    total - platformCommission;

            order.setCommissionPercentage(
                    DEFAULT_COMMISSION_PERCENTAGE
            );

            order.setPlatformCommission(
                    platformCommission
            );

            order.setSellerEarning(
                    sellerEarning
            );

            order.setPayoutStatus("PENDING");

            order.setDeliveredAt(
                    LocalDateTime.now()
            );

            analyticsService
                    .recordCompletedOrder(total);

            /* ================= STOCK REDUCTION ================= */

            /* ================= STOCK REDUCTION ================= */

            for (OrderItem item : order.getItems()) {

                try {

                    String productId = item.getProductId();

                    Integer quantity = item.getQuantity();

                    System.out.println(
                            "Reducing stock for product: "
                                    + productId
                    );

                    Object response =
                            restTemplate.getForObject(
                                    "http://localhost:8082/api/products/reduce-stock/"
                                            + productId
                                            + "?quantity="
                                            + quantity,
                                    Object.class
                            );

                    System.out.println(
                            "Stock reduced successfully"
                    );

                } catch (Exception e) {

                    System.out.println(
                            "STOCK API FAILED"
                    );

                    e.printStackTrace();
                }
            }
        }

        /* ================= CANCELLED ================= */

        if (status == OrderStatus.CANCELLED &&
                oldStatus != OrderStatus.CANCELLED) {

            order.setCommissionPercentage(0);

            order.setPlatformCommission(0);

            order.setSellerEarning(0);

            order.setPayoutStatus("CANCELLED");

            analyticsService.recordCancelledOrder(
                    order.getTotalAmount()
            );
        }

        return repository.save(order);
    }

    /* ================= CANCEL ORDER ================= */

    @Override
    public void cancelOrder(String id) {

        Order order = getOrderById(id);

        if (order.getStatus() ==
                OrderStatus.PLACED) {

            order.setStatus(
                    OrderStatus.CANCELLED
            );

            if (order.getPaymentMethod()
                    .equalsIgnoreCase("CARD")) {

                order.setRefundStatus(
                        "AUTO_REFUNDED"
                );

                order.setRefundProcessedAt(
                        LocalDateTime.now()
                );
            }

            order.setCommissionPercentage(0);

            order.setPlatformCommission(0);

            order.setSellerEarning(0);

            order.setPayoutStatus("CANCELLED");

            repository.save(order);

            analyticsService
                    .recordCancelledOrder(
                            order.getTotalAmount()
                    );
        }
    }

    /* ================= SELLER ANALYTICS ================= */

    @Override
    public SellerAnalyticsDTO getSellerStats(
            String sellerEmail
    ) {

        List<Order> sellerOrders =
                repository
                        .findByItemsSellerEmailIgnoreCase(
                                sellerEmail
                        );

        SellerAnalyticsDTO stats =
                new SellerAnalyticsDTO();

        long totalOrders =
                sellerOrders.size();

        long delivered = 0;

        long shipped = 0;

        long cancelled = 0;

        double revenue = 0;

        for (Order order : sellerOrders) {

            switch (order.getStatus()) {

                case DELIVERED:

                    delivered++;

                    for (OrderItem item :
                            order.getItems()) {

                        if (item.getSellerEmail()
                                .equalsIgnoreCase(
                                        sellerEmail
                                )) {

                            double itemTotal =
                                    item.getPrice()
                                            * item.getQuantity();

                            double commission =
                                    (itemTotal *
                                            order.getCommissionPercentage())
                                            / 100;

                            revenue +=
                                    (itemTotal - commission);
                        }
                    }

                    break;

                case SHIPPED:
                    shipped++;
                    break;

                case CANCELLED:
                    cancelled++;
                    break;

                default:
                    break;
            }
        }

        stats.setTotalOrders(totalOrders);

        stats.setDelivered(delivered);

        stats.setShipped(shipped);

        stats.setCancelled(cancelled);

        stats.setTotalRevenue(revenue);

        return stats;
    }

    /* ================= ADMIN STATS ================= */

    @Override
    public SellerAnalyticsDTO getAdminStats() {

        List<Order> orders =
                repository.findAll();

        SellerAnalyticsDTO stats =
                new SellerAnalyticsDTO();

        long totalOrders = orders.size();

        long delivered = 0;

        long shipped = 0;

        long cancelled = 0;

        double commissionRevenue = 0;

        for (Order order : orders) {

            switch (order.getStatus()) {

                case DELIVERED:

                    delivered++;

                    commissionRevenue +=
                            order.getPlatformCommission();

                    break;

                case SHIPPED:

                    shipped++;

                    break;

                case CANCELLED:

                    cancelled++;

                    break;

                default:
                    break;
            }
        }

        stats.setTotalOrders(totalOrders);

        stats.setDelivered(delivered);

        stats.setShipped(shipped);

        stats.setCancelled(cancelled);

        stats.setTotalRevenue(
                commissionRevenue
        );

        return stats;
    }

    /* ================= BUYER ANALYTICS ================= */

    @Override
    public SellerAnalyticsDTO getBuyerStats(
            String buyerEmail
    ) {

        List<Order> orders =
                repository.findByBuyerEmail(
                        buyerEmail.toLowerCase()
                );

        SellerAnalyticsDTO stats =
                new SellerAnalyticsDTO();

        long totalOrders = orders.size();

        long delivered = 0;

        long shipped = 0;

        long cancelled = 0;

        double totalSpent = 0;

        for (Order order : orders) {

            switch (order.getStatus()) {

                case DELIVERED:

                    delivered++;

                    totalSpent +=
                            order.getTotalAmount();

                    break;

                case SHIPPED:

                    shipped++;

                    break;

                case CANCELLED:

                    cancelled++;

                    break;

                default:
                    break;
            }
        }

        stats.setTotalOrders(totalOrders);

        stats.setDelivered(delivered);

        stats.setShipped(shipped);

        stats.setCancelled(cancelled);

        stats.setTotalRevenue(totalSpent);

        return stats;
    }

    /* ================= GET LATEST ORDER ================= */

    @Override
    public Order getLatestOrderForUser(
            String buyerEmail
    ) {

        return repository
                .findTopByBuyerEmailOrderByOrderDateDesc(
                        buyerEmail.toLowerCase()
                )
                .orElse(null);
    }

    /* ================= SEND EMAIL ================= */

    @Override
    public void sendOrderConfirmationEmail(
            String orderId
    ) {

        Order order =
                repository.findById(orderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found"
                                ));

        System.out.println(
                "Sending confirmation email to: "
                        + order.getBuyerEmail()
        );

        System.out.println(
                "Order ID: "
                        + order.getId()
        );
    }

    /* ================= SHIPMENT ================= */

    @Override
    public Order generateShipment(
            String orderId
    ) {

        Order order =
                getOrderById(orderId);

        if (order.getStatus()
                != OrderStatus.PLACED) {

            throw new RuntimeException(
                    "Only PLACED orders can be shipped"
            );
        }

        String trackingNumber =
                "TRK" +
                        (int) (
                                100000 +
                                        Math.random() * 900000
                        );

        order.setTrackingNumber(
                trackingNumber
        );

        order.setCourierPartner(
                "Delhivery"
        );

        order.setStatus(
                OrderStatus.SHIPPED
        );

        order.setShippedAt(
                LocalDateTime.now()
        );

        return repository.save(order);
    }

    /* ================= REQUEST REFUND ================= */

    @Override
    public Order requestRefund(
            String orderId,
            String reason
    ) {

        Order order =
                getOrderById(orderId);

        if (order.getStatus()
                != OrderStatus.DELIVERED) {

            throw new RuntimeException(
                    "Refund allowed only for delivered orders"
            );
        }

        order.setStatus(
                OrderStatus.REFUND_REQUESTED
        );

        order.setRefundStatus("REQUESTED");

        order.setRefundReason(reason);

        order.setRefundRequestedAt(
                LocalDateTime.now()
        );

        return repository.save(order);
    }

    /* ================= APPROVE REFUND ================= */

    @Override
    public Order approveRefund(
            String orderId
    ) {

        Order order =
                getOrderById(orderId);

        if (order.getStatus()
                != OrderStatus.REFUND_REQUESTED) {

            throw new RuntimeException(
                    "No refund request found"
            );
        }

        order.setStatus(
                OrderStatus.REFUNDED
        );

        order.setRefundStatus("PROCESSED");

        order.setRefundProcessedAt(
                LocalDateTime.now()
        );

        order.setCommissionPercentage(0);

        order.setPlatformCommission(0);

        order.setSellerEarning(0);

        order.setPayoutStatus("CANCELLED");

        analyticsService.recordCancelledOrder(
                order.getTotalAmount()
        );

        return repository.save(order);
    }

    /* ================= REJECT REFUND ================= */

    @Override
    public Order rejectRefund(
            String orderId
    ) {

        Order order =
                getOrderById(orderId);

        if (order.getStatus()
                != OrderStatus.REFUND_REQUESTED) {

            throw new RuntimeException(
                    "No refund request found"
            );
        }

        order.setStatus(
                OrderStatus.DELIVERED
        );

        order.setRefundStatus("REJECTED");

        return repository.save(order);
    }
}