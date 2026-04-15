package SCore.SCore.service;

import SCore.SCore.model.Order;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class QRService {
    
    private static final Logger logger = LoggerFactory.getLogger(QRService.class);
    private static final int QR_WIDTH = 300;
    private static final int QR_HEIGHT = 300;
    
    public Map<String, Object> generateOrderQR(Order order) {
        try {
            String qrContent = createOrderQRContent(order);
            byte[] qrImage = generateQRImage(qrContent);
            String base64QR = Base64.getEncoder().encodeToString(qrImage);
            
            Map<String, Object> result = new HashMap<>();
            result.put("orderId", order.getId());
            result.put("qrContent", qrContent);
            result.put("qrImage", "data:image/png;base64," + base64QR);
            result.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            
            logger.info("Generated QR code for order: {}", order.getId());
            return result;
            
        } catch (Exception e) {
            logger.error("Error generating QR code for order {}: {}", order.getId(), e.getMessage());
            throw new RuntimeException("Failed to generate QR code", e);
        }
    }
    
    private String createOrderQRContent(Order order) {
        StringBuilder content = new StringBuilder();
        content.append("ORDER_ID:").append(order.getId()).append(";");
        content.append("CLIENT_ID:").append(order.getClientId()).append(";");
        content.append("PICKUP:").append(order.getPickupLocationId()).append(";");
        content.append("DROPOFF:").append(order.getDropLocationId()).append(";");
        content.append("STATUS:").append(order.getStatus()).append(";");
        content.append("WEIGHT:").append(order.getWeight()).append(";");
        content.append("PACKAGE_TYPE:").append(order.getPackageType()).append(";");
        content.append("CREATED:").append(order.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append(";");
        content.append("SYSTEM:SCORE").append(";");
        
        return content.toString();
    }
    
    private byte[] generateQRImage(String text) throws WriterException, IOException {
        QRCodeWriter qrWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrWriter.encode(text, BarcodeFormat.QR_CODE, QR_WIDTH, QR_HEIGHT);
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
        
        return outputStream.toByteArray();
    }
    
    public Map<String, Object> processQRContent(String qrContent) {
        Map<String, Object> parsedData = parseQRContent(qrContent);
        Map<String, Object> result = new HashMap<>();
        
        String type = (String) parsedData.get("TYPE");
        result.put("type", type);
        result.put("parsedData", parsedData);
        
        switch (type.toUpperCase()) {
            case "PICKUP":
                result.put("operation", "dispatch_scan");
                result.put("message", "Dispatch QR code detected");
                break;
            case "DROPOFF":
                result.put("operation", "dropoff_scan");
                result.put("message", "Dropoff QR code detected");
                break;
            default:
                result.put("operation", "unknown_scan");
                result.put("message", "Unknown QR code type");
        }
        
        return result;
    }
    
    public Map<String, Object> parseQRContent(String qrContent) {
        Map<String, Object> data = new HashMap<>();
        String[] parts = qrContent.split(";");
        
        for (String part : parts) {
            if (part.contains(":")) {
                String[] keyValue = part.split(":", 2);
                if (keyValue.length == 2) {
                    data.put(keyValue[0], keyValue[1]);
                }
            }
        }
        
        return data;
    }
    
    public Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        error.put("timestamp", java.time.LocalDateTime.now().toString());
        return error;
    }
}
