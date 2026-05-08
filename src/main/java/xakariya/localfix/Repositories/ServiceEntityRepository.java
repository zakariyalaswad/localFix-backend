package xakariya.localfix.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import xakariya.localfix.Entity.ProviderService;

@Repository
public interface ProviderServiceRepository  extends JpaRepository<ProviderService, Long> {
}
