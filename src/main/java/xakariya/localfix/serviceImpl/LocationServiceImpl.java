package xakariya.localfix.serviceImpl;

import org.springframework.stereotype.Service;
import xakariya.localfix.Entity.Location;
import xakariya.localfix.Entity.User;
import xakariya.localfix.Repositories.LocationRepository;
import xakariya.localfix.service.LocationService;

import java.util.List;

@Service
public class LocationServiceImpl implements LocationService {
    private final LocationRepository locationRepository;

    public LocationServiceImpl(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Override
    public Location findByUser(User user) {
        if (user == null || user.getId() == null) {
            return null;
        }
        return locationRepository.findAll().stream()
                .filter(location -> location.getUser() != null && user.getId().equals(location.getUser().getId()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Location saveForUser(User user, String city, String address, Double latitude, Double longitude) {
        Location location = findByUser(user);
        if (location == null) {
            location = new Location();
            location.setUser(user);
        }
        location.setCity(city);
        location.setAddress(address);
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        return locationRepository.save(location);
    }

    @Override
    public List<Location> findAll() {
        return locationRepository.findAll();
    }
}
