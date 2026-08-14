package com.ecommerce.service;

public interface ShipmentService {
    void createShipment(Long orderId, String courierName, String awbNumber, String trackingUrl);
    void markDelivered(Long orderId);
}