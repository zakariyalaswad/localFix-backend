package xakariya.localfix.service;

import jakarta.servlet.http.HttpSession;
import xakariya.localfix.Entity.Role;
import xakariya.localfix.Entity.User;

public interface AuthService {
    String SESSION_USER = "currentUser";

    User authenticate(String email, String password);
    void login(HttpSession session, User user);
    void logout(HttpSession session);
    User currentUser(HttpSession session);
    boolean isAuthenticated(HttpSession session);
    boolean hasRole(HttpSession session, Role role);
    String dashboardPath(User user);
}
