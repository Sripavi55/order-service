package com.kce.shopverse.order.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.kce.shopverse.order.model.Coupon;
import com.kce.shopverse.order.service.CouponService;

@RestController
@RequestMapping("/api/coupons")
@CrossOrigin(origins = "*")
public class CouponController {

    @Autowired
    private CouponService service;

    @PostMapping
    public Coupon createCoupon(@RequestBody Coupon coupon) {
        return service.createCoupon(coupon);
    }

    @GetMapping("/{code}")
    public Coupon getCoupon(@PathVariable String code) {
        return service.getCouponByCode(code);
    }
}
