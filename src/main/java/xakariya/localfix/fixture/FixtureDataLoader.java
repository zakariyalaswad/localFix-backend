package xakariya.localfix.fixture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import xakariya.localfix.Entity.Location;
import xakariya.localfix.Entity.Provider;
import xakariya.localfix.Entity.Review;
import xakariya.localfix.Entity.Role;
import xakariya.localfix.Entity.ServiceEntity;
import xakariya.localfix.Entity.User;
import xakariya.localfix.Repositories.LocationRepository;
import xakariya.localfix.Repositories.ProviderRepository;
import xakariya.localfix.Repositories.ReviewRepository;
import xakariya.localfix.Repositories.ServiceEntityRepository;
import xakariya.localfix.Repositories.UserRepository;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class FixtureDataLoader implements ApplicationRunner {
    private final UserRepository userRepository;
    private final ServiceEntityRepository serviceEntityRepository;
    private final ProviderRepository providerRepository;
    private final LocationRepository locationRepository;
    private final ReviewRepository reviewRepository;

    @Value("${app.fixtures.enabled:true}")
    private boolean fixturesEnabled;

    public FixtureDataLoader(UserRepository userRepository,
                             ServiceEntityRepository serviceEntityRepository,
                             ProviderRepository providerRepository,
                             LocationRepository locationRepository,
                             ReviewRepository reviewRepository) {
        this.userRepository = userRepository;
        this.serviceEntityRepository = serviceEntityRepository;
        this.providerRepository = providerRepository;
        this.locationRepository = locationRepository;
        this.reviewRepository = reviewRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!fixturesEnabled || hasExistingData()) {
            return;
        }

        Map<String, User> usersByEmail = loadUsers();
        Map<String, ServiceEntity> servicesByName = loadServices();
        loadProviders(usersByEmail, servicesByName);
        loadLocations(usersByEmail);
        loadReviews(usersByEmail);
    }

    private boolean hasExistingData() {
        return userRepository.count() > 0
                || serviceEntityRepository.count() > 0
                || providerRepository.count() > 0
                || locationRepository.count() > 0
                || reviewRepository.count() > 0;
    }

    private Map<String, User> loadUsers() {
        List<User> users = readRows("fixtures/users.csv").stream().map(cols -> {
            User user = new User();
            user.setFullName(cols[0]);
            user.setEmail(cols[1]);
            user.setPassword(cols[2]);
            user.setPhone(cols[3]);
            user.setRole(Role.valueOf(cols[4]));
            user.setEnabled(Boolean.parseBoolean(cols[5]));
            return user;
        }).toList();
        userRepository.saveAll(users);
        return userRepository.findAll().stream().collect(Collectors.toMap(User::getEmail, u -> u));
    }

    private Map<String, ServiceEntity> loadServices() {
        List<ServiceEntity> services = readRows("fixtures/services.csv").stream().map(cols -> {
            ServiceEntity service = new ServiceEntity();
            service.setName(cols[0]);
            service.setDescription(cols[1]);
            return service;
        }).toList();
        serviceEntityRepository.saveAll(services);
        return serviceEntityRepository.findAll().stream().collect(Collectors.toMap(ServiceEntity::getName, s -> s));
    }

    private void loadProviders(Map<String, User> usersByEmail, Map<String, ServiceEntity> servicesByName) {
        List<Provider> providers = new ArrayList<>();
        for (String[] cols : readRows("fixtures/providers.csv")) {
            User user = requiredUser(usersByEmail, cols[0]);
            Provider provider = new Provider();
            provider.setUser(user);
            provider.setExperienceYears(Integer.parseInt(cols[1]));
            provider.setPricePerHour(Double.parseDouble(cols[2]));
            provider.setIsAvailable(Boolean.parseBoolean(cols[3]));
            List<ServiceEntity> services = Arrays.stream(cols[4].split("\\|"))
                    .map(String::trim)
                    .map(name -> requiredService(servicesByName, name))
                    .toList();
            provider.setServices(services);
            providers.add(provider);
        }
        providerRepository.saveAll(providers);
    }

    private void loadLocations(Map<String, User> usersByEmail) {
        List<Location> locations = readRows("fixtures/locations.csv").stream().map(cols -> {
            Location location = new Location();
            location.setUser(requiredUser(usersByEmail, cols[0]));
            location.setCity(cols[1]);
            location.setAddress(cols[2]);
            location.setLatitude(Double.parseDouble(cols[3]));
            location.setLongitude(Double.parseDouble(cols[4]));
            return location;
        }).toList();
        locationRepository.saveAll(locations);
    }

    private void loadReviews(Map<String, User> usersByEmail) {
        Map<String, Provider> providersByUserEmail = providerRepository.findAll().stream()
                .filter(provider -> provider.getUser() != null)
                .collect(Collectors.toMap(provider -> provider.getUser().getEmail(), p -> p));

        List<Review> reviews = readRows("fixtures/reviews.csv").stream().map(cols -> {
            Review review = new Review();
            review.setRating(Integer.parseInt(cols[0]));
            review.setComment(cols[1]);
            review.setClient(requiredUser(usersByEmail, cols[2]));
            review.setProvider(requiredProvider(providersByUserEmail, cols[3]));
            review.setCreatedAt(LocalDateTime.now());
            return review;
        }).toList();
        reviewRepository.saveAll(reviews);
    }

    private User requiredUser(Map<String, User> usersByEmail, String email) {
        User user = usersByEmail.get(email);
        if (user == null) {
            throw new IllegalStateException("Fixture user not found: " + email);
        }
        return user;
    }

    private ServiceEntity requiredService(Map<String, ServiceEntity> servicesByName, String serviceName) {
        ServiceEntity service = servicesByName.get(serviceName);
        if (service == null) {
            throw new IllegalStateException("Fixture service not found: " + serviceName);
        }
        return service;
    }

    private Provider requiredProvider(Map<String, Provider> providersByUserEmail, String providerEmail) {
        Provider provider = providersByUserEmail.get(providerEmail);
        if (provider == null) {
            throw new IllegalStateException("Fixture provider not found for user: " + providerEmail);
        }
        return provider;
    }

    private List<String[]> readRows(String classpathFile) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ClassPathResource(classpathFile).getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines()
                    .skip(1)
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .map(line -> line.split(",", -1))
                    .toList();
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot read fixture file: " + classpathFile, ex);
        }
    }
}
