package SCore.SCore.RabbitMq;

import SCore.SCore.model.Order;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MessageProducerService {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageProducerService.class);
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public void sendOrderCreatedMessage(Order order) {
        try {
            String orderJson = objectMapper.writeValueAsString(order);
            
            logger.info("Sending order created message for order: {}", order.getId());
            logger.debug("Order message content: {}", orderJson);
            
            rabbitTemplate.convertAndSend(
                SCore.SCore.config.RabbitMQConfig.ORDER_QUEUE,
                orderJson
            );
            
            logger.info("Order created message sent successfully for order: {}", order.getId());
            
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize order {} to JSON: {}", order.getId(), e.getMessage());
            throw new RuntimeException("Failed to send order message", e);
        } catch (Exception e) {
            logger.error("Failed to send order message for order {}: {}", order.getId(), e.getMessage());
            throw new RuntimeException("Failed to send order message", e);
        }
    }
    
    public void sendOrderStatusUpdateMessage(Order order, String statusUpdate) {
        try {
            String orderJson = objectMapper.writeValueAsString(order);
            
            logger.info("Sending order status update message for order: {} with status: {}", 
                       order.getId(), statusUpdate);
            
            rabbitTemplate.convertAndSend(
                SCore.SCore.config.RabbitMQConfig.ORDER_QUEUE,
                orderJson
            );
            
            logger.info("Order status update message sent successfully for order: {}", order.getId());
            
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize order {} to JSON: {}", order.getId(), e.getMessage());
            throw new RuntimeException("Failed to send order status update message", e);
        } catch (Exception e) {
            logger.error("Failed to send order status update message for order {}: {}", 
                        order.getId(), e.getMessage());
            throw new RuntimeException("Failed to send order status update message", e);
        }
    }
}
