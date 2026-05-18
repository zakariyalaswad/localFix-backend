package xakariya.localfix.serviceImpl;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import xakariya.localfix.Entity.Role;
import xakariya.localfix.Entity.User;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.UserService;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserService userService;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserService userService, BCryptPasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User authenticate(String email, String password) {
        User user = userService.findByEmail(email);
        if (user == null || user.getPassword() == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        return user;
    }

    @Override
    public void login(HttpSession session, User user) {
        session.setAttribute(SESSION_USER, user);
        session.setMaxInactiveInterval(60 * 60 * 4);
    }

    @Override
    public void logout(HttpSession session) {
        session.removeAttribute(SESSION_USER);
        session.invalidate();
    }

    @Override
    public User currentUser(HttpSession session) {
        Object user = session.getAttribute(SESSION_USER);
        return user instanceof User current ? current : null;
    }

    @Override
    public boolean isAuthenticated(HttpSession session) {
        return currentUser(session) != null;
    }

    @Override
    public boolean hasRole(HttpSession session, Role role) {
        User user = currentUser(session);
        return user != null && user.getRole() == role;
    }

    @Override
    public String dashboardPath(User user) {
        if (user == null || user.getRole() == null) {
            return "/login";
        }
        return switch (user.getRole()) {
            case ADMIN -> "/admin/dashboard";
            case PROVIDER -> "/provider/dashboard";
            case CLIENT -> "/client/dashboard";
        };
    }
}
