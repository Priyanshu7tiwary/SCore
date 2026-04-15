package SCore.SCore.controller;

import SCore.SCore.model.Order;
import SCore.SCore.service.OrderService;
import SCore.SCore.service.QRService;
import SCore.SCore.enums.OrderStatus;
import SCore.SCore.mapper.DummyObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/qr")
@CrossOrigin(origins = "*")
public class QRScanController {
    
    private static final Logger logger = LoggerFactory.getLogger(QRScanController.class);
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private QRService qrService;
    
    // Dummy ObjectMapper for now - just a placeholder
    private final DummyObjectMapper dummyObjectMapper = new DummyObjectMapper();
    
    @GetMapping("/scan")
    public ResponseEntity<Map<String, Object>> scanQR(@RequestBody Map<String, String> scanRequest) {
        try {
            String qrContent = scanRequest.get("qrContent");
            if (qrContent == null || qrContent.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(qrService.createErrorResponse("QR content is required"));
            }
            logger.info("Processing QR scan with content: {}", qrContent);
            Map<String, Object> scanResult = qrService.processQRContent(qrContent);
            return ResponseEntity.ok(scanResult);
            
        } catch (Exception e) {
            logger.error("Error processing QR scan: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(qrService.createErrorResponse("Failed to process QR scan: " + e.getMessage()));
        }
    }
    
    @PostMapping("/scan/dispatch")
    public ResponseEntity<Map<String, Object>> scanDispatchQR(@RequestBody Map<String, String> scanRequest) {
        try {
            String qrContent = scanRequest.get("qrContent");
            if (qrContent == null || qrContent.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(qrService.createErrorResponse("QR content is required"));
            }
            
            logger.info("Processing dispatch QR scan: {}", qrContent);
            
            Map<String, Object> parsedData = qrService.parseQRContent(qrContent);
            String type = (String) parsedData.get("TYPE");
            
            if (!"PICKUP".equalsIgnoreCase(type)) {
                return ResponseEntity.badRequest().body(qrService.createErrorResponse("Invalid QR type for dispatch operation"));
            }
            
            String orderId = (String) parsedData.get("ORDER");
            String locationId = (String) parsedData.get("LOCATION");
            
            // Validate order exists
            Order order = orderService.getOrderById(UUID.fromString(orderId));
            if (order == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Validate pickup location matches
            if (!locationId.equals(order.getPickupLocationId())) {
                return ResponseEntity.badRequest().body(qrService.createErrorResponse("Dispatch location mismatch"));
            }
            
            // Update order status to PICKED when pickup QR is scanned
            order.setStatus(OrderStatus.PICKED);
            orderService.updateOrder(order);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("orderId", orderId);
            result.put("locationId", locationId);
            result.put("orderStatus", order.getStatus().toString());
            result.put("message", "Dispatch QR validated successfully and order status updated to PICKED");
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Error processing dispatch QR scan: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(qrService.createErrorResponse("Failed to process dispatch QR scan: " + e.getMessage()));
        }
    }
    
    @PostMapping("/scan/dropoff")
    public ResponseEntity<Map<String, Object>> scanDropoffQR(@RequestBody Map<String, String> scanRequest) {
        try {
            String qrContent = scanRequest.get("qrContent");
            if (qrContent == null || qrContent.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(qrService.createErrorResponse("QR content is required"));
            }
            
            logger.info("Processing dropoff QR scan: {}", qrContent);
            
            Map<String, Object> parsedData = qrService.parseQRContent(qrContent);
            String type = (String) parsedData.get("TYPE");
            
            if (!"DROPOFF".equalsIgnoreCase(type)) {
                return ResponseEntity.badRequest().body(qrService.createErrorResponse("Invalid QR type for dropoff operation"));
            }
            
            String orderId = (String) parsedData.get("ORDER");
            String locationId = (String) parsedData.get("LOCATION");
            
            // Validate order exists
            Order order = orderService.getOrderById(UUID.fromString(orderId));
            if (order == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Validate dropoff location matches
            if (!locationId.equals(order.getDropLocationId())) {
                return ResponseEntity.badRequest().body(qrService.createErrorResponse("Dropoff location mismatch"));
            }
            
            // Update order status to DROPPED when dropoff QR is scanned
            order.setStatus(OrderStatus.DROPPED);
            orderService.updateOrder(order);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("orderId", orderId);
            result.put("locationId", locationId);
            result.put("orderStatus", order.getStatus().toString());
            result.put("message", "Dropoff QR validated successfully and order status updated to DROPPED");
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Error processing dropoff QR scan: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(qrService.createErrorResponse("Failed to process dropoff QR scan: " + e.getMessage()));
        }
    }
    
    @PostMapping("/cancel")
    public ResponseEntity<Map<String, Object>> cancelOrder(@RequestBody Map<String, String> cancelRequest) {
        try {
            String orderId = cancelRequest.get("orderId");
            if (orderId == null || orderId.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(qrService.createErrorResponse("Order ID is required"));
            }
            
            logger.info("Cancelling order: {}", orderId);
            Order order = orderService.getOrderById(UUID.fromString(orderId));
            if (order == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Update order status to CANCELLED
            order.setStatus(OrderStatus.CANCELLED);
            orderService.updateOrder(order);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("orderId", orderId);
            result.put("orderStatus", order.getStatus().toString());
            result.put("message", "Order cancelled successfully");
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Error cancelling order: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(qrService.createErrorResponse("Failed to cancel order: " + e.getMessage()));
        }
    }
    
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateQR(@RequestBody Map<String, String> scanRequest) {
        try {
            String qrContent = scanRequest.get("qrContent");
            String expectedType = scanRequest.get("expectedType");
            
            if (qrContent == null || qrContent.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(qrService.createErrorResponse("QR content is required"));
            }
            
            logger.info("Validating QR with expected type: {}", expectedType);
            
            Map<String, Object> parsedData = qrService.parseQRContent(qrContent);
            String actualType = (String) parsedData.get("TYPE");
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("valid", expectedType == null || expectedType.equalsIgnoreCase(actualType));
            result.put("type", actualType);
            result.put("parsedData", parsedData);
            
            if (expectedType != null && !expectedType.equalsIgnoreCase(actualType)) {
                result.put("message", String.format("QR type mismatch. Expected: %s, Actual: %s", expectedType, actualType));
            } else {
                result.put("message", "QR validation successful");
            }
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Error validating QR: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(qrService.createErrorResponse("Failed to validate QR: " + e.getMessage()));
        }
    }
    
        


}
