package SCore.SCore.repository;

import SCore.SCore.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<Location, String> {
    
    List<Location> findBySocietyId(String societyId);
    
    List<Location> findByActive(boolean active);
    
    List<Location> findBySocietyIdAndActive(String societyId, boolean active);
    
    @Query("SELECT l FROM Location.java l WHERE l.societyId = :societyId AND l.active = true")
    List<Location> findActiveLocationsBySociety(@Param("societyId") String societyId);
    
    boolean existsBySocietyId(String societyId);
    
    Optional<Location> findBySocietyIdAndName(String societyId, String name);
}
