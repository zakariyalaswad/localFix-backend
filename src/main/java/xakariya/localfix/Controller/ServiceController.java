package xakariya.localfix.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import xakariya.localfix.Entity.Role;
import xakariya.localfix.dto.ServiceForm;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.ProviderService;
import xakariya.localfix.service.ServiceCatalogService;

@Controller
@RequestMapping("/services")
public class ServiceController {
    private final AuthService authService;
    private final ServiceCatalogService serviceCatalogService;
    private final ProviderService providerService;

    public ServiceController(AuthService authService, ServiceCatalogService serviceCatalogService, ProviderService providerService) {
        this.authService = authService;
        this.serviceCatalogService = serviceCatalogService;
        this.providerService = providerService;
    }

    @GetMapping
    public String index(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("services", serviceCatalogService.search(q));
        model.addAttribute("q", q);
        return "services/list";
    }

    @GetMapping("/new")
    public String create(HttpSession session, RedirectAttributes redirectAttributes, Model model) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (!model.containsAttribute("serviceForm")) {
            model.addAttribute("serviceForm", new ServiceForm());
        }
        model.addAttribute("pageTitle", "Create service");
        model.addAttribute("formAction", "/services");
        return "services/form";
    }

    @PostMapping
    public String store(@Valid @ModelAttribute("serviceForm") ServiceForm form, BindingResult result, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Create service");
            model.addAttribute("formAction", "/services");
            return "services/form";
        }
        serviceCatalogService.create(form);
        redirectAttributes.addFlashAttribute("success", "Service created successfully.");
        return "redirect:/services";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model) {
        var service = serviceCatalogService.findById(id);
        model.addAttribute("service", service);
        model.addAttribute("providers", providerService.findByServiceId(service.getId()));
        return "services/details";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes, Model model) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (!model.containsAttribute("serviceForm")) {
            model.addAttribute("serviceForm", serviceCatalogService.toForm(serviceCatalogService.findById(id)));
        }
        model.addAttribute("pageTitle", "Edit service");
        model.addAttribute("formAction", "/services/" + id);
        return "services/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("serviceForm") ServiceForm form, BindingResult result, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Edit service");
            model.addAttribute("formAction", "/services/" + id);
            return "services/form";
        }
        serviceCatalogService.update(id, form);
        redirectAttributes.addFlashAttribute("success", "Service updated successfully.");
        return "redirect:/services/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        serviceCatalogService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Service deleted successfully.");
        return "redirect:/services";
    }

    private boolean requireAdmin(HttpSession session, RedirectAttributes redirectAttributes) {
        if (!authService.isAuthenticated(session)) {
            redirectAttributes.addFlashAttribute("error", "Please sign in to continue.");
            return false;
        }
        if (!authService.hasRole(session, Role.ADMIN)) {
            redirectAttributes.addFlashAttribute("error", "Only admins can manage global services.");
            return false;
        }
        return true;
    }
}
