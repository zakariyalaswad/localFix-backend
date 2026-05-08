package xakariya.localfix.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import xakariya.localfix.Entity.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    public User findByEmail(String email);
    public Optional<User> findById(Long id);
    public boolean existsByEmail(String email);
    public boolean existsById(Long id);
}
