package xakariya.localfix.controller;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import xakariya.localfix.Entity.Role;
import xakariya.localfix.Entity.User;
import xakariya.localfix.dto.LoginForm;
import xakariya.localfix.dto.UserForm;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.ProviderService;
import xakariya.localfix.service.UserService;

import java.util.List;

@Controller
public class AuthController {
    private final AuthService authService;
    private final UserService userService;
    private final ProviderService providerService;

    public AuthController(AuthService authService, UserService userService, ProviderService providerService) {
        this.authService = authService;
        this.userService = userService;
        this.providerService = providerService;
    }

    @GetMapping("/login")
    public String login(Model model, HttpSession session) {
        if (authService.isAuthenticated(session)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginForm());
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginForm") LoginForm form, BindingResult result, HttpSession session, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "auth/login";
        }
        try {
            User user = authService.authenticate(form.getEmail(), form.getPassword());
            authService.login(session, user);
            redirectAttributes.addFlashAttribute("success", "Welcome back, " + user.getFullName() + ".");
            return "redirect:" + authService.dashboardPath(user);
        } catch (IllegalArgumentException ex) {
            result.reject("login.invalid", ex.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String register(Model model, HttpSession session) {
        if (authService.isAuthenticated(session)) {
            return "redirect:" + authService.dashboardPath(authService.currentUser(session));
        }
        if (!model.containsAttribute("userForm")) {
            model.addAttribute("userForm", new UserForm());
        }
        model.addAttribute("roles", List.of(Role.CLIENT, Role.PROVIDER));
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("userForm") UserForm form, BindingResult result, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (form.getPassword() == null || form.getPassword().isBlank() || form.getPassword().length() < 6) {
            result.rejectValue("password", "password.invalid", "Password must contain at least 6 characters");
        }
        if (form.getConfirmPassword() == null || !form.getConfirmPassword().equals(form.getPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match");
        }
        if (userService.existsByEmail(form.getEmail())) {
            result.rejectValue("email", "email.duplicate", "This email is already registered");
        }
        if (form.getRole() == Role.ADMIN) {
            result.rejectValue("role", "role.invalid", "Admin accounts must be created by an existing admin");
        }
        if (result.hasErrors()) {
            model.addAttribute("roles", List.of(Role.CLIENT, Role.PROVIDER));
            return "auth/register";
        }
        try {
            User user = userService.create(form);
            if (user.getRole() == Role.PROVIDER) {
                providerService.ensureProfileForUser(user.getId());
            }
            authService.login(session, user);
            redirectAttributes.addFlashAttribute("success", "Account created successfully.");
            return "redirect:" + authService.dashboardPath(user);
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("roles", List.of(Role.CLIENT, Role.PROVIDER));
            model.addAttribute("error", "Email is already used by another account.");
            return "auth/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        authService.logout(session);
        redirectAttributes.addFlashAttribute("success", "You have been signed out.");
        return "redirect:/login";
    }
}
