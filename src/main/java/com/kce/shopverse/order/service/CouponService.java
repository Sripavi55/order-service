package com.kce.shopverse.order.service;

import com.kce.shopverse.order.model.Coupon;
import java.util.List;

public interface CouponService {

    Coupon createCoupon(Coupon coupon);

    Coupon getCouponByCode(String code);

    List<Coupon> getActiveCoupons();

    List<Coupon> getAllCoupons();   // 🔥 NEW

    Coupon updateCoupon(String id, Coupon coupon);  // 🔥 NEW

    void deleteCoupon(String id);   // 🔥 NEW

    Coupon validateCoupon(String code, double amount);
}