package com.ecommerce.mapper;

import com.ecommerce.dto.response.OrderDetailResponse;
import com.ecommerce.dto.response.OrderResponse;
import com.ecommerce.dto.response.PaymentResponse;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Payment;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


public class OrderMapper {

    private OrderMapper() {
    }


    // =====================================================
    // ORDER SUMMARY
    // =====================================================

    public static OrderResponse toResponse(
            Order order
    ) {

        if (order == null) {
            return null;
        }


        int itemCount = 0;


        if (
                order.getItems() != null
        ) {
            itemCount =
                    order.getItems()
                            .stream()
                            .mapToInt(
                                    item ->
                                            item.getQuantity() != null
                                                    ? item.getQuantity()
                                                    : 0
                            )
                            .sum();
        }


        return OrderResponse
                .builder()

                .id(
                        order.getId()
                )

                .orderNumber(
                        order.getOrderNumber()
                )

                .status(
                        order.getStatus()
                )

                .grandTotal(
                        order.getGrandTotal()
                )

                .paymentMethod(
                        order.getPaymentMethod()
                )

                .paymentStatus(
                        order.getPaymentStatus()
                )

                .itemCount(
                        itemCount
                )

                .createdAt(
                        order.getCreatedAt()
                )

                .build();
    }


    // =====================================================
    // ORDER DETAIL
    // =====================================================

    public static OrderDetailResponse toDetailResponse(
            Order order
    ) {

        if (order == null) {
            return null;
        }


        List<OrderDetailResponse.OrderItemResponse> items =
                order.getItems() == null
                        ? Collections.emptyList()
                        : order
                          .getItems()
                          .stream()
                          .map(
                                  OrderMapper::toOrderItemResponse
                          )
                          .collect(
                                  Collectors.toList()
                          );


        return OrderDetailResponse
                .builder()

                .id(
                        order.getId()
                )

                .orderNumber(
                        order.getOrderNumber()
                )

                .status(
                        order.getStatus()
                )

                .subtotal(
                        order.getSubtotal()
                )

                .discount(
                        order.getDiscount()
                )

                .shippingCharge(
                        order.getShippingCharge()
                )

                .tax(
                        order.getTax()
                )

                .grandTotal(
                        order.getGrandTotal()
                )

                .paymentMethod(
                        order.getPaymentMethod()
                )

                .paymentStatus(
                        order.getPaymentStatus()
                )

                .couponCode(
                        order.getCouponCode()
                )

                .shippingFullName(
                        order.getShippingFullName()
                )

                .shippingPhone(
                        order.getShippingPhone()
                )

                .shippingAddressLine1(
                        order.getShippingAddressLine1()
                )

                .shippingAddressLine2(
                        order.getShippingAddressLine2()
                )

                .shippingCity(
                        order.getShippingCity()
                )

                .shippingState(
                        order.getShippingState()
                )

                .shippingPostalCode(
                        order.getShippingPostalCode()
                )

                .shippingCountry(
                        order.getShippingCountry()
                )

                .createdAt(
                        order.getCreatedAt()
                )

                .items(
                        items
                )

                .build();
    }


    // =====================================================
    // ORDER ITEM
    // =====================================================

    public static OrderDetailResponse.OrderItemResponse
    toOrderItemResponse(
            OrderItem item
    ) {

        if (item == null) {
            return null;
        }


        return OrderDetailResponse
                .OrderItemResponse
                .builder()

                .id(
                        item.getId()
                )

                .productId(
                        item.getProduct() != null
                                ? item.getProduct().getId()
                                : null
                )

                .productNameSnapshot(
                        item.getProductNameSnapshot()
                )

                .skuSnapshot(
                        item.getSkuSnapshot()
                )

                .sizeSnapshot(
                        item.getSizeSnapshot()
                )

                .colorSnapshot(
                        item.getColorSnapshot()
                )

                .priceSnapshot(
                        item.getPriceSnapshot()
                )

                .quantity(
                        item.getQuantity()
                )

                .lineTotal(
                        item.getLineTotal()
                )

                .build();
    }


    // =====================================================
    // PAYMENT
    // =====================================================

    public static PaymentResponse toPaymentResponse(
            Payment payment
    ) {

        if (payment == null) {
            return null;
        }


        return PaymentResponse
                .builder()

                .id(
                        payment.getId()
                )

                .orderId(
                        payment.getOrder() != null
                                ? payment.getOrder().getId()
                                : null
                )

                .paymentMethod(
                        payment.getPaymentMethod()
                )

                .razorpayOrderId(
                        payment.getRazorpayOrderId()
                )

                .razorpayPaymentId(
                        payment.getRazorpayPaymentId()
                )

                .amount(
                        payment.getAmount()
                )

                .currency(
                        payment.getCurrency()
                )

                .status(
                        payment.getStatus()
                )

                .createdAt(
                        payment.getCreatedAt()
                )

                .build();
    }
}