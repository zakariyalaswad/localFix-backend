package xakariya.localfix.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import xakariya.localfix.Entity.Provider;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProviderRepository extends JpaRepository<Provider, Long> {
    Optional<Provider> findByUser_Id(Long userId);
    List<Provider> findDistinctByServices_Id(Long serviceId);
}
