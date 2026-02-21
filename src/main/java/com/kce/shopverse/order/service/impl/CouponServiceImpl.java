package com.kce.shopverse.order.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kce.shopverse.order.model.Coupon;
import com.kce.shopverse.order.repository.CouponRepository;
import com.kce.shopverse.order.service.CouponService;

import java.time.LocalDate;
import java.util.List;

@Service
public class CouponServiceImpl implements CouponService {

    @Autowired
    private CouponRepository repository;

    @Override
    public Coupon createCoupon(Coupon coupon) {
        coupon.setCode(coupon.getCode().toUpperCase());
        return repository.save(coupon);
    }

    @Override
    public Coupon getCouponByCode(String code) {
        return repository.findByCode(code.toUpperCase());
    }

    @Override
    public List<Coupon> getActiveCoupons() {
        return repository.findByActiveTrue();
    }

    

    // 🔥 ADMIN UPDATE
    @Override
    public List<Coupon> getAllCoupons() {
        return repository.findAll();
    }

    @Override
    public Coupon updateCoupon(String id, Coupon updatedCoupon) {

        Coupon existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coupon not found"));

        existing.setCode(updatedCoupon.getCode().toUpperCase());
        existing.setDiscountPercentage(updatedCoupon.getDiscountPercentage());
        existing.setMinOrderAmount(updatedCoupon.getMinOrderAmount());
        existing.setExpiryDate(updatedCoupon.getExpiryDate());
        existing.setActive(updatedCoupon.isActive());

        return repository.save(existing);
    }

    @Override
    public void deleteCoupon(String id) {
        repository.deleteById(id);
    }
    // 🔥 BUYER VALIDATION
    @Override
    public Coupon validateCoupon(String code, double amount) {

        Coupon coupon = repository.findByCode(code.toUpperCase());

        if (coupon == null)
            throw new RuntimeException("Coupon not found");

        if (!coupon.isActive())
            throw new RuntimeException("Coupon is inactive");

        if (coupon.getExpiryDate() != null &&
                coupon.getExpiryDate().isBefore(LocalDate.now()))
            throw new RuntimeException("Coupon expired");

        if (amount < coupon.getMinOrderAmount())
            throw new RuntimeException("Minimum order amount not met");

        return coupon;
    }
}