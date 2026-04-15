package SCore.SCore.model;

import SCore.SCore.enums.LocationType;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "locations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Location {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "address")
    private String address;
    
    @Column(name = "society_id")
    private String societyId;
    
    @Column(name = "active", nullable = false)
    private boolean active = true;
    
    public Location(String name, String address, String societyId) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.address = address;
        this.societyId = societyId;
        this.active = true;
    }
}
