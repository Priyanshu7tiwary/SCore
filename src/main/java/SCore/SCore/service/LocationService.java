package SCore.SCore.service;

import SCore.SCore.model.Location;
import SCore.SCore.repository.LocationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class LocationService {
    
    private static final Logger logger = LoggerFactory.getLogger(LocationService.class);
    
    @Autowired
    private LocationRepository locationRepository;
    
    public Location getLocationById(String locationId) {
        logger.debug("Fetching location by ID: {}", locationId);
        Optional<Location> location = locationRepository.findById(locationId);
        
        if (location.isPresent()) {
            logger.info("Location.java found: {}", locationId);
            return location.get();
        } else {
            logger.warn("Location.java not found: {}", locationId);
            return null;
        }
    }
    
    public Location saveLocation(Location location) {
        logger.info("Saving location: {}", location.getId());
        return locationRepository.save(location);
    }
    
    public Location createLocation(String name, String address, String societyId) {
        logger.info("Creating new location: {}", name);
        Location location = new Location(name, address, societyId);
        return locationRepository.save(location);
    }
    
    public boolean deleteLocation(String locationId) {
        logger.info("Deleting location: {}", locationId);
        if (locationRepository.existsById(locationId)) {
            locationRepository.deleteById(locationId);
            return true;
        }
        return false;
    }
    
    public boolean deactivateLocation(String locationId) {
        logger.info("Deactivating location: {}", locationId);
        Optional<Location> locationOpt = locationRepository.findById(locationId);
        if (locationOpt.isPresent()) {
            Location location = locationOpt.get();
            location.setActive(false);
            locationRepository.save(location);
            return true;
        }
        return false;
    }
    
    public boolean locationExists(String locationId) {
        return locationRepository.existsById(locationId);
    }
    
    public List<Location> getAllLocations() {
        logger.debug("Fetching all locations");
        return locationRepository.findAll();
    }
    
    public List<Location> getActiveLocations() {
        logger.debug("Fetching active locations");
        return locationRepository.findByActive(true);
    }
    
        
    public List<Location> getLocationsBySociety(String societyId) {
        logger.debug("Fetching locations by society: {}", societyId);
        return locationRepository.findBySocietyId(societyId);
    }
    
    public List<Location> getActiveLocationsBySociety(String societyId) {
        logger.debug("Fetching active locations by society: {}", societyId);
        return locationRepository.findActiveLocationsBySociety(societyId);
    }
    
    public Location updateLocation(Location location) {
        logger.info("Updating location: {}", location.getId());
        return locationRepository.save(location);
    }
}
