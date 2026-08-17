package com.ecommerce.enums;

public enum OrderStatus {

    PLACED,

    CONFIRMED,

    PACKED,

    SHIPPED,

    OUT_FOR_DELIVERY,

    DELIVERED,

    CANCELLED,

    // Legacy values.
    // New return module inko change nahi karega.
    RETURN_REQUESTED,

    REFUNDED
}