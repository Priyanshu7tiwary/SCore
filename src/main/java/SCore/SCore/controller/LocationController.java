package SCore.SCore.controller;

import SCore.SCore.model.Location;
import SCore.SCore.service.LocationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/locations")
@CrossOrigin(origins = "*")
public class LocationController {
    
    private static final Logger logger = LoggerFactory.getLogger(LocationController.class);
    
    @Autowired
    private LocationService locationService;
    
    @PostMapping
    public ResponseEntity<Location> createLocation(@RequestBody Location location) {
        try {
            logger.info("Creating new location: {}", location.getName());
            Location createdLocation = locationService.saveLocation(location);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdLocation);
        } catch (Exception e) {
            logger.error("Error creating location: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/simple")
    public ResponseEntity<Location> createSimpleLocation(@RequestBody Map<String, String> request) {
        try {
            String name = request.get("name");
            String address = request.get("address");
            String societyId = request.get("societyId");
            
            if (name == null || name.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            logger.info("Creating simple location: {}", name);
            Location createdLocation = locationService.createLocation(name, address, societyId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdLocation);
        } catch (Exception e) {
            logger.error("Error creating simple location: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Location>> getAllLocations() {
        try {
            logger.info("Fetching all locations");
            List<Location> locations = locationService.getAllLocations();
            return ResponseEntity.ok(locations);
        } catch (Exception e) {
            logger.error("Error fetching all locations: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<Location>> getActiveLocations() {
        try {
            logger.info("Fetching active locations");
            List<Location> locations = locationService.getActiveLocations();
            return ResponseEntity.ok(locations);
        } catch (Exception e) {
            logger.error("Error fetching active locations: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{locationId}")
    public ResponseEntity<Location> getLocationById(@PathVariable String locationId) {
        try {
            logger.info("Fetching location by ID: {}", locationId);
            Location location = locationService.getLocationById(locationId);
            if (location != null) {
                return ResponseEntity.ok(location);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error fetching location by ID: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/society/{societyId}")
    public ResponseEntity<List<Location>> getLocationsBySociety(@PathVariable String societyId) {
        try {
            logger.info("Fetching locations by society: {}", societyId);
            List<Location> locations = locationService.getLocationsBySociety(societyId);
            return ResponseEntity.ok(locations);
        } catch (Exception e) {
            logger.error("Error fetching locations by society: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/society/{societyId}/active")
    public ResponseEntity<List<Location>> getActiveLocationsBySociety(@PathVariable String societyId) {
        try {
            logger.info("Fetching active locations by society: {}", societyId);
            List<Location> locations = locationService.getActiveLocationsBySociety(societyId);
            return ResponseEntity.ok(locations);
        } catch (Exception e) {
            logger.error("Error fetching active locations by society: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PutMapping("/{locationId}")
    public ResponseEntity<Location> updateLocation(@PathVariable String locationId, @RequestBody Location location) {
        try {
            logger.info("Updating location: {}", locationId);
            
            // Check if location exists
            Location existingLocation = locationService.getLocationById(locationId);
            if (existingLocation == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Update the location
            location.setId(locationId);
            Location updatedLocation = locationService.updateLocation(location);
            return ResponseEntity.ok(updatedLocation);
        } catch (Exception e) {
            logger.error("Error updating location: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PutMapping("/{locationId}/deactivate")
    public ResponseEntity<Void> deactivateLocation(@PathVariable String locationId) {
        try {
            logger.info("Deactivating location: {}", locationId);
            boolean deactivated = locationService.deactivateLocation(locationId);
            if (deactivated) {
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error deactivating location: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @DeleteMapping("/{locationId}")
    public ResponseEntity<Void> deleteLocation(@PathVariable String locationId) {
        try {
            logger.info("Deleting location: {}", locationId);
            boolean deleted = locationService.deleteLocation(locationId);
            if (deleted) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error deleting location: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{locationId}/exists")
    public ResponseEntity<Map<String, Boolean>> checkLocationExists(@PathVariable String locationId) {
        try {
            logger.info("Checking if location exists: {}", locationId);
            boolean exists = locationService.locationExists(locationId);
            Map<String, Boolean> response = new HashMap<>();
            response.put("exists", exists);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error checking location existence: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
