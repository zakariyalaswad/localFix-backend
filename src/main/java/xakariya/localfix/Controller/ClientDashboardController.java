package xakariya.localfix.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.ProviderService;
import xakariya.localfix.service.ServiceCatalogService;

@Controller
public class ClientDashboardController {
    private final AuthService authService;
    private final ProviderService providerService;
    private final ServiceCatalogService serviceCatalogService;

    public ClientDashboardController(AuthService authService, ProviderService providerService, ServiceCatalogService serviceCatalogService) {
        this.authService = authService;
        this.providerService = providerService;
        this.serviceCatalogService = serviceCatalogService;
    }

    @GetMapping({"/client/dashboard", "/dashboard/client-home"})
    public String dashboard(HttpSession session, Model model) {
        if (!authService.isAuthenticated(session)) {
            return "redirect:/login";
        }
        model.addAttribute("providers", providerService.findAll().stream().limit(6).toList());
        model.addAttribute("services", serviceCatalogService.findAll().stream().limit(8).toList());
        return "client/dashboard";
    }
}
