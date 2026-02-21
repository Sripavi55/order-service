package com.kce.shopverse.order.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.kce.shopverse.order.model.Coupon;
import com.kce.shopverse.order.service.CouponService;

import java.util.List;
@RestController
@RequestMapping("/api/coupons")
@CrossOrigin(origins = "*")
public class CouponController {

    @Autowired
    private CouponService service;

    /* CREATE */
    @PostMapping
    public Coupon createCoupon(@RequestBody Coupon coupon) {
        return service.createCoupon(coupon);
    }

    /* GET ALL */
    @GetMapping
    public List<Coupon> getAllCoupons() {
        return service.getAllCoupons();
    }

    /* VALIDATE COUPON */
    @GetMapping("/validate/{code}")
    public Coupon validateCoupon(
            @PathVariable String code,
            @RequestParam double amount) {

        return service.validateCoupon(code, amount);
    }

    /* UPDATE */
    @PutMapping("/{id}")
    public Coupon updateCoupon(
            @PathVariable String id,
            @RequestBody Coupon coupon) {
        return service.updateCoupon(id, coupon);
    }

    /* DELETE */
    @DeleteMapping("/{id}")
    public void deleteCoupon(@PathVariable String id) {
        service.deleteCoupon(id);
    }

    /* GET BY CODE */
    @GetMapping("/{code}")
    public Coupon getCoupon(@PathVariable String code) {
        return service.getCouponByCode(code);
    }
}