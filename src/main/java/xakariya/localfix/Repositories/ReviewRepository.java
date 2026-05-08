package xakariya.localfix.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import xakariya.localfix.Entity.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
}
