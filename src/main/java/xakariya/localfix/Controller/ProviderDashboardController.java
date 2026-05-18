package xakariya.localfix.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import xakariya.localfix.Entity.Provider;
import xakariya.localfix.Entity.Role;
import xakariya.localfix.Entity.User;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.LocationService;
import xakariya.localfix.service.ProviderService;
import xakariya.localfix.service.ServiceCatalogService;

@Controller
public class ProviderDashboardController {
    private final AuthService authService;
    private final ProviderService providerService;
    private final ServiceCatalogService serviceCatalogService;
    private final LocationService locationService;

    public ProviderDashboardController(AuthService authService, ProviderService providerService, ServiceCatalogService serviceCatalogService, LocationService locationService) {
        this.authService = authService;
        this.providerService = providerService;
        this.serviceCatalogService = serviceCatalogService;
        this.locationService = locationService;
    }

    @GetMapping({"/provider/dashboard", "/dashboard/provider-home"})
    public String dashboard(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!authService.isAuthenticated(session)) {
            return "redirect:/login";
        }
        if (!authService.hasRole(session, Role.PROVIDER)) {
            redirectAttributes.addFlashAttribute("error", "Provider dashboard is only available to provider accounts.");
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        User user = authService.currentUser(session);
        Provider provider = providerService.ensureProfileForUser(user.getId());
        model.addAttribute("provider", provider);
        model.addAttribute("services", serviceCatalogService.findAll());
        model.addAttribute("location", locationService.findByUser(user));
        return "provider/dashboard";
    }
}
