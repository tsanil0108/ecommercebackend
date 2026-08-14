package com.ecommerce.exception;

public class CouponNotValidException extends RuntimeException {
    public CouponNotValidException(String message) { super(message); }
}