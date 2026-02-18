package com.kce.shopverse.order.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kce.shopverse.order.model.Coupon;
import com.kce.shopverse.order.repository.CouponRepository;
import com.kce.shopverse.order.service.CouponService;

@Service
public class CouponServiceImpl implements CouponService {

    @Autowired
    private CouponRepository repository;

    @Override
    public Coupon createCoupon(Coupon coupon) {
        return repository.save(coupon);
    }

    @Override
    public Coupon getCouponByCode(String code) {
        return repository.findByCode(code);
    }
}
