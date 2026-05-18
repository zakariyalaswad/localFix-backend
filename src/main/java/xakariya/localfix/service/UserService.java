package xakariya.localfix.service;

import xakariya.localfix.Entity.User;
import xakariya.localfix.dto.UserForm;

import java.util.List;

public interface UserService {
    User create(UserForm form);
    User update(Long id, UserForm form);
    void delete(Long id);
    void deleteByEmail(String email);
    User findById(Long id);
    User findByEmail(String email);
    List<User> findAll();
    List<User> search(String keyword);
    boolean existsByEmail(String email);
    boolean existsById(Long id);
    boolean emailBelongsToAnotherUser(String email, Long userId);
    UserForm toForm(User user);
}
