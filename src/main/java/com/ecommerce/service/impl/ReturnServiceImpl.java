package com.ecommerce.service.impl;

import com.ecommerce.dto.request.ReturnRequest;
import com.ecommerce.dto.response.ReturnResponse;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.ReturnItem;
import com.ecommerce.entity.ReturnOrder;
import com.ecommerce.entity.User;

import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.ReturnStatus;

import com.ecommerce.exception.OrderNotFoundException;
import com.ecommerce.exception.ResourceAccessDeniedException;

import com.ecommerce.repository.OrderItemRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ReturnItemRepository;
import com.ecommerce.repository.ReturnOrderRepository;
import com.ecommerce.repository.UserRepository;

import com.ecommerce.service.ReturnService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class ReturnServiceImpl
        implements ReturnService {

    private final ReturnOrderRepository
            returnOrderRepository;

    private final ReturnItemRepository
            returnItemRepository;

    private final OrderRepository
            orderRepository;

    private final OrderItemRepository
            orderItemRepository;

    private final UserRepository
            userRepository;


    // =====================================================
    // STATUSES WHICH CONSUME RETURNABLE QUANTITY
    // =====================================================

    private static final Set<ReturnStatus>
            ACTIVE_OR_COMPLETED_STATUSES =
            EnumSet.of(
                    ReturnStatus.REQUESTED,
                    ReturnStatus.APPROVED,
                    ReturnStatus.PICKUP_SCHEDULED,
                    ReturnStatus.PICKED_UP,
                    ReturnStatus.RECEIVED,
                    ReturnStatus.REFUND_PROCESSING,
                    ReturnStatus.REFUNDED
            );


    // =====================================================
    // CUSTOMER - REQUEST RETURN
    // =====================================================

    @Override
    @Transactional
    public ReturnResponse requestReturn(
            Long userId,
            ReturnRequest request
    ) {

        if (
                request == null ||
                        request.getOrderId() == null
        ) {
            throw new IllegalArgumentException(
                    "Order ID is required"
            );
        }


        if (
                request.getReason() == null ||
                        request.getReason().isBlank()
        ) {
            throw new IllegalArgumentException(
                    "Return reason is required"
            );
        }


        if (
                request.getItems() == null ||
                        request.getItems().isEmpty()
        ) {
            throw new IllegalArgumentException(
                    "Select at least one item to return"
            );
        }


        // =================================================
        // ORDER
        // =================================================

        Order order =
                orderRepository
                        .findByIdAndUserId(
                                request.getOrderId(),
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new OrderNotFoundException(
                                                "Order not found"
                                        )
                        );


        /*
         * IMPORTANT:
         *
         * Original order must remain DELIVERED.
         *
         * Return lifecycle is stored separately
         * in ReturnOrder.
         */

        if (
                order.getStatus() !=
                        OrderStatus.DELIVERED
        ) {
            throw new ResourceAccessDeniedException(
                    "Only delivered orders can be returned"
            );
        }


        User user =
                userRepository
                        .findById(
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "User not found"
                                        )
                        );


        // =================================================
        // CREATE RETURN HEADER
        // =================================================

        ReturnOrder returnOrder =
                ReturnOrder
                        .builder()

                        .order(
                                order
                        )

                        .user(
                                user
                        )

                        .reason(
                                request
                                        .getReason()
                                        .trim()
                        )

                        .status(
                                ReturnStatus.REQUESTED
                        )

                        .refundAmount(
                                BigDecimal.ZERO
                        )

                        .build();


        returnOrder =
                returnOrderRepository
                        .save(
                                returnOrder
                        );


        BigDecimal refundAmount =
                BigDecimal.ZERO;


        // =================================================
        // RETURN ITEMS
        // =================================================

        for (
                ReturnRequest.ReturnItemRequest
                        itemRequest
                : request.getItems()
        ) {

            if (
                    itemRequest.getQuantity() == null ||
                            itemRequest.getQuantity() <= 0
            ) {
                throw new IllegalArgumentException(
                        "Return quantity must be at least 1"
                );
            }


            OrderItem orderItem =
                    orderItemRepository
                            .findById(
                                    itemRequest
                                            .getOrderItemId()
                            )
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "Order item not found: "
                                                            + itemRequest
                                                            .getOrderItemId()
                                            )
                            );


            // =============================================
            // SECURITY:
            // ORDER ITEM MUST BELONG TO THIS ORDER
            // =============================================

            if (
                    orderItem.getOrder() == null ||
                            !orderItem
                                    .getOrder()
                                    .getId()
                                    .equals(
                                            order.getId()
                                    )
            ) {

                throw new ResourceAccessDeniedException(
                        "Selected item does not belong to this order"
                );
            }


            int purchasedQuantity =
                    orderItem.getQuantity() != null
                            ? orderItem.getQuantity()
                            : 0;


            // =============================================
            // PREVIOUS RETURNED / ACTIVE QTY
            // =============================================

            int previouslyReturnedQuantity =
                    calculatePreviouslyReturnedQuantity(
                            orderItem.getId()
                    );


            int remainingReturnableQuantity =
                    purchasedQuantity -
                            previouslyReturnedQuantity;


            if (
                    itemRequest.getQuantity() >
                            remainingReturnableQuantity
            ) {

                throw new IllegalArgumentException(
                        "Only "
                                + remainingReturnableQuantity
                                + " unit(s) can still be returned for "
                                + orderItem
                                .getProductNameSnapshot()
                );
            }


            BigDecimal unitPrice =
                    orderItem.getPriceSnapshot() != null
                            ? orderItem.getPriceSnapshot()
                            : BigDecimal.ZERO;


            BigDecimal itemRefund =
                    unitPrice.multiply(
                            BigDecimal.valueOf(
                                    itemRequest
                                            .getQuantity()
                            )
                    );


            refundAmount =
                    refundAmount.add(
                            itemRefund
                    );


            ReturnItem returnItem =
                    ReturnItem
                            .builder()

                            .returnOrder(
                                    returnOrder
                            )

                            .orderItem(
                                    orderItem
                            )

                            .quantity(
                                    itemRequest
                                            .getQuantity()
                            )

                            .reason(
                                    itemRequest.getReason() != null
                                            ? itemRequest
                                              .getReason()
                                              .trim()
                                            : null
                            )

                            .build();


            returnItemRepository
                    .save(
                            returnItem
                    );
        }


        // =================================================
        // REFUND AMOUNT
        // =================================================

        returnOrder.setRefundAmount(
                refundAmount
        );


        returnOrderRepository.save(
                returnOrder
        );


        /*
         * DO NOT:
         *
         * order.setStatus(RETURN_REQUESTED)
         *
         * Order remains DELIVERED.
         */


        return toResponse(
                returnOrder
        );
    }


    // =====================================================
    // CUSTOMER - MY RETURNS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public Page<ReturnResponse> getMyReturns(
            Long userId,
            Pageable pageable
    ) {

        return returnOrderRepository
                .findByUserIdOrderByCreatedAtDesc(
                        userId,
                        pageable
                )
                .map(
                        this::toResponse
                );
    }


    // =====================================================
    // CUSTOMER - RETURN DETAIL
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public ReturnResponse getMyReturn(
            Long userId,
            Long returnId
    ) {

        ReturnOrder returnOrder =
                returnOrderRepository
                        .findByIdAndUserId(
                                returnId,
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Return request not found"
                                        )
                        );


        return toResponse(
                returnOrder
        );
    }


    // =====================================================
    // ADMIN - LIST
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public Page<ReturnResponse> getAllReturns(
            ReturnStatus status,
            Pageable pageable
    ) {

        if (
                status != null
        ) {

            return returnOrderRepository
                    .findByStatus(
                            status,
                            pageable
                    )
                    .map(
                            this::toResponse
                    );
        }


        return returnOrderRepository
                .findAllByOrderByCreatedAtDesc(
                        pageable
                )
                .map(
                        this::toResponse
                );
    }


    // =====================================================
    // ADMIN - DETAIL
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public ReturnResponse getReturnForAdmin(
            Long returnId
    ) {

        ReturnOrder returnOrder =
                returnOrderRepository
                        .findById(
                                returnId
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Return request not found"
                                        )
                        );


        return toResponse(
                returnOrder
        );
    }


    // =====================================================
    // ADMIN - UPDATE STATUS
    // =====================================================

    @Override
    @Transactional
    public ReturnResponse updateReturnStatus(
            Long returnId,
            ReturnStatus newStatus
    ) {

        if (
                newStatus == null
        ) {
            throw new IllegalArgumentException(
                    "Return status is required"
            );
        }


        ReturnOrder returnOrder =
                returnOrderRepository
                        .findById(
                                returnId
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Return request not found"
                                        )
                        );


        ReturnStatus currentStatus =
                returnOrder.getStatus();


        if (
                currentStatus ==
                        newStatus
        ) {

            return toResponse(
                    returnOrder
            );
        }


        // =================================================
        // VALIDATE STATUS FLOW
        // =================================================

        if (
                !isValidTransition(
                        currentStatus,
                        newStatus
                )
        ) {

            throw new IllegalArgumentException(
                    "Invalid return status transition: "
                            + currentStatus
                            + " -> "
                            + newStatus
            );
        }


        returnOrder.setStatus(
                newStatus
        );


        returnOrderRepository.save(
                returnOrder
        );


        /*
         * IMPORTANT:
         *
         * Even after REFUNDED,
         * original Order remains DELIVERED.
         *
         * Partial-return safe.
         */


        return toResponse(
                returnOrder
        );
    }


    // =====================================================
    // PREVIOUS RETURN QUANTITY
    // =====================================================

    private int calculatePreviouslyReturnedQuantity(
            Long orderItemId
    ) {

        List<ReturnItem> previousItems =
                returnItemRepository
                        .findByOrderItemId(
                                orderItemId
                        );


        return previousItems
                .stream()

                .filter(
                        item ->
                                item.getReturnOrder() != null
                )

                .filter(
                        item ->
                                ACTIVE_OR_COMPLETED_STATUSES
                                        .contains(
                                                item
                                                        .getReturnOrder()
                                                        .getStatus()
                                        )
                )

                .mapToInt(
                        item ->
                                item.getQuantity() != null
                                        ? item.getQuantity()
                                        : 0
                )

                .sum();
    }


    // =====================================================
    // STATUS TRANSITION
    // =====================================================

    private boolean isValidTransition(
            ReturnStatus current,
            ReturnStatus target
    ) {

        if (
                current ==
                        ReturnStatus.REQUESTED
        ) {

            return target ==
                    ReturnStatus.APPROVED
                    ||
                    target ==
                            ReturnStatus.REJECTED;
        }


        if (
                current ==
                        ReturnStatus.APPROVED
        ) {

            return target ==
                    ReturnStatus.PICKUP_SCHEDULED;
        }


        if (
                current ==
                        ReturnStatus.PICKUP_SCHEDULED
        ) {

            return target ==
                    ReturnStatus.PICKED_UP;
        }


        if (
                current ==
                        ReturnStatus.PICKED_UP
        ) {

            return target ==
                    ReturnStatus.RECEIVED;
        }


        if (
                current ==
                        ReturnStatus.RECEIVED
        ) {

            return target ==
                    ReturnStatus.REFUND_PROCESSING
                    ||
                    target ==
                            ReturnStatus.REJECTED;
        }


        if (
                current ==
                        ReturnStatus.REFUND_PROCESSING
        ) {

            return target ==
                    ReturnStatus.REFUNDED;
        }


        return false;
    }


    // =====================================================
    // MAPPER
    // =====================================================

    private ReturnResponse toResponse(
            ReturnOrder returnOrder
    ) {

        List<ReturnItem> items =
                returnItemRepository
                        .findByReturnOrderId(
                                returnOrder.getId()
                        );


        List<ReturnResponse.ReturnItemResponse>
                itemResponses =
                items
                        .stream()
                        .map(
                                item -> {

                                    OrderItem orderItem =
                                            item.getOrderItem();


                                    BigDecimal unitPrice =
                                            orderItem != null &&
                                                    orderItem.getPriceSnapshot() != null
                                                    ? orderItem.getPriceSnapshot()
                                                    : BigDecimal.ZERO;


                                    BigDecimal itemRefund =
                                            unitPrice.multiply(
                                                    BigDecimal.valueOf(
                                                            item.getQuantity() != null
                                                                    ? item.getQuantity()
                                                                    : 0
                                                    )
                                            );


                                    return ReturnResponse
                                            .ReturnItemResponse
                                            .builder()

                                            .returnItemId(
                                                    item.getId()
                                            )

                                            .orderItemId(
                                                    orderItem != null
                                                            ? orderItem.getId()
                                                            : null
                                            )

                                            .productId(
                                                    orderItem != null &&
                                                            orderItem.getProduct() != null
                                                            ? orderItem
                                                              .getProduct()
                                                              .getId()
                                                            : null
                                            )

                                            .productName(
                                                    orderItem != null
                                                            ? orderItem
                                                              .getProductNameSnapshot()
                                                            : null
                                            )

                                            .sku(
                                                    orderItem != null
                                                            ? orderItem
                                                              .getSkuSnapshot()
                                                            : null
                                            )

                                            .size(
                                                    orderItem != null
                                                            ? orderItem
                                                              .getSizeSnapshot()
                                                            : null
                                            )

                                            .color(
                                                    orderItem != null
                                                            ? orderItem
                                                              .getColorSnapshot()
                                                            : null
                                            )

                                            .purchasedQuantity(
                                                    orderItem != null
                                                            ? orderItem
                                                              .getQuantity()
                                                            : 0
                                            )

                                            .quantity(
                                                    item.getQuantity()
                                            )

                                            .unitPrice(
                                                    unitPrice
                                            )

                                            .refundAmount(
                                                    itemRefund
                                            )

                                            .reason(
                                                    item.getReason()
                                            )

                                            .build();
                                }
                        )
                        .toList();


        Order order =
                returnOrder.getOrder();


        User user =
                returnOrder.getUser();


        return ReturnResponse
                .builder()

                .id(
                        returnOrder.getId()
                )

                .orderId(
                        order != null
                                ? order.getId()
                                : null
                )

                .orderNumber(
                        order != null
                                ? order.getOrderNumber()
                                : null
                )

                .userId(
                        user != null
                                ? user.getId()
                                : null
                )

                .customerName(
                        user != null
                                ? user.getName()
                                : null
                )

                .customerEmail(
                        user != null
                                ? user.getEmail()
                                : null
                )

                .status(
                        returnOrder.getStatus()
                )

                .reason(
                        returnOrder.getReason()
                )

                .refundAmount(
                        returnOrder.getRefundAmount()
                )

                .createdAt(
                        returnOrder.getCreatedAt()
                )

                .updatedAt(
                        returnOrder.getUpdatedAt()
                )

                .items(
                        itemResponses
                )

                .build();
    }
}