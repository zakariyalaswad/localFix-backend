package xakariya.localfix.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import xakariya.localfix.Entity.ServiceEntity;

@Repository
public interface ServiceEntityRepository extends JpaRepository<ServiceEntity, Long> {
}
