package xakariya.localfix.service;

import xakariya.localfix.Entity.Location;
import xakariya.localfix.Entity.User;

import java.util.List;

public interface LocationService {
    Location findByUser(User user);
    Location saveForUser(User user, String city, String address, Double latitude, Double longitude);
    List<Location> findAll();
}
