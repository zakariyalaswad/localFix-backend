package xakariya.localfix.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.ProviderService;

@Controller
public class DashboardController {
    private final AuthService authService;
    private final ProviderService providerService;

    public DashboardController(AuthService authService, ProviderService providerService) {
        this.authService = authService;
        this.providerService = providerService;
    }

    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        model.addAttribute("featuredProviders", providerService.findAll().stream().limit(6).toList());
        if (!authService.isAuthenticated(session)) {
            return "home/landing";
        }
        return "redirect:" + authService.dashboardPath(authService.currentUser(session));
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session) {
        if (!authService.isAuthenticated(session)) {
            return "redirect:/login";
        }
        return "redirect:" + authService.dashboardPath(authService.currentUser(session));
    }
}
