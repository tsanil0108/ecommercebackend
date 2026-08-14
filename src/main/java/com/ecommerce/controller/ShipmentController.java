package com.ecommerce.controller;

import com.ecommerce.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;

    @PostMapping("/{orderId}")
    public ResponseEntity<?> create(@PathVariable Long orderId,
                                    @RequestParam String courierName,
                                    @RequestParam String awbNumber,
                                    @RequestParam(required = false) String trackingUrl) {
        shipmentService.createShipment(orderId, courierName, awbNumber, trackingUrl);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{orderId}/delivered")
    public ResponseEntity<?> markDelivered(@PathVariable Long orderId) {
        shipmentService.markDelivered(orderId);
        return ResponseEntity.ok().build();
    }
}