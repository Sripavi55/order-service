package com.kce.shopverse.order.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.kce.shopverse.order.model.Order;
import java.util.Optional;

public interface OrderRepository extends MongoRepository<Order, String> {

    // 🔹 Existing (keep)
    List<Order> findByBuyerEmail(String buyerEmail);

    // 🔥 NEW — Paginated Buyer Orders
    Page<Order> findByBuyerEmailOrderByOrderDateDesc(
            String buyerEmail,
            Pageable pageable
    );

    // Existing seller
    List<Order> findByItemsSellerEmailIgnoreCase(String sellerEmail);
    
    Optional<Order> findTopByBuyerEmailOrderByOrderDateDesc(String buyerEmail);
}