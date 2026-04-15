package SCore.SCore.service;

import SCore.SCore.model.Order;
import SCore.SCore.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    @Autowired
    private OrderRepository orderRepository;
    
    public Order getOrderById(UUID orderId) {
        logger.debug("Fetching order by ID: {}", orderId);
        Optional<Order> order = orderRepository.findById(orderId);
        
        if (order.isPresent()) {
            logger.info("Order found: {}", orderId);
            return order.get();
        } else {
            logger.warn("Order not found: {}", orderId);
            return null;
        }
    }
    
    public Order saveOrder(Order order) {
        logger.info("Saving order: {}", order.getId());
        return orderRepository.save(order);
    }
    
    public boolean deleteOrder(UUID orderId) {
        logger.info("Deleting order: {}", orderId);
        if (orderRepository.existsById(orderId)) {
            orderRepository.deleteById(orderId);
            return true;
        }
        return false;
    }
    
    public boolean orderExists(UUID orderId) {
        return orderRepository.existsById(orderId);
    }
    
    public List<Order> getAllOrders() {
        logger.debug("Fetching all orders");
        return orderRepository.findAll();
    }
    
    public Order updateOrder(Order order) {
        logger.info("Updating order: {}", order.getId());
        preUpdate(order);
        return orderRepository.save(order);
    }
    
    // Business logic methods moved from Order model
    public void preUpdate(Order order) {
        order.setUpdatedAt(java.time.LocalDateTime.now());
    }
    
    public void markAsPickedUp(Order order) {
        order.setActualPickupTime(java.time.LocalDateTime.now());
        order.setStatus(OrderStatus.PICKED);
        orderRepository.save(order);
    }
    
    public void markAsDropped(Order order) {
        order.setActualDropTime(java.time.LocalDateTime.now());
        order.setStatus(OrderStatus.DROPPED);
        orderRepository.save(order);
    }
    
    public void markAsCancelled(Order order) {
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }
    
    public boolean isCompleted(Order order) {
        return order.getStatus() == OrderStatus.DROPPED || order.getStatus() == OrderStatus.CANCELLED;
    }
    
    public boolean isInProgress(Order order) {
        return order.getStatus() == OrderStatus.CONFIRMED || order.getStatus() == OrderStatus.PICKED;
    }
    
    // Validation methods moved from ValidationService
    public ValidationResult validateOrder(Order order) {
        logger.debug("Validating order: {}", order.getId());
        // TODO: Implement actual validation logic
        return ValidationResult.valid();
    }
    
    public ValidationResult validateOrderLocation(Order order) {
        logger.debug("Validating order location for order: {}", order.getId());
        // TODO: Implement actual location validation logic
        if (order.getPickupLocationId() == null || order.getPickupLocationId().isEmpty()) {
            return ValidationResult.invalid("Pickup location ID is required");
        }
        
        if (order.getDropLocationId() == null || order.getDropLocationId().isEmpty()) {
            return ValidationResult.invalid("Drop location ID is required");
        }
        
        return ValidationResult.valid();
    }
    
    public ValidationResult validateOrderWeight(Order order) {
        logger.debug("Validating order weight for order: {}", order.getId());
        // TODO: Implement actual weight validation logic
        if (order.getWeight() == null) {
            return ValidationResult.invalid("Weight is required");
        }
        
        if (order.getWeight() <= 0) {
            return ValidationResult.invalid("Weight must be greater than 0");
        }
        
        if (order.getWeight() > 1000) {
            return ValidationResult.invalid("Weight exceeds maximum limit of 1000 kg");
        }
        
        return ValidationResult.valid();
    }
    
    public ValidationResult validateOrderTiming(Order order) {
        logger.debug("Validating order timing for order: {}", order.getId());
        // TODO: Implement actual timing validation logic
        if (order.getEstimatedPickupTime() == null) {
            return ValidationResult.invalid("Estimated pickup time is required");
        }
        
        if (order.getEstimatedDropTime() == null) {
            return ValidationResult.invalid("Estimated drop time is required");
        }
        
        if (order.getEstimatedDropTime().isBefore(order.getEstimatedPickupTime())) {
            return ValidationResult.invalid("Drop time must be after pickup time");
        }
        
        return ValidationResult.valid();
    }
    
    public ValidationResult validateOrderStatus(Order order) {
        logger.debug("Validating order status for order: {}", order.getId());
        // TODO: Implement actual status validation logic
        if (order.getStatus() == null) {
            return ValidationResult.invalid("Order status is required");
        }
        
        return ValidationResult.valid();
    }
    
    public ValidationResult validateCompleteOrder(Order order) {
        logger.info("Performing complete validation for order: {}", order.getId());
        ValidationResult result = ValidationResult.valid();
        
        result = result.and(validateOrderLocation(order));
        result = result.and(validateOrderWeight(order));
        result = result.and(validateOrderTiming(order));
        result = result.and(validateOrderStatus(order));
        
        if (result.isValid()) {
            logger.info("Order validation passed: {}", order.getId());
        } else {
            logger.warn("Order validation failed for order {}: {}", order.getId(), result.getMessage());
        }
        
        return result;
    }
    
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        
        private ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }
        
        public static ValidationResult valid() {
            return new ValidationResult(true, null);
        }
        
        public static ValidationResult invalid(String message) {
            return new ValidationResult(false, message);
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getMessage() {
            return message;
        }
        
        public ValidationResult and(ValidationResult other) {
            if (!this.valid) {
                return this;
            }
            return other;
        }
    }
}
