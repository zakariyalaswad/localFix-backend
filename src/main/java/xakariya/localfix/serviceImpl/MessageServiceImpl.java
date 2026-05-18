package xakariya.localfix.serviceImpl;

import org.springframework.stereotype.Service;
import xakariya.localfix.Entity.Message;
import xakariya.localfix.Repositories.MessageRepository;
import xakariya.localfix.Repositories.UserRepository;
import xakariya.localfix.service.MessageService;

import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public MessageServiceImpl(MessageRepository messageRepository, UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Message send(Long senderId, Long receiverId, String contenu) {
        if (senderId == null || receiverId == null) {
            throw new IllegalArgumentException("Sender and receiver are required.");
        }
        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException("You cannot send a message to yourself.");
        }
        if (contenu == null || contenu.isBlank()) {
            throw new IllegalArgumentException("Message content is required.");
        }
        if (!userRepository.existsById(senderId) || !userRepository.existsById(receiverId)) {
            throw new IllegalArgumentException("Sender or receiver account was not found.");
        }
        Message message = new Message();
        message.setIdSender(senderId);
        message.setIdReceiver(receiverId);
        message.setContenu(contenu.trim());
        return messageRepository.save(message);
    }

    @Override
    public List<Message> findForUser(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return messageRepository.findAllForUser(userId);
    }

    @Override
    public List<Message> findConversation(Long firstUserId, Long secondUserId) {
        if (firstUserId == null || secondUserId == null) {
            return List.of();
        }
        return messageRepository.findConversation(firstUserId, secondUserId);
    }
}
