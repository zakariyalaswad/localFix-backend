package xakariya.localfix.service;

import xakariya.localfix.Entity.Provider;
import xakariya.localfix.dto.ProviderForm;

import java.util.List;

public interface ProviderService {
    Provider create(ProviderForm form);
    Provider update(Long id, ProviderForm form);
    void delete(Long id);
    Provider findById(Long id);
    Provider findByUserId(Long userId);
    Provider ensureProfileForUser(Long userId);
    List<Provider> findByServiceId(Long serviceId);
    List<Provider> findAll();
    List<Provider> search(String keyword);
    Provider updateServices(Long providerId, java.util.List<Long> serviceIds);
    ProviderForm toForm(Provider provider);
}
