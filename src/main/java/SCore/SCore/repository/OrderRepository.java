package SCore.SCore.repository;

import SCore.SCore.model.Order;
import SCore.SCore.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    
    List<Order> findById(String order);
    
    List<Order> findByStatus(Order.OrderStatus status);
    
    List<Order> findByPickupLocationId(String pickupLocationId);
    
    List<Order> findByDropLocationId(String dropLocationId);
    
    @Query("SELECT o FROM Order o WHERE o.clientId = :clientId AND o.status = :status")
    List<Order> findByClientIdAndStatus(@Param("clientId") String clientId, @Param("status") Order.OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.pickupLocationId = :locationId OR o.dropLocationId = :locationId")
    List<Order> findByLocationId(@Param("locationId") String locationId);
    
    boolean existsByClientId(String clientId);
}
