package com.ecommerce.service.impl;

import com.ecommerce.dto.request.CreateOrderRequest;
import com.ecommerce.dto.request.OrderStatusRequest;
import com.ecommerce.dto.response.OrderDetailResponse;
import com.ecommerce.dto.response.OrderResponse;
import com.ecommerce.entity.*;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.PaymentMethod;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.exception.InvalidOrderStatusException;
import com.ecommerce.exception.OrderNotFoundException;
import com.ecommerce.exception.ResourceAccessDeniedException;
import com.ecommerce.mapper.OrderMapper;
import com.ecommerce.repository.*;
import com.ecommerce.service.CouponService;
import com.ecommerce.service.InventoryService;
import com.ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;
    private final CouponService couponService;

    // Valid forward-only status transitions (Section 16 - Order Lifecycle)
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = Map.of(
            OrderStatus.PLACED, Set.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED),
            OrderStatus.CONFIRMED, Set.of(OrderStatus.PACKED, OrderStatus.CANCELLED),
            OrderStatus.PACKED, Set.of(OrderStatus.SHIPPED),
            OrderStatus.SHIPPED, Set.of(OrderStatus.OUT_FOR_DELIVERY),
            OrderStatus.OUT_FOR_DELIVERY, Set.of(OrderStatus.DELIVERED),
            OrderStatus.DELIVERED, Set.of(OrderStatus.RETURN_REQUESTED),
            OrderStatus.RETURN_REQUESTED, Set.of(OrderStatus.REFUNDED)
    );

    @Override
    @Transactional
    public OrderDetailResponse createOrder(Long userId, CreateOrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Address address = addressRepository.findByIdAndUserId(request.getAddressId(), userId)
                .orElseThrow(() -> new ResourceAccessDeniedException("Address not found or not owned by user"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found"));
        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        // Backend re-validates current price and stock — never trust frontend totals (Section 12/14)
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            ProductVariant variant = item.getVariant();
            if (!variant.isActive() || variant.getStockQuantity() < item.getQuantity()) {
                throw new com.ecommerce.exception.InsufficientStockException(
                        "Insufficient stock for SKU: " + variant.getSku());
            }
            subtotal = subtotal.add(variant.getSellingPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        BigDecimal discount = BigDecimal.ZERO;
        Coupon coupon = null;
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            coupon = couponService.validateCoupon(request.getCouponCode(), userId, subtotal);
            discount = couponService.calculateDiscount(coupon, subtotal);
        }

        BigDecimal shipping = subtotal.compareTo(BigDecimal.valueOf(999)) >= 0
                ? BigDecimal.ZERO : BigDecimal.valueOf(49);
        BigDecimal tax = BigDecimal.ZERO; // configure GST here if required
        BigDecimal grandTotal = subtotal.subtract(discount).add(shipping).add(tax);

        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .user(user)
                .status(OrderStatus.PLACED)
                .subtotal(subtotal)
                .discount(discount)
                .shippingCharge(shipping)
                .tax(tax)
                .grandTotal(grandTotal)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.PENDING)
                .coupon(coupon)
                .couponCode(coupon != null ? coupon.getCode() : null)
                .shippingFullName(address.getFullName())
                .shippingPhone(address.getPhone())
                .shippingAddressLine1(address.getAddressLine1())
                .shippingAddressLine2(address.getAddressLine2())
                .shippingCity(address.getCity())
                .shippingState(address.getState())
                .shippingPostalCode(address.getPostalCode())
                .shippingCountry(address.getCountry())
                .build();

        order = orderRepository.save(order);

        // Reserve stock and create immutable line-item snapshots
        for (CartItem item : cartItems) {
            ProductVariant variant = item.getVariant();
            inventoryService.reserveStock(variant.getId(), item.getQuantity());

            BigDecimal lineTotal = variant.getSellingPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(variant.getProduct())
                    .variant(variant)
                    .productNameSnapshot(variant.getProduct().getName())
                    .skuSnapshot(variant.getSku())
                    .sizeSnapshot(variant.getSize())
                    .colorSnapshot(variant.getColor())
                    .priceSnapshot(variant.getSellingPrice())
                    .quantity(item.getQuantity())
                    .lineTotal(lineTotal)
                    .build();
            orderItemRepository.save(orderItem);
        }

        if (coupon != null) {
            couponService.recordUsage(coupon, userId, order.getId());
        }

        // COD: confirm immediately with pending payment. Razorpay: payment record created separately.
        if (request.getPaymentMethod() == PaymentMethod.COD) {
            order.setStatus(OrderStatus.PLACED);
        }

        cartItemRepository.deleteByCartId(cart.getId());

        return OrderMapper.toDetailResponse(order);
    }

    @Override
    public OrderDetailResponse getOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));
        return OrderMapper.toDetailResponse(order);
    }

    @Override
    public OrderDetailResponse getOrderForAdmin(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));
        return OrderMapper.toDetailResponse(order);
    }

    @Override
    public Page<OrderResponse> getUserOrders(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable).map(OrderMapper::toResponse);
    }

    @Override
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findRecentOrders(pageable).map(OrderMapper::toResponse);
    }

    @Override
    @Transactional
    public OrderDetailResponse updateOrderStatus(Long orderId, OrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));

        OrderStatus current = order.getStatus();
        OrderStatus target = request.getStatus();

        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(target)) {
            throw new InvalidOrderStatusException(
                    "Cannot transition order from " + current + " to " + target);
        }

        if (target == OrderStatus.CANCELLED) {
            releaseReservedStock(order);
        }
        if (target == OrderStatus.DELIVERED && order.getPaymentMethod() == PaymentMethod.COD) {
            order.setPaymentStatus(PaymentStatus.PAID);
        }

        order.setStatus(target);
        return OrderMapper.toDetailResponse(order);
    }

    @Override
    @Transactional
    public void cancelOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PLACED && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new InvalidOrderStatusException("Order can no longer be cancelled");
        }

        releaseReservedStock(order);
        order.setStatus(OrderStatus.CANCELLED);
    }

    private void releaseReservedStock(Order order) {
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : items) {
            if (item.getVariant() != null) {
                inventoryService.releaseStock(item.getVariant().getId(), item.getQuantity());
            }
        }
    }

    private String generateOrderNumber() {
        return "ORD" + System.currentTimeMillis();
    }
}