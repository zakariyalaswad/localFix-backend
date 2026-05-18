package xakariya.localfix.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import xakariya.localfix.Entity.User;
import xakariya.localfix.service.AuthService;

@ControllerAdvice
public class GlobalModelAdvice {
    private final AuthService authService;

    public GlobalModelAdvice(AuthService authService) {
        this.authService = authService;
    }

    @ModelAttribute("currentUser")
    public User currentUser(HttpSession session) {
        return authService.currentUser(session);
    }

    @ModelAttribute("isAuthenticated")
    public boolean isAuthenticated(HttpSession session) {
        return authService.isAuthenticated(session);
    }
}
