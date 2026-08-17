package com.ecommerce.service.impl;

import com.ecommerce.dto.request.CreateOrderRequest;
import com.ecommerce.dto.request.OrderStatusRequest;

import com.ecommerce.dto.response.OrderDetailResponse;
import com.ecommerce.dto.response.OrderResponse;

import com.ecommerce.entity.*;

import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.enums.PaymentStatus;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.InvalidOrderStatusException;
import com.ecommerce.exception.OrderNotFoundException;
import com.ecommerce.exception.ResourceAccessDeniedException;

import com.ecommerce.mapper.OrderMapper;

import com.ecommerce.repository.*;

import com.ecommerce.service.CouponService;
import com.ecommerce.service.InventoryService;
import com.ecommerce.service.OrderService;

import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import java.util.List;
import java.util.Map;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class OrderServiceImpl
        implements OrderService {


    // =====================================================
    // DEPENDENCIES
    // =====================================================

    private final OrderRepository orderRepository;

    private final OrderItemRepository orderItemRepository;

    private final CartRepository cartRepository;

    private final CartItemRepository cartItemRepository;

    private final AddressRepository addressRepository;

    private final UserRepository userRepository;

    private final InventoryService inventoryService;

    private final CouponService couponService;

    private final EntityManager entityManager;


    // =====================================================
    // ORDER STATUS TRANSITIONS
    //
    // IMPORTANT:
    //
    // Return/refund lifecycle is NOT part of OrderStatus
    // anymore.
    //
    // Order:
    //
    // PLACED
    // -> CONFIRMED
    // -> PACKED
    // -> SHIPPED
    // -> OUT_FOR_DELIVERY
    // -> DELIVERED
    //
    // Return lifecycle is handled by ReturnOrder.
    // =====================================================

    private static final Map<
            OrderStatus,
            Set<OrderStatus>
            > ALLOWED_TRANSITIONS =
            Map.of(

                    OrderStatus.PLACED,
                    Set.of(
                            OrderStatus.CONFIRMED,
                            OrderStatus.CANCELLED
                    ),

                    OrderStatus.CONFIRMED,
                    Set.of(
                            OrderStatus.PACKED,
                            OrderStatus.CANCELLED
                    ),

                    OrderStatus.PACKED,
                    Set.of(
                            OrderStatus.SHIPPED
                    ),

                    OrderStatus.SHIPPED,
                    Set.of(
                            OrderStatus.OUT_FOR_DELIVERY
                    ),

                    OrderStatus.OUT_FOR_DELIVERY,
                    Set.of(
                            OrderStatus.DELIVERED
                    ),

                    OrderStatus.DELIVERED,
                    Set.of()
            );


    // =====================================================
    // CREATE ORDER
    // =====================================================

    @Override
    @Transactional
    public OrderDetailResponse createOrder(
            Long userId,
            CreateOrderRequest request
    ) {

        // =================================================
        // USER
        // =================================================

        User user =
                userRepository
                        .findById(
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "User not found: "
                                                        + userId
                                        )
                        );


        // =================================================
        // ADDRESS
        // =================================================

        Address address =
                addressRepository
                        .findByIdAndUserId(
                                request.getAddressId(),
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new ResourceAccessDeniedException(
                                                "Address not found or not owned by user"
                                        )
                        );


        // =================================================
        // CART
        // =================================================

        Cart cart =
                cartRepository
                        .findByUserId(
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Cart not found"
                                        )
                        );


        List<CartItem> cartItems =
                cartItemRepository
                        .findByCartId(
                                cart.getId()
                        );


        if (
                cartItems == null ||
                        cartItems.isEmpty()
        ) {

            throw new IllegalArgumentException(
                    "Cart is empty"
            );
        }


        // =================================================
        // CALCULATE SUBTOTAL
        // =================================================

        BigDecimal subtotal =
                BigDecimal.ZERO;


        for (
                CartItem item
                : cartItems
        ) {

            ProductVariant variant =
                    item.getVariant();


            if (
                    variant == null
            ) {

                throw new IllegalArgumentException(
                        "Product variant not found for cart item"
                );
            }


            int requestedQuantity =
                    item.getQuantity() != null
                            ? item.getQuantity()
                            : 0;


            int stock =
                    variant.getStockQuantity() != null
                            ? variant.getStockQuantity()
                            : 0;


            if (
                    !variant.isActive() ||
                            stock <
                                    requestedQuantity
            ) {

                throw new InsufficientStockException(
                        "Insufficient stock for SKU: "
                                + variant.getSku()
                );
            }


            BigDecimal lineTotal =
                    variant
                            .getSellingPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            requestedQuantity
                                    )
                            );


            subtotal =
                    subtotal.add(
                            lineTotal
                    );
        }


        // =================================================
        // COUPON
        // =================================================

        BigDecimal discount =
                BigDecimal.ZERO;


        Coupon coupon =
                null;


        if (
                request.getCouponCode() != null &&
                        !request
                                .getCouponCode()
                                .isBlank()
        ) {

            coupon =
                    couponService
                            .validateCoupon(
                                    request.getCouponCode(),
                                    userId,
                                    subtotal
                            );


            discount =
                    couponService
                            .calculateDiscount(
                                    coupon,
                                    subtotal
                            );
        }


        // =================================================
        // SHIPPING
        // =================================================

        BigDecimal shipping =
                subtotal.compareTo(
                        BigDecimal.valueOf(
                                999
                        )
                ) >= 0
                        ? BigDecimal.ZERO
                        : BigDecimal.valueOf(
                        49
                );


        BigDecimal tax =
                BigDecimal.ZERO;


        BigDecimal grandTotal =
                subtotal
                        .subtract(
                                discount
                        )
                        .add(
                                shipping
                        )
                        .add(
                                tax
                        );


        // =================================================
        // ORDER ENTITY
        // =================================================

        Order order =
                Order
                        .builder()

                        .orderNumber(
                                generateOrderNumber()
                        )

                        .user(
                                user
                        )

                        .status(
                                OrderStatus.PLACED
                        )

                        .subtotal(
                                subtotal
                        )

                        .discount(
                                discount
                        )

                        .shippingCharge(
                                shipping
                        )

                        .tax(
                                tax
                        )

                        .grandTotal(
                                grandTotal
                        )

                        .paymentMethod(
                                request.getPaymentMethod()
                        )

                        .paymentStatus(
                                PaymentStatus.PENDING
                        )

                        .coupon(
                                coupon
                        )

                        .couponCode(
                                coupon != null
                                        ? coupon.getCode()
                                        : null
                        )

                        .shippingFullName(
                                address.getFullName()
                        )

                        .shippingPhone(
                                address.getPhone()
                        )

                        .shippingAddressLine1(
                                address.getAddressLine1()
                        )

                        .shippingAddressLine2(
                                address.getAddressLine2()
                        )

                        .shippingCity(
                                address.getCity()
                        )

                        .shippingState(
                                address.getState()
                        )

                        .shippingPostalCode(
                                address.getPostalCode()
                        )

                        .shippingCountry(
                                address.getCountry()
                        )

                        .build();


        order =
                orderRepository.save(
                        order
                );


        // =================================================
        // ORDER ITEMS
        // =================================================

        for (
                CartItem cartItem
                : cartItems
        ) {

            ProductVariant variant =
                    cartItem.getVariant();


            int quantity =
                    cartItem.getQuantity();


            // Reserve stock

            inventoryService.reserveStock(
                    variant.getId(),
                    quantity
            );


            BigDecimal lineTotal =
                    variant
                            .getSellingPrice()
                            .multiply(
                                    BigDecimal.valueOf(
                                            quantity
                                    )
                            );


            Product product =
                    variant.getProduct();


            OrderItem orderItem =
                    OrderItem
                            .builder()

                            .order(
                                    order
                            )

                            .product(
                                    product
                            )

                            .variant(
                                    variant
                            )

                            .productNameSnapshot(
                                    product != null
                                            ? product.getName()
                                            : "Product"
                            )

                            .skuSnapshot(
                                    variant.getSku()
                            )

                            .sizeSnapshot(
                                    variant.getSize()
                            )

                            .colorSnapshot(
                                    variant.getColor()
                            )

                            .priceSnapshot(
                                    variant.getSellingPrice()
                            )

                            .quantity(
                                    quantity
                            )

                            .lineTotal(
                                    lineTotal
                            )

                            .build();


            orderItemRepository.save(
                    orderItem
            );
        }


        // =================================================
        // COUPON USAGE
        // =================================================

        if (
                coupon != null
        ) {

            couponService.recordUsage(
                    coupon,
                    userId,
                    order.getId()
            );
        }


        // =================================================
        // COD
        // =================================================

        if (
                request.getPaymentMethod() ==
                        PaymentMethod.COD
        ) {

            order.setStatus(
                    OrderStatus.PLACED
            );


            order.setPaymentStatus(
                    PaymentStatus.PENDING
            );
        }


        orderRepository.save(
                order
        );


        // =================================================
        // CLEAR CART
        // =================================================

        cartItemRepository
                .deleteByCartId(
                        cart.getId()
                );


        // Force database synchronization.

        entityManager.flush();

        entityManager.clear();


        // =================================================
        // FRESH ORDER
        // =================================================

        Order freshOrder =
                orderRepository
                        .findByIdAndUserId(
                                order.getId(),
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new OrderNotFoundException(
                                                "Created order could not be reloaded"
                                        )
                        );


        return OrderMapper
                .toDetailResponse(
                        freshOrder
                );
    }


    // =====================================================
    // CUSTOMER ORDER DETAIL
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrder(
            Long userId,
            Long orderId
    ) {

        Order order =
                orderRepository
                        .findByIdAndUserId(
                                orderId,
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new OrderNotFoundException(
                                                "Order not found"
                                        )
                        );


        return OrderMapper
                .toDetailResponse(
                        order
                );
    }


    // =====================================================
    // ADMIN ORDER DETAIL
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderForAdmin(
            Long orderId
    ) {

        Order order =
                orderRepository
                        .findById(
                                orderId
                        )
                        .orElseThrow(
                                () ->
                                        new OrderNotFoundException(
                                                "Order not found"
                                        )
                        );


        return OrderMapper
                .toDetailResponse(
                        order
                );
    }


    // =====================================================
    // CUSTOMER ORDER LIST
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getUserOrders(
            Long userId,
            Pageable pageable
    ) {

        Page<Order> orders =
                orderRepository
                        .findByUserId(
                                userId,
                                pageable
                        );


        return orders.map(
                OrderMapper::toResponse
        );
    }


    // =====================================================
    // ADMIN ORDER LIST
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(
            Pageable pageable
    ) {

        return orderRepository
                .findRecentOrders(
                        pageable
                )
                .map(
                        OrderMapper::toResponse
                );
    }


    // =====================================================
    // ADMIN UPDATE ORDER STATUS
    // =====================================================

    @Override
    @Transactional
    public OrderDetailResponse updateOrderStatus(
            Long orderId,
            OrderStatusRequest request
    ) {

        Order order =
                orderRepository
                        .findById(
                                orderId
                        )
                        .orElseThrow(
                                () ->
                                        new OrderNotFoundException(
                                                "Order not found"
                                        )
                        );


        if (
                request == null ||
                        request.getStatus() == null
        ) {

            throw new IllegalArgumentException(
                    "Order status is required"
            );
        }


        OrderStatus actualCurrent =
                order.getStatus();


        OrderStatus target =
                request.getStatus();


        // =================================================
        // LEGACY RETURN STATUS MIGRATION
        //
        // OLD SYSTEM:
        //
        // DELIVERED
        // -> RETURN_REQUESTED
        // -> REFUNDED
        //
        // NEW SYSTEM:
        //
        // Order remains DELIVERED.
        // ReturnOrder handles return lifecycle.
        // =================================================

        if (
                actualCurrent ==
                        OrderStatus.RETURN_REQUESTED ||
                        actualCurrent ==
                                OrderStatus.REFUNDED
        ) {

            order.setStatus(
                    OrderStatus.DELIVERED
            );


            orderRepository.save(
                    order
            );


            entityManager.flush();


            actualCurrent =
                    OrderStatus.DELIVERED;
        }


        // =================================================
        // PREVENT LEGACY RETURN STATUS
        // =================================================

        if (
                target ==
                        OrderStatus.RETURN_REQUESTED ||
                        target ==
                                OrderStatus.REFUNDED
        ) {

            throw new InvalidOrderStatusException(
                    "Return and refund statuses must be managed from Returns & Refunds"
            );
        }


        // =================================================
        // SAME STATUS
        // =================================================

        if (
                actualCurrent ==
                        target
        ) {

            return OrderMapper
                    .toDetailResponse(
                            order
                    );
        }


        // =================================================
        // ALLOWED NEXT STATUS
        // =================================================

        Set<OrderStatus> allowed =
                ALLOWED_TRANSITIONS
                        .getOrDefault(
                                actualCurrent,
                                Set.of()
                        );


        // =================================================
        // VALIDATE
        // =================================================

        if (
                !allowed.contains(
                        target
                )
        ) {

            throw new InvalidOrderStatusException(
                    "Cannot transition order from "
                            + actualCurrent
                            + " to "
                            + target
            );
        }


        // =================================================
        // CANCEL
        // =================================================

        if (
                target ==
                        OrderStatus.CANCELLED
        ) {

            releaseReservedStock(
                    order
            );
        }


        // =================================================
        // COD DELIVERED
        // =================================================

        if (
                target ==
                        OrderStatus.DELIVERED &&
                        order.getPaymentMethod() ==
                                PaymentMethod.COD
        ) {

            order.setPaymentStatus(
                    PaymentStatus.PAID
            );
        }


        // =================================================
        // UPDATE STATUS
        // =================================================

        order.setStatus(
                target
        );


        orderRepository.save(
                order
        );


        entityManager.flush();


        return OrderMapper
                .toDetailResponse(
                        order
                );
    }


    // =====================================================
    // CUSTOMER CANCEL ORDER
    // =====================================================

    @Override
    @Transactional
    public void cancelOrder(
            Long userId,
            Long orderId
    ) {

        Order order =
                orderRepository
                        .findByIdAndUserId(
                                orderId,
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new OrderNotFoundException(
                                                "Order not found"
                                        )
                        );


        if (
                order.getStatus() !=
                        OrderStatus.PLACED &&
                        order.getStatus() !=
                                OrderStatus.CONFIRMED
        ) {

            throw new InvalidOrderStatusException(
                    "Order can no longer be cancelled"
            );
        }


        releaseReservedStock(
                order
        );


        order.setStatus(
                OrderStatus.CANCELLED
        );


        orderRepository.save(
                order
        );
    }


    // =====================================================
    // RELEASE RESERVED STOCK
    // =====================================================

    private void releaseReservedStock(
            Order order
    ) {

        List<OrderItem> items =
                orderItemRepository
                        .findByOrderId(
                                order.getId()
                        );


        for (
                OrderItem item
                : items
        ) {

            if (
                    item.getVariant() != null
            ) {

                inventoryService
                        .releaseStock(
                                item
                                        .getVariant()
                                        .getId(),

                                item.getQuantity()
                        );
            }
        }
    }


    // =====================================================
    // ORDER NUMBER
    // =====================================================

    private String generateOrderNumber() {

        return "ORD"
                + System.currentTimeMillis();
    }
}