package com.kce.shopverse.order.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.kce.shopverse.order.model.Coupon;

public interface CouponRepository extends MongoRepository<Coupon, String> {
    Coupon findByCode(String code);
}
