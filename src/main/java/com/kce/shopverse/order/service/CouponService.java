package com.kce.shopverse.order.service;

import com.kce.shopverse.order.model.Coupon;

public interface CouponService {

    Coupon createCoupon(Coupon coupon);

    Coupon getCouponByCode(String code);
}
