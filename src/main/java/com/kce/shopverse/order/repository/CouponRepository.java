package com.kce.shopverse.order.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.kce.shopverse.order.model.Coupon;

import java.util.List;

public interface CouponRepository extends MongoRepository<Coupon, String> {

    Coupon findByCode(String code);

    List<Coupon> findByActiveTrue();  // NEW
}