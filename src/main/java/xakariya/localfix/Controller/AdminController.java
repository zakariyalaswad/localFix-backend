package xakariya.localfix.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import xakariya.localfix.Entity.Role;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.ProviderService;
import xakariya.localfix.service.ReviewService;
import xakariya.localfix.service.ServiceCatalogService;
import xakariya.localfix.service.UserService;

@Controller
public class AdminController {
    private final AuthService authService;
    private final UserService userService;
    private final ProviderService providerService;
    private final ServiceCatalogService serviceCatalogService;
    private final ReviewService reviewService;

    public AdminController(AuthService authService, UserService userService, ProviderService providerService, ServiceCatalogService serviceCatalogService, ReviewService reviewService) {
        this.authService = authService;
        this.userService = userService;
        this.providerService = providerService;
        this.serviceCatalogService = serviceCatalogService;
        this.reviewService = reviewService;
    }

    @GetMapping({"/admin", "/admin/dashboard", "/dashboard/admin-home"})
    public String admin(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!authService.isAuthenticated(session)) {
            return "redirect:/login";
        }
        if (!authService.hasRole(session, Role.ADMIN)) {
            redirectAttributes.addFlashAttribute("error", "You do not have permission to access the admin area.");
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        model.addAttribute("usersCount", userService.findAll().size());
        model.addAttribute("providersCount", providerService.findAll().size());
        model.addAttribute("servicesCount", serviceCatalogService.findAll().size());
        model.addAttribute("reviewsCount", reviewService.findAll().size());
        model.addAttribute("users", userService.findAll().stream().limit(6).toList());
        model.addAttribute("providers", providerService.findAll().stream().limit(6).toList());
        return "admin/dashboard";
    }
}
