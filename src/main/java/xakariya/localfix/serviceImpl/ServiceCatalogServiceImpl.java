package xakariya.localfix.serviceImpl;

import org.springframework.stereotype.Service;
import xakariya.localfix.Entity.ServiceEntity;
import xakariya.localfix.Repositories.ServiceEntityRepository;
import xakariya.localfix.dto.ServiceForm;
import xakariya.localfix.service.ServiceCatalogService;

import java.util.Comparator;
import java.util.List;

@Service
public class ServiceCatalogServiceImpl implements ServiceCatalogService {
    private final ServiceEntityRepository serviceEntityRepository;

    public ServiceCatalogServiceImpl(ServiceEntityRepository serviceEntityRepository) {
        this.serviceEntityRepository = serviceEntityRepository;
    }

    @Override
    public ServiceEntity create(ServiceForm form) {
        ServiceEntity service = new ServiceEntity();
        applyForm(service, form);
        return serviceEntityRepository.save(service);
    }

    @Override
    public ServiceEntity update(Long id, ServiceForm form) {
        ServiceEntity service = findById(id);
        applyForm(service, form);
        return serviceEntityRepository.save(service);
    }

    @Override
    public void delete(Long id) {
        serviceEntityRepository.delete(findById(id));
    }

    @Override
    public ServiceEntity findById(Long id) {
        return serviceEntityRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Service not found"));
    }

    @Override
    public List<ServiceEntity> findAll() {
        return serviceEntityRepository.findAll().stream()
                .sorted(Comparator.comparing(ServiceEntity::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    @Override
    public List<ServiceEntity> search(String keyword) {
        String value = keyword == null ? "" : keyword.trim().toLowerCase();
        if (value.isEmpty()) {
            return findAll();
        }
        return findAll().stream()
                .filter(service -> contains(service.getName(), value) || contains(service.getDescription(), value))
                .toList();
    }

    @Override
    public ServiceForm toForm(ServiceEntity service) {
        ServiceForm form = new ServiceForm();
        form.setId(service.getId());
        form.setName(service.getName());
        form.setDescription(service.getDescription());
        return form;
    }

    private void applyForm(ServiceEntity service, ServiceForm form) {
        service.setName(form.getName());
        service.setDescription(form.getDescription());
    }

    private boolean contains(String source, String value) {
        return source != null && source.toLowerCase().contains(value);
    }
}
