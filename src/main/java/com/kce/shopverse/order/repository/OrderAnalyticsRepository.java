package com.kce.shopverse.order.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.kce.shopverse.order.model.OrderAnalytics;

public interface OrderAnalyticsRepository
        extends MongoRepository<OrderAnalytics, String> {
}
