package xakariya.localfix.Repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import xakariya.localfix.Entity.Location;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {
}
