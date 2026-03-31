package com.jewelry.jewelry_management_system.api.chat_realTime;

import com.jewelry.jewelry_management_system.config.RedisKeys;
import com.jewelry.jewelry_management_system.entity.chat_realTime.Message;
import com.jewelry.jewelry_management_system.entity.chat_realTime.MessageStatus;
import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import com.jewelry.jewelry_management_system.model.chat_realTime.ChatMessageRequest;
import com.jewelry.jewelry_management_system.model.chat_realTime.ChatRoomSocketDTO;
import com.jewelry.jewelry_management_system.model.chat_realTime.MessageStatusDTO;
import com.jewelry.jewelry_management_system.repository.Authentication.AuthenticationRepository;
import com.jewelry.jewelry_management_system.repository.chat_realtime.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@CrossOrigin("*")
public class ChatAPI {
    @Autowired
     SimpMessagingTemplate messagingTemplate;
    @Autowired
    MessageRepository messageRepository;
    @Autowired
    AuthenticationRepository authenticationRepository;
    @Autowired
    StringRedisTemplate stringRedisTemplate;

    private boolean isAdminOnline() {
        String status = stringRedisTemplate.opsForValue().get("adminOnline");
        return "true".equals(status);
    }
    public boolean isCustomerOnline(UUID userId) {
        return Boolean.TRUE.equals(
                stringRedisTemplate.opsForSet()
                        .isMember(RedisKeys.ONLINE_CUSTOMERS_KEY, userId.toString().toLowerCase())
        );
    }
    // API send message
    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessageRequest dto) {
        Message message = new Message();
        message.setChatRoomId(dto.getRoomId());
        User user = authenticationRepository.findUserById(dto.getSenderId());
        message.setSenderId(dto.getSenderId());
        message.setContent(dto.getContent());
        if (isAdminOnline()) {
            message.setStatus(MessageStatus.DELIVERED);
        } else {
            message.setStatus(MessageStatus.SENT);
        }
        message.setCreatedAt(LocalDateTime.now());
        messageRepository.save(message);

        MessageStatusDTO messageStatusDTO = new MessageStatusDTO();
        messageStatusDTO.setStatus(message.getStatus());
        messageStatusDTO.setCreatedAt(LocalDateTime.now());
        messageStatusDTO.setMessageId(message.getId());
        messageStatusDTO.setChatRoomId(dto.getRoomId());
        messageStatusDTO.setContent(dto.getContent());
        messageStatusDTO.setSenderId(dto.getSenderId());

        // gửi message
        messagingTemplate.convertAndSend(
                "/topic/chat/" + dto.getRoomId(),
                messageStatusDTO
        );
        //  TẠO DATA CHO SIDEBAR
        ChatRoomSocketDTO socketDTO = new ChatRoomSocketDTO();
        socketDTO.setMessageId(message.getId());
        socketDTO.setRoomId(dto.getRoomId());
        socketDTO.setUsername(user.getFullName()); //  lấy tên tại đây
        socketDTO.setLastMessage(message.getContent());
        socketDTO.setUnreadCount(1);
        socketDTO.setAvatar(user.getCustomerProfile().getAvatarUrl());
        boolean isOnline;

        if (user.getRole().name().equals("ADMIN")) {
            isOnline = isAdminOnline();
        } else {
            isOnline = isCustomerOnline(user.getId());
        }

        socketDTO.setOnline(isOnline);

        // gửi cho dashboard admin
        messagingTemplate.convertAndSend(
                "/topic/admin",
                socketDTO
        );
    }
    @MessageMapping("/chat.delivered")
    public void delivered(Map<String, String> payload) {
        UUID messageId = UUID.fromString(payload.get("messageId"));

        Message message = messageRepository.findById(messageId).orElseThrow();
        message.setStatus(MessageStatus.DELIVERED);

        messageRepository.save(message);
        MessageStatusDTO messageStatusDTO =  new MessageStatusDTO();
        messageStatusDTO.setChatRoomId(message.getChatRoomId());
        messageStatusDTO.setContent(message.getContent());
        messageStatusDTO.setCreatedAt(message.getCreatedAt());
        messageStatusDTO.setMessageId(message.getId());
        messageStatusDTO.setSenderId(message.getSenderId());
        messageStatusDTO.setStatus(message.getStatus());
        messagingTemplate.convertAndSend(
                "/topic/chat/status/" + message.getChatRoomId(),
                messageStatusDTO
        );
    }
    // dùng để backlog khi admin offline -> chuyển các tin nhắn đang status sent thành status delivered
    @MessageMapping("/chat.delivered.all")
    public void deliveredAll() {
        List<Message> messages = messageRepository
                .findAllByStatus(MessageStatus.SENT);
        for (Message m : messages) {
            m.setStatus(MessageStatus.DELIVERED);
        }
        messageRepository.saveAll(messages);
        // gửi lại cho từng room
        Map<UUID, List<MessageStatusDTO>> grouped = messages.stream()
                .map(m -> {
                    MessageStatusDTO dto = new MessageStatusDTO();
                    dto.setMessageId(m.getId());
                    dto.setChatRoomId(m.getChatRoomId());
                    dto.setSenderId(m.getSenderId());
                    dto.setContent(m.getContent());
                    dto.setStatus(m.getStatus());
                    dto.setCreatedAt(m.getCreatedAt());
                    return dto;
                })
                .collect(Collectors.groupingBy(MessageStatusDTO::getChatRoomId));

        grouped.forEach((roomId, msgs) -> {
            messagingTemplate.convertAndSend(
                    "/topic/chat/status/" + roomId,
                    msgs
            );
        });
    }
    @MessageMapping("/chat.seen")
    public void seen(Map<String, String> payload) {
        UUID roomId = UUID.fromString(payload.get("roomId"));
        UUID currentUserId = UUID.fromString(payload.get("userId"));
        List<Message> messages = messageRepository
                .findByChatRoomIdAndSenderIdNotAndStatusNot(roomId, currentUserId, MessageStatus.SEEN);

        for (Message m : messages) {
            m.setStatus(MessageStatus.SEEN);
        }

        messageRepository.saveAll(messages);

        messagingTemplate.convertAndSend(
                "/topic/chat/status/" + roomId,
                messages
        );
    }
}
