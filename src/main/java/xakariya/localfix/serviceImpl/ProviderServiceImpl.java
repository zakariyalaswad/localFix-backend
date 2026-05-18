package xakariya.localfix.serviceImpl;

import org.springframework.stereotype.Service;
import xakariya.localfix.Entity.Provider;
import xakariya.localfix.Entity.ServiceEntity;
import xakariya.localfix.Repositories.ProviderRepository;
import xakariya.localfix.Repositories.ServiceEntityRepository;
import xakariya.localfix.Repositories.UserRepository;
import xakariya.localfix.dto.ProviderForm;
import xakariya.localfix.service.ProviderService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ProviderServiceImpl implements ProviderService {
    private final ProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final ServiceEntityRepository serviceEntityRepository;

    public ProviderServiceImpl(ProviderRepository providerRepository, UserRepository userRepository, ServiceEntityRepository serviceEntityRepository) {
        this.providerRepository = providerRepository;
        this.userRepository = userRepository;
        this.serviceEntityRepository = serviceEntityRepository;
    }

    @Override
    public Provider create(ProviderForm form) {
        Provider provider = new Provider();
        applyForm(provider, form);
        return providerRepository.save(provider);
    }

    @Override
    public Provider update(Long id, ProviderForm form) {
        Provider provider = findById(id);
        applyForm(provider, form);
        return providerRepository.save(provider);
    }

    @Override
    public void delete(Long id) {
        providerRepository.delete(findById(id));
    }

    @Override
    public Provider findById(Long id) {
        return providerRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Provider not found"));
    }

    @Override
    public Provider findByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        return providerRepository.findByUser_Id(userId).orElse(null);
    }

    @Override
    public Provider ensureProfileForUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User id is required");
        }
        Provider existing = providerRepository.findByUser_Id(userId).orElse(null);
        if (existing != null) {
            return existing;
        }
        Provider provider = new Provider();
        provider.setUser(userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found")));
        provider.setExperienceYears(0);
        provider.setPricePerHour(0.0);
        provider.setIsAvailable(true);
        provider.setServices(new ArrayList<>());
        return providerRepository.save(provider);
    }

    @Override
    public List<Provider> findByServiceId(Long serviceId) {
        if (serviceId == null) {
            return List.of();
        }
        return providerRepository.findDistinctByServices_Id(serviceId).stream()
                .sorted(Comparator.comparing(provider -> provider.getUser() == null ? "" : provider.getUser().getFullName(), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override
    public List<Provider> findAll() {
        return providerRepository.findAll().stream()
                .sorted(Comparator.comparing(provider -> provider.getUser() == null ? "" : provider.getUser().getFullName(), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override
    public List<Provider> search(String keyword) {
        String value = keyword == null ? "" : keyword.trim().toLowerCase();
        if (value.isEmpty()) {
            return findAll();
        }
        return findAll().stream()
                .filter(provider -> contains(provider.getUser() == null ? null : provider.getUser().getFullName(), value)
                        || contains(provider.getUser() == null ? null : provider.getUser().getEmail(), value)
                        || provider.getServices() != null && provider.getServices().stream().anyMatch(service -> contains(service.getName(), value)))
                .toList();
    }

    @Override
    public Provider updateServices(Long providerId, List<Long> serviceIds) {
        Provider provider = findById(providerId);
        provider.setServices(serviceIds == null ? new ArrayList<>() : serviceEntityRepository.findAllById(serviceIds));
        return providerRepository.save(provider);
    }

    @Override
    public ProviderForm toForm(Provider provider) {
        ProviderForm form = new ProviderForm();
        form.setId(provider.getId());
        form.setExperienceYears(provider.getExperienceYears());
        form.setPricePerHour(provider.getPricePerHour());
        form.setAvailable(provider.getIsAvailable());
        form.setUserId(provider.getUser() == null ? null : provider.getUser().getId());
        form.setServiceIds(provider.getServices() == null ? new ArrayList<>() : provider.getServices().stream().map(ServiceEntity::getId).toList());
        return form;
    }

    private void applyForm(Provider provider, ProviderForm form) {
        provider.setExperienceYears(form.getExperienceYears());
        provider.setPricePerHour(form.getPricePerHour());
        provider.setIsAvailable(Boolean.TRUE.equals(form.getAvailable()));
        provider.setUser(userRepository.findById(form.getUserId()).orElseThrow(() -> new IllegalArgumentException("User not found")));
        provider.setServices(form.getServiceIds() == null ? new ArrayList<>() : serviceEntityRepository.findAllById(form.getServiceIds()));
    }

    private boolean contains(String source, String value) {
        return source != null && source.toLowerCase().contains(value);
    }
}
