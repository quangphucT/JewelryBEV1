package com.jewelry.jewelry_management_system.service.Chat;

import com.jewelry.jewelry_management_system.entity.chat_realTime.Message;
import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import com.jewelry.jewelry_management_system.model.chat_realTime.ListMessageHistoryDTO;
import com.jewelry.jewelry_management_system.repository.Authentication.AuthenticationRepository;
import com.jewelry.jewelry_management_system.repository.chat_realtime.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChatService {
    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    AuthenticationRepository authenticationRepository;
    public List<ListMessageHistoryDTO> getListMessageHistory(UUID roomID, String before, int limit) {

        Pageable pageable = PageRequest.of(0, limit);
        List<Message> messages;

        if (before == null) {
            messages = messageRepository.findMessages(roomID, pageable);
        } else {
            LocalDateTime beforeTime = LocalDateTime.parse(before);
            messages = messageRepository.findMessagesBefore(roomID, beforeTime, pageable);
        }

        //  FIX N+1: load user 1 lần
        Set<UUID> userIds = messages.stream()
                .map(Message::getSenderId)
                .collect(Collectors.toSet());

        Map<UUID, User> userMap = authenticationRepository
                .findAllById(userIds)
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        //  Reverse lại để FE hiển thị từ cũ → mới
        Collections.reverse(messages);

        return messages.stream().map(message -> {
            User user = userMap.get(message.getSenderId());

            ListMessageHistoryDTO dto = new ListMessageHistoryDTO();
            dto.setSenderName(user.getFullName());
            dto.setSenderAvatar(user.getCustomerProfile() != null ? user.getCustomerProfile().getAvatarUrl() : null);
            dto.setMessageId(message.getId());
            dto.setChatRoomId(message.getChatRoomId());
            dto.setSenderId(message.getSenderId());
            dto.setContent(message.getContent());
            dto.setRole(user.getRole());
            dto.setStatus(message.getStatus());
            dto.setCreatedAt(message.getCreatedAt());

            return dto;
        }).toList();
    }
}
