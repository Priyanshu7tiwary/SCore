package SCore.SCore.service;

import SCore.SCore.model.Order;
import SCore.SCore.dto.OrderStatusUpdate;
import SCore.SCore.enums.OrderStatus;
import SCore.SCore.repository.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class DispatchService {
    
    private static final Logger logger = LoggerFactory.getLogger(DispatchService.class);
    
    @Autowired
    private QRService qrService;
    
    @Autowired
    private OrderRepository orderRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public Order processOrder(Order order) {
        logger.info("Processing order: {}", order.getId());
        
        // TODO: Add actual order processing logic here
        order.setStatus(Order.OrderStatus.CONFIRMED);
        orderRepository.save(order);
        
        // Generate QR code for the order
        try {
            Map<String, Object> qrData = qrService.generateOrderQR(order);
            logger.info("Generated QR code for order: {}", order.getId());
        } catch (Exception e) {
            logger.warn("Failed to generate QR code for order {}: {}", order.getId(), e.getMessage());
        }
        
        logger.info("Order processed successfully: {}", order.getId());
        return order;
    }
    
    public Order getOrderStatus(UUID orderId) {
        return orderRepository.findById(orderId).orElse(null);
    }
    
    public boolean cancelOrder(UUID orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            if (order.getStatus() == Order.OrderStatus.PROCESSING || 
                order.getStatus() == Order.OrderStatus.CONFIRMED) {
                order.setStatus(Order.OrderStatus.CANCELLED);
                orderRepository.save(order);
                return true;
            }
        }
        return false;
    }
    
    public Order updateOrderStatus(OrderStatusUpdate statusUpdate) {
        Optional<Order> orderOpt = orderRepository.findById(statusUpdate.getOrderId());
        if (!orderOpt.isPresent()) {
            logger.warn("Order not found for status update: {}", statusUpdate.getOrderId());
            return null;
        }
        
        Order order = orderOpt.get();
        
        // TODO: Add actual status transition validation logic here
        Order.OrderStatus oldStatus = order.getStatus();
        Order.OrderStatus newStatus = statusUpdate.getNewStatus();
        
        order.setStatus(newStatus);
        orderRepository.save(order);
        
        logger.info("Order status updated: {} {} -> {}", 
                   statusUpdate.getOrderId(), oldStatus, newStatus);
        
        return order;
    }
    
    // TODO: Add validation logic here
    private boolean isValidStatusTransition(Order.OrderStatus from, Order.OrderStatus to) {
        return true; // Dummy implementation - always allow for now
    }
    
    // TODO: Add order validation logic here
    private boolean isValidOrder(Order order) {
        return true; // Dummy implementation - always valid for now
    }
    
    public Map<String, Object> getOrderQR(UUID orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            logger.warn("Order not found for QR generation: {}", orderId);
            return null;
        }
        
        try {
            return qrService.generateOrderQR(order);
        } catch (Exception e) {
            logger.error("Error generating QR for order {}: {}", orderId, e.getMessage());
            throw new RuntimeException("Failed to generate QR code", e);
        }
    }
    
    public Map<String, Object> generateDropoffQR(UUID orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            logger.warn("Order not found for dropoff QR generation: {}", orderId);
            return null;
        }
        
        try {
            return qrService.generateOrderQR(order.getDropLocationId(), order.getId().toString());
        } catch (Exception e) {
            logger.error("Error generating dropoff QR for order {}: {}", orderId, e.getMessage());
            throw new RuntimeException("Failed to generate dropoff QR code", e);
        }
    }
    
    @RabbitListener(queues = RabbitMQConfig.ORDER_QUEUE)
    public void consumeOrderMessage(String orderMessage) {
        logger.info("Received order message: {}", orderMessage);
        
        try {
            // Parse the JSON message to Order object
            Order order = objectMapper.readValue(orderMessage, Order.class);
            
            // Dummy consumer function - handle the order message
            dummyOrderMessageHandler(order);
            
        } catch (Exception e) {
            logger.error("Error processing order message: {}", e.getMessage());
            // In a real application, you might want to implement retry logic or move to a dead letter queue
        }
    }
    
    // Dummy function to handle order messages - can be expanded later
    private void dummyOrderMessageHandler(Order order) {
        logger.info("=== DUMMY ORDER MESSAGE HANDLER ===");
        logger.info("Processing order message for order ID: {}", order.getId());
        logger.info("Client ID: {}", order.getClientId());
        logger.info("Pickup Location.java: {}", order.getPickupLocationId());
        logger.info("Drop Location.java: {}", order.getDropLocationId());
        logger.info("Order Status: {}", order.getStatus());
        logger.info("Weight: {} kg", order.getWeight());
        logger.info("Package Type: {}", order.getPackageType());
        logger.info("Created At: {}", order.getCreatedAt());
        
        // Set order status to CONFIRMED when received from queue
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        logger.info("Order status updated to CONFIRMED for order: {}", order.getId());
        
        // Dummy processing logic - can be expanded with real business logic
        if (order.getStatus() == Order.OrderStatus.CONFIRMED) {
            logger.info("Order is confirmed - ready for dispatch processing");
            // TODO: Add real dispatch logic here
        } else {
            logger.info("Order status is {} - no immediate action needed", order.getStatus());
        }
        
        logger.info("=== END DUMMY ORDER MESSAGE HANDLER ===");
    }
}
