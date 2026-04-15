package SCore.SCore.model;

import SCore.SCore.enums.OrderStatus;
import SCore.SCore.enums.Priority;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;


@Entity
@Table(name = "orders")
@Data
@AllArgsConstructor
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "client_id", nullable = false)
    private String clientId;
    
    @Column(name = "pickup_location_id", nullable = false)
    private String pickupLocationId;
    
    @Column(name = "drop_location_id", nullable = false)
    private String dropLocationId;
    
    @Column(name = "estimated_pickup_time")
    private LocalDateTime estimatedPickupTime;
    
    @Column(name = "estimated_drop_time")
    private LocalDateTime estimatedDropTime;
    
    @Column(name = "actual_pickup_time")
    private LocalDateTime actualPickupTime;
    
    @Column(name = "actual_drop_time")
    private LocalDateTime actualDropTime;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private Priority priority;
    
    @Column(name = "weight")
    private Double weight;
    
    @Column(name = "package_type")
    private String packageType;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    public Order() {
        this.id = UUID.randomUUID();
        this.status = OrderStatus.PROCESSING;
        this.priority = Priority.NORMAL;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public Order(String clientId, String pickupLocationId, String dropLocationId,
                   LocalDateTime estimatedPickupTime, LocalDateTime estimatedDropTime,
                   Double weight, String packageType) {
        this.id = UUID.randomUUID();
        this.clientId = clientId;
        this.pickupLocationId = pickupLocationId;
        this.dropLocationId = dropLocationId;
        this.estimatedPickupTime = estimatedPickupTime;
        this.estimatedDropTime = estimatedDropTime;
        this.weight = weight;
        this.packageType = packageType;
        this.status = OrderStatus.PROCESSING;
        this.priority = Priority.NORMAL;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
}
