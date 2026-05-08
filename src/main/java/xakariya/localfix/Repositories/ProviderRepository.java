package xakariya.localfix.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import xakariya.localfix.Entity.Provider;

@Repository
public interface ProviderRepository extends JpaRepository<Provider, Long> {
}
