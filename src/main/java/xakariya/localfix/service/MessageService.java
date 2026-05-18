package xakariya.localfix.service;

import xakariya.localfix.Entity.Message;

import java.util.List;

public interface MessageService {
    Message send(Long senderId, Long receiverId, String contenu);
    List<Message> findForUser(Long userId);
    List<Message> findConversation(Long firstUserId, Long secondUserId);
}
