package xakariya.localfix.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import xakariya.localfix.Entity.Provider;
import xakariya.localfix.Entity.Role;
import xakariya.localfix.dto.ProviderForm;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.LocationService;
import xakariya.localfix.service.ProviderService;
import xakariya.localfix.service.ServiceCatalogService;
import xakariya.localfix.service.UserService;

@Controller
@RequestMapping("/providers")
public class ProviderController {
    private final AuthService authService;
    private final LocationService locationService;
    private final ProviderService providerService;
    private final UserService userService;
    private final ServiceCatalogService serviceCatalogService;

    public ProviderController(AuthService authService, LocationService locationService, ProviderService providerService, UserService userService, ServiceCatalogService serviceCatalogService) {
        this.authService = authService;
        this.locationService = locationService;
        this.providerService = providerService;
        this.userService = userService;
        this.serviceCatalogService = serviceCatalogService;
    }

    @GetMapping
    public String index(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("providers", providerService.search(q));
        model.addAttribute("q", q);
        return "providers/list";
    }

    @GetMapping("/new")
    public String create(HttpSession session, RedirectAttributes redirectAttributes, Model model) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (!model.containsAttribute("providerForm")) {
            model.addAttribute("providerForm", new ProviderForm());
        }
        addFormData(model, "Create provider", "/providers");
        return "providers/form";
    }

    @PostMapping
    public String store(@Valid @ModelAttribute("providerForm") ProviderForm form, BindingResult result, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (result.hasErrors()) {
            addFormData(model, "Create provider", "/providers");
            return "providers/form";
        }
        providerService.create(form);
        redirectAttributes.addFlashAttribute("success", "Provider created successfully.");
        return "redirect:/providers";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model) {
        Provider provider = providerService.findById(id);
        model.addAttribute("provider", provider);
        model.addAttribute("location", provider.getUser() == null ? null : locationService.findByUser(provider.getUser()));
        return "providers/details";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes, Model model) {
        if (!canManageProvider(session, id, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (!model.containsAttribute("providerForm")) {
            model.addAttribute("providerForm", providerService.toForm(providerService.findById(id)));
        }
        addFormData(model, "Edit provider", "/providers/" + id);
        return "providers/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("providerForm") ProviderForm form, BindingResult result, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!canManageProvider(session, id, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (result.hasErrors()) {
            addFormData(model, "Edit provider", "/providers/" + id);
            return "providers/form";
        }
        providerService.update(id, form);
        redirectAttributes.addFlashAttribute("success", "Provider updated successfully.");
        return "redirect:/providers/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        providerService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Provider deleted successfully.");
        return "redirect:/providers";
    }

    @PostMapping("/me/services")
    public String updateMyServices(@RequestParam(required = false) java.util.List<Long> serviceIds, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!authService.hasRole(session, Role.PROVIDER)) {
            redirectAttributes.addFlashAttribute("error", "Only providers can update provider services.");
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        Provider provider = providerService.ensureProfileForUser(authService.currentUser(session).getId());
        providerService.updateServices(provider.getId(), serviceIds);
        redirectAttributes.addFlashAttribute("success", "Your services were updated.");
        return "redirect:/provider/dashboard";
    }

    @PostMapping("/me/profile")
    public String updateMyProviderProfile(@RequestParam int experienceYears,
                                          @RequestParam Double pricePerHour,
                                          @RequestParam(defaultValue = "false") boolean available,
                                          HttpSession session,
                                          RedirectAttributes redirectAttributes) {
        if (!authService.hasRole(session, Role.PROVIDER)) {
            redirectAttributes.addFlashAttribute("error", "Only providers can update provider details.");
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (experienceYears < 0 || pricePerHour == null || pricePerHour < 0) {
            redirectAttributes.addFlashAttribute("error", "Experience and price must be valid non-negative values.");
            return "redirect:/provider/dashboard";
        }
        Provider provider = providerService.ensureProfileForUser(authService.currentUser(session).getId());
        ProviderForm form = providerService.toForm(provider);
        form.setExperienceYears(experienceYears);
        form.setPricePerHour(pricePerHour);
        form.setAvailable(available);
        form.setUserId(authService.currentUser(session).getId());
        providerService.update(provider.getId(), form);
        redirectAttributes.addFlashAttribute("success", "Your provider details were updated.");
        return "redirect:/provider/dashboard";
    }

    private void addFormData(Model model, String title, String formAction) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("formAction", formAction);
        model.addAttribute("users", userService.findAll());
        model.addAttribute("services", serviceCatalogService.findAll());
    }

    private boolean requireAdmin(HttpSession session, RedirectAttributes redirectAttributes) {
        if (!authService.isAuthenticated(session)) {
            redirectAttributes.addFlashAttribute("error", "Please sign in to continue.");
            return false;
        }
        if (!authService.hasRole(session, Role.ADMIN)) {
            redirectAttributes.addFlashAttribute("error", "Admin access is required for provider management.");
            return false;
        }
        return true;
    }

    private boolean canManageProvider(HttpSession session, Long providerId, RedirectAttributes redirectAttributes) {
        if (!authService.isAuthenticated(session)) {
            redirectAttributes.addFlashAttribute("error", "Please sign in to continue.");
            return false;
        }
        if (authService.hasRole(session, Role.ADMIN)) {
            return true;
        }
        if (authService.hasRole(session, Role.PROVIDER)) {
            Provider provider = providerService.findById(providerId);
            return provider.getUser() != null && provider.getUser().getId().equals(authService.currentUser(session).getId());
        }
        redirectAttributes.addFlashAttribute("error", "You do not have permission to manage this provider profile.");
        return false;
    }
}
