package com.jewelry.jewelry_management_system.model.chat_realTime;

import com.jewelry.jewelry_management_system.entity.chat_realTime.MessageStatus;
import com.jewelry.jewelry_management_system.entity.for_authentication.Role;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ListMessageHistoryDTO {
    private UUID messageId;
    private UUID chatRoomId;
    private UUID senderId;

    private String senderName;
    private String senderAvatar;

    private String content;
    Role role;
    private MessageStatus status;
    private LocalDateTime createdAt;
}
