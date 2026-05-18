package xakariya.localfix.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import xakariya.localfix.Entity.Message;
import xakariya.localfix.Entity.Provider;
import xakariya.localfix.Entity.User;
import xakariya.localfix.service.AuthService;
import xakariya.localfix.service.MessageService;
import xakariya.localfix.service.ProviderService;
import xakariya.localfix.service.UserService;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MessagingController {
    private final AuthService authService;
    private final ProviderService providerService;
    private final UserService userService;
    private final MessageService messageService;

    public MessagingController(AuthService authService, ProviderService providerService, UserService userService, MessageService messageService) {
        this.authService = authService;
        this.providerService = providerService;
        this.userService = userService;
        this.messageService = messageService;
    }

    @GetMapping("/messages")
    public String messages(@RequestParam(required = false) Long providerId,
                           @RequestParam(required = false) Long userId,
                           HttpSession session,
                           Model model) {
        if (!authService.isAuthenticated(session)) {
            return "redirect:/login";
        }
        User currentUser = authService.currentUser(session);
        Long selectedUserId = resolveSelectedUserId(providerId, userId, model);
        if (selectedUserId != null && selectedUserId.equals(currentUser.getId())) {
            selectedUserId = null;
        }

        List<Message> allUserMessages = messageService.findForUser(currentUser.getId());
        model.addAttribute("threads", buildThreads(currentUser.getId(), allUserMessages));

        if (selectedUserId == null) {
            model.addAttribute("activeThread", null);
            model.addAttribute("conversationMessages", List.of());
            return "messages/index";
        }

        List<Message> conversation = messageService.findConversation(currentUser.getId(), selectedUserId);
        User receiver = loadUser(selectedUserId);
        Provider receiverProvider = providerService.findByUserId(selectedUserId);
        model.addAttribute("activeThread", new ActiveThread(
                selectedUserId,
                receiver == null ? "User #" + selectedUserId : receiver.getFullName(),
                receiverProvider == null ? null : receiverProvider.getPricePerHour(),
                receiverProvider == null ? null : receiverProvider.getIsAvailable()
        ));
        model.addAttribute("conversationMessages", conversation.stream()
                .map(message -> new ConversationMessage(
                        currentUser.getId().equals(message.getIdSender()),
                        message.getContenu(),
                        message.getTime() == null ? "" : message.getTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                ))
                .toList());
        return "messages/index";
    }

    @PostMapping("/messages")
    public String sendMessage(@RequestParam Long recipientId,
                              @RequestParam String contenu,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        if (!authService.isAuthenticated(session)) {
            return "redirect:/login";
        }
        User currentUser = authService.currentUser(session);
        try {
            messageService.send(currentUser.getId(), recipientId, contenu);
            return "redirect:/messages?userId=" + recipientId;
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/messages?userId=" + recipientId;
        }
    }

    private Long resolveSelectedUserId(Long providerId, Long userId, Model model) {
        if (userId != null) {
            return userId;
        }
        if (providerId == null) {
            return null;
        }
        try {
            Provider provider = providerService.findById(providerId);
            return provider.getUser() == null ? null : provider.getUser().getId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return null;
        }
    }

    private List<ThreadPreview> buildThreads(Long currentUserId, List<Message> allUserMessages) {
        Map<Long, Message> latestMessagePerOtherUser = new LinkedHashMap<>();
        for (Message message : allUserMessages) {
            Long otherUserId = currentUserId.equals(message.getIdSender()) ? message.getIdReceiver() : message.getIdSender();
            latestMessagePerOtherUser.putIfAbsent(otherUserId, message);
        }

        return latestMessagePerOtherUser.entrySet().stream()
                .map(entry -> {
                    Long otherUserId = entry.getKey();
                    Message latestMessage = entry.getValue();
                    User otherUser = loadUser(otherUserId);
                    return new ThreadPreview(
                            otherUser == null ? "User #" + otherUserId : otherUser.getFullName(),
                            latestMessage.getContenu(),
                            "/messages?userId=" + otherUserId
                    );
                })
                .toList();
    }

    private User loadUser(Long userId) {
        try {
            return userService.findById(userId);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private record ThreadPreview(String title, String preview, String link) {}

    private record ActiveThread(Long recipientId, String providerName, Double pricePerHour, Boolean available) {}

    private record ConversationMessage(boolean mine, String contenu, String timeLabel) {}
}
