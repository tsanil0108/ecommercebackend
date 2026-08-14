package com.ecommerce.service.impl;

import com.ecommerce.dto.request.ReturnRequest;
import com.ecommerce.dto.response.ReturnResponse;
import com.ecommerce.entity.*;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.ReturnStatus;
import com.ecommerce.exception.OrderNotFoundException;
import com.ecommerce.exception.ResourceAccessDeniedException;
import com.ecommerce.repository.*;
import com.ecommerce.service.ReturnService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReturnServiceImpl implements ReturnService {

    private final ReturnOrderRepository returnOrderRepository;
    private final ReturnItemRepository returnItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ReturnResponse requestReturn(Long userId, ReturnRequest request) {
        Order order = orderRepository.findByIdAndUserId(request.getOrderId(), userId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new ResourceAccessDeniedException("Only delivered orders can be returned");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        ReturnOrder returnOrder = ReturnOrder.builder()
                .order(order)
                .user(user)
                .reason(request.getReason())
                .status(ReturnStatus.REQUESTED)
                .build();
        returnOrder = returnOrderRepository.save(returnOrder);

        for (ReturnRequest.ReturnItemRequest itemReq : request.getItems()) {
            OrderItem orderItem = orderItemRepository.findById(itemReq.getOrderItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Order item not found"));

            returnItemRepository.save(ReturnItem.builder()
                    .returnOrder(returnOrder)
                    .orderItem(orderItem)
                    .quantity(itemReq.getQuantity())
                    .reason(itemReq.getReason())
                    .build());
        }

        order.setStatus(OrderStatus.RETURN_REQUESTED);

        return toResponse(returnOrder);
    }

    @Override
    @Transactional
    public ReturnResponse updateReturnStatus(Long returnId, ReturnStatus status) {
        ReturnOrder returnOrder = returnOrderRepository.findById(returnId)
                .orElseThrow(() -> new IllegalArgumentException("Return not found"));

        returnOrder.setStatus(status);

        if (status == ReturnStatus.REFUNDED) {
            returnOrder.getOrder().setStatus(OrderStatus.REFUNDED);
        }

        return toResponse(returnOrder);
    }

    private ReturnResponse toResponse(ReturnOrder returnOrder) {
        List<ReturnItem> items = returnItemRepository.findByReturnOrderId(returnOrder.getId());
        List<ReturnResponse.ReturnItemResponse> itemResponses = items.stream()
                .map(ri -> ReturnResponse.ReturnItemResponse.builder()
                        .orderItemId(ri.getOrderItem().getId())
                        .productName(ri.getOrderItem().getProductNameSnapshot())
                        .quantity(ri.getQuantity())
                        .reason(ri.getReason())
                        .build())
                .collect(Collectors.toList());

        return ReturnResponse.builder()
                .id(returnOrder.getId())
                .orderId(returnOrder.getOrder().getId())
                .status(returnOrder.getStatus())
                .reason(returnOrder.getReason())
                .refundAmount(returnOrder.getRefundAmount())
                .createdAt(returnOrder.getCreatedAt())
                .items(itemResponses)
                .build();
    }
}