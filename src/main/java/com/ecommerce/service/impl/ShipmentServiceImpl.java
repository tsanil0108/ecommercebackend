package com.ecommerce.service.impl;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Shipment;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.ShipmentStatus;
import com.ecommerce.repository.OrderItemRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ShipmentRepository;
import com.ecommerce.service.InventoryService;
import com.ecommerce.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShipmentServiceImpl implements ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final InventoryService inventoryService;

    @Override
    @Transactional
    public void createShipment(Long orderId, String courierName, String awbNumber, String trackingUrl) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        Shipment shipment = Shipment.builder()
                .order(order)
                .courierName(courierName)
                .awbNumber(awbNumber)
                .trackingUrl(trackingUrl)
                .status(ShipmentStatus.SHIPPED)
                .shippedAt(LocalDateTime.now())
                .build();

        shipmentRepository.save(shipment);
        order.setStatus(OrderStatus.SHIPPED);
    }

    @Override
    @Transactional
    public void markDelivered(Long orderId) {
        Shipment shipment = shipmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found for order"));

        shipment.setStatus(ShipmentStatus.DELIVERED);
        shipment.setDeliveredAt(LocalDateTime.now());
        shipment.getOrder().setStatus(OrderStatus.DELIVERED);

        List<OrderItem> items = orderItemRepository.findByOrderId(shipment.getOrder().getId());
        for (OrderItem item : items) {
            if (item.getVariant() != null) {
                inventoryService.deductStock(item.getVariant().getId(), item.getQuantity());
            }
        }
    }
}