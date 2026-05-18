package xakariya.localfix.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import xakariya.localfix.Entity.User;
import xakariya.localfix.dto.UserForm;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.LocationService;
import xakariya.localfix.service.UserService;

@Controller("localFixProfileController")
public class ProfileController {
    private final AuthService authService;
    private final UserService userService;
    private final LocationService locationService;

    public ProfileController(AuthService authService, UserService userService, LocationService locationService) {
        this.authService = authService;
        this.userService = userService;
        this.locationService = locationService;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        if (!authService.isAuthenticated(session)) {
            return "redirect:/login";
        }
        User user = userService.findById(authService.currentUser(session).getId());
        model.addAttribute("user", user);
        model.addAttribute("userForm", userService.toForm(user));
        model.addAttribute("location", locationService.findByUser(user));
        return "shared/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("userForm") UserForm form, BindingResult result, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!authService.isAuthenticated(session)) {
            return "redirect:/login";
        }
        User current = authService.currentUser(session);
        form.setRole(current.getRole());
        if (userService.emailBelongsToAnotherUser(form.getEmail(), current.getId())) {
            result.rejectValue("email", "email.duplicate", "This email belongs to another account");
        }
        if (result.hasErrors()) {
            User user = userService.findById(current.getId());
            model.addAttribute("user", user);
            model.addAttribute("location", locationService.findByUser(user));
            return "shared/profile";
        }
        User updated = userService.update(current.getId(), form);
        authService.login(session, updated);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully.");
        return "redirect:/profile";
    }

    @PostMapping("/profile/location")
    public String updateLocation(@RequestParam(required = false) String city,
                                 @RequestParam(required = false) String address,
                                 @RequestParam(required = false) Double latitude,
                                 @RequestParam(required = false) Double longitude,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (!authService.isAuthenticated(session)) {
            return "redirect:/login";
        }
        User user = userService.findById(authService.currentUser(session).getId());
        locationService.saveForUser(user, city, address, latitude, longitude);
        redirectAttributes.addFlashAttribute("success", "Location saved successfully.");
        return "redirect:/profile";
    }
}
