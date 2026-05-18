package xakariya.localfix.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import xakariya.localfix.Entity.Role;
import xakariya.localfix.dto.UserForm;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.UserService;

@Controller
@RequestMapping("/users")
public class UserController {
    private final AuthService authService;
    private final UserService userService;

    public UserController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @GetMapping
    public String index(@RequestParam(required = false) String q, HttpSession session, RedirectAttributes redirectAttributes, Model model) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        model.addAttribute("users", userService.search(q));
        model.addAttribute("q", q);
        return "users/list";
    }

    @GetMapping("/new")
    public String create(HttpSession session, RedirectAttributes redirectAttributes, Model model) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (!model.containsAttribute("userForm")) {
            model.addAttribute("userForm", new UserForm());
        }
        model.addAttribute("roles", Role.values());
        model.addAttribute("pageTitle", "Create user");
        model.addAttribute("formAction", "/users");
        return "users/form";
    }

    @PostMapping
    public String store(@Valid @ModelAttribute("userForm") UserForm form, BindingResult result, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (form.getPassword() == null || form.getPassword().isBlank() || form.getPassword().length() < 6) {
            result.rejectValue("password", "password.invalid", "Password must contain at least 6 characters");
        }
        if (form.getConfirmPassword() == null || !form.getConfirmPassword().equals(form.getPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match");
        }
        if (userService.existsByEmail(form.getEmail())) {
            result.rejectValue("email", "email.duplicate", "This email is already registered");
        }
        if (result.hasErrors()) {
            model.addAttribute("roles", Role.values());
            model.addAttribute("pageTitle", "Create user");
            model.addAttribute("formAction", "/users");
            return "users/form";
        }
        try {
            userService.create(form);
            redirectAttributes.addFlashAttribute("success", "User created successfully.");
            return "redirect:/users";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("roles", Role.values());
            model.addAttribute("pageTitle", "Create user");
            model.addAttribute("formAction", "/users");
            model.addAttribute("error", "Email is already used.");
            return "users/form";
        }
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes, Model model) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        model.addAttribute("user", userService.findById(id));
        return "users/details";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes, Model model) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (!model.containsAttribute("userForm")) {
            model.addAttribute("userForm", userService.toForm(userService.findById(id)));
        }
        model.addAttribute("roles", Role.values());
        model.addAttribute("pageTitle", "Edit user");
        model.addAttribute("formAction", "/users/" + id);
        return "users/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("userForm") UserForm form, BindingResult result, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (userService.emailBelongsToAnotherUser(form.getEmail(), id)) {
            result.rejectValue("email", "email.duplicate", "This email belongs to another account");
        }
        if (result.hasErrors()) {
            model.addAttribute("roles", Role.values());
            model.addAttribute("pageTitle", "Edit user");
            model.addAttribute("formAction", "/users/" + id);
            return "users/form";
        }
        userService.update(id, form);
        redirectAttributes.addFlashAttribute("success", "User updated successfully.");
        return "redirect:/users/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!requireAdmin(session, redirectAttributes)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        userService.delete(id);
        redirectAttributes.addFlashAttribute("success", "User deleted successfully.");
        return "redirect:/users";
    }

    private boolean requireAdmin(HttpSession session, RedirectAttributes redirectAttributes) {
        if (!authService.isAuthenticated(session)) {
            redirectAttributes.addFlashAttribute("error", "Please sign in to continue.");
            return false;
        }
        if (!authService.hasRole(session, Role.ADMIN)) {
            redirectAttributes.addFlashAttribute("error", "Admin access is required for that page.");
            return false;
        }
        return true;
    }
}
