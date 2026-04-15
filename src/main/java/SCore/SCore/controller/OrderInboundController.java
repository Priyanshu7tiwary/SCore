package SCore.SCore.controller;

import SCore.SCore.model.Order;
import SCore.SCore.enums.OrderStatus;
import SCore.SCore.service.DispatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import SCore.SCore.service.QRService;
import SCore.SCore.service.OrderService;
import SCore.SCore.RabbitMq.MessageProducerService;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderInboundController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderInboundController.class);
    
    @Autowired
    private DispatchService dispatchService;

    @Autowired
    private QRService qrService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private MessageProducerService messageProducerService;

    
    @PostMapping("/create")
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        try {
            if (order.getId() == null) {
                order.setId(UUID.randomUUID());
            }
            
            logger.info("Received new order: {}", order.getId());
            logger.info("Client ID: {}", order.getClientId());
            logger.info("Pickup Location: {}", order.getPickupLocationId());
            logger.info("Drop Location: {}", order.getDropLocationId());
            logger.info("Weight: {} kg", order.getWeight());
            logger.info("Package Type: {}", order.getPackageType());
            
            // Validate order using OrderService
            OrderService.ValidationResult validation = orderService.validateCompleteOrder(order);
            if (!validation.isValid()) {
                logger.warn("Order validation failed for order {}: {}", order.getId(), validation.getMessage());
                return ResponseEntity.badRequest().build();
            }
            
            Order processedOrder = dispatchService.processOrder(order);
            
            // Send message to RabbitMQ after successful order processing
            try {
                messageProducerService.sendOrderCreatedMessage(processedOrder);
                logger.info("Order creation message sent for order: {}", processedOrder.getId());
            } catch (Exception e) {
                logger.warn("Failed to send order creation message for order {}: {}", 
                           processedOrder.getId(), e.getMessage());
                // Continue with response even if message sending fails
            }
            
            if (processedOrder.getStatus() == OrderStatus.CONFIRMED) {
                return ResponseEntity.status(HttpStatus.CREATED).body(processedOrder);
            } else {
                return ResponseEntity.badRequest().body(processedOrder);
            }
            
        } catch (Exception e) {
            logger.error("Error processing order: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderStatus(@PathVariable UUID orderId) {
        Order order = dispatchService.getOrderStatus(orderId);
        if (order != null) {
            return ResponseEntity.ok(order);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable UUID orderId) {
        boolean cancelled = dispatchService.cancelOrder(orderId);
        if (cancelled) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/{orderId}/qr")
    public ResponseEntity<Map<String, Object>> getOrderQR(@PathVariable UUID orderId) {
        try {
            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                return ResponseEntity.notFound().build();
            }
            Map<String, Object> qrData = qrService.generateOrderQR(order);
            if (qrData != null) {
                return ResponseEntity.ok(qrData);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error generating QR for order {}: {}", orderId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    

}
