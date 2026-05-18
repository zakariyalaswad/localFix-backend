package xakariya.localfix.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import xakariya.localfix.dto.ReviewForm;
import xakariya.localfix.service.ProviderService;
import xakariya.localfix.service.ReviewService;
import xakariya.localfix.service.UserService;

@Controller
@RequestMapping("/reviews")
public class ReviewController {
    private final ReviewService reviewService;
    private final UserService userService;
    private final ProviderService providerService;

    public ReviewController(ReviewService reviewService, UserService userService, ProviderService providerService) {
        this.reviewService = reviewService;
        this.userService = userService;
        this.providerService = providerService;
    }

    @GetMapping
    public String index(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("reviews", reviewService.search(q));
        model.addAttribute("q", q);
        return "reviews/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        if (!model.containsAttribute("reviewForm")) {
            model.addAttribute("reviewForm", new ReviewForm());
        }
        addFormData(model, "Create review", "/reviews");
        return "reviews/form";
    }

    @PostMapping
    public String store(@Valid @ModelAttribute("reviewForm") ReviewForm form, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addFormData(model, "Create review", "/reviews");
            return "reviews/form";
        }
        reviewService.create(form);
        redirectAttributes.addFlashAttribute("success", "Review created successfully.");
        return "redirect:/reviews";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model) {
        model.addAttribute("review", reviewService.findById(id));
        return "reviews/details";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("reviewForm")) {
            model.addAttribute("reviewForm", reviewService.toForm(reviewService.findById(id)));
        }
        addFormData(model, "Edit review", "/reviews/" + id);
        return "reviews/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("reviewForm") ReviewForm form, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addFormData(model, "Edit review", "/reviews/" + id);
            return "reviews/form";
        }
        reviewService.update(id, form);
        redirectAttributes.addFlashAttribute("success", "Review updated successfully.");
        return "redirect:/reviews/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        reviewService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Review deleted successfully.");
        return "redirect:/reviews";
    }

    private void addFormData(Model model, String title, String formAction) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("formAction", formAction);
        model.addAttribute("users", userService.findAll());
        model.addAttribute("providers", providerService.findAll());
    }
}
