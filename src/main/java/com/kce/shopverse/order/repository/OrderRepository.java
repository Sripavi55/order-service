package com.kce.shopverse.order.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.kce.shopverse.order.model.Order;

public interface OrderRepository extends MongoRepository<Order, String> {

    List<Order> findByBuyerEmail(String buyerEmail);

    List<Order> findByItemsSellerEmail(String sellerEmail);
}