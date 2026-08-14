package com.ecommerce.service;

import com.ecommerce.dto.request.CouponRequest;
import com.ecommerce.dto.response.CouponResponse;
import com.ecommerce.entity.Coupon;

import java.math.BigDecimal;

public interface CouponService {
    Coupon validateCoupon(String code, Long userId, BigDecimal orderSubtotal);
    BigDecimal calculateDiscount(Coupon coupon, BigDecimal orderSubtotal);
    CouponResponse createCoupon(CouponRequest request);
    void recordUsage(Coupon coupon, Long userId, Long orderId);
}