package xakariya.localfix.service;

import xakariya.localfix.Entity.ServiceEntity;
import xakariya.localfix.dto.ServiceForm;

import java.util.List;

public interface ServiceCatalogService {
    ServiceEntity create(ServiceForm form);
    ServiceEntity update(Long id, ServiceForm form);
    void delete(Long id);
    ServiceEntity findById(Long id);
    List<ServiceEntity> findAll();
    List<ServiceEntity> search(String keyword);
    ServiceForm toForm(ServiceEntity service);
}
