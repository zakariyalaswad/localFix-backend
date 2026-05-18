package xakariya.localfix.serviceImpl;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import xakariya.localfix.Entity.User;
import xakariya.localfix.Repositories.UserRepository;
import xakariya.localfix.dto.UserForm;
import xakariya.localfix.service.UserService;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User create(UserForm form) {
        User user = new User();
        applyForm(user, form, true);
        return userRepository.save(user);
    }

    @Override
    public User update(Long id, UserForm form) {
        User user = findById(id);
        applyForm(user, form, false);
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    @Override
    public void delete(Long id) {
        userRepository.delete(findById(id));
    }

    @Override
    public void deleteByEmail(String email) {
        User user = findByEmail(email);
        if (user != null) {
            userRepository.delete(user);
        }
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll().stream()
                .sorted(Comparator.comparing(User::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public List<User> search(String keyword) {
        String value = keyword == null ? "" : keyword.trim().toLowerCase();
        if (value.isEmpty()) {
            return findAll();
        }
        return findAll().stream()
                .filter(user -> contains(user.getFullName(), value) || contains(user.getEmail(), value) || contains(user.getPhone(), value))
                .toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }

    @Override
    public boolean emailBelongsToAnotherUser(String email, Long userId) {
        User existing = findByEmail(email);
        return existing != null && (userId == null || !existing.getId().equals(userId));
    }

    @Override
    public UserForm toForm(User user) {
        UserForm form = new UserForm();
        form.setId(user.getId());
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setPhone(user.getPhone());
        form.setRole(user.getRole());
        return form;
    }

    private void applyForm(User user, UserForm form, boolean creating) {
        user.setFullName(form.getFullName());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setRole(form.getRole());
        if (creating || (form.getPassword() != null && !form.getPassword().isBlank())) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }
    }

    private boolean contains(String source, String value) {
        return source != null && source.toLowerCase().contains(value);
    }
}
