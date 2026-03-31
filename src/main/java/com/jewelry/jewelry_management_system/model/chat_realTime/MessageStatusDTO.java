package com.jewelry.jewelry_management_system.model.chat_realTime;

import com.jewelry.jewelry_management_system.entity.chat_realTime.MessageStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Data
public class MessageStatusDTO {
    private UUID chatRoomId;
    private String content;
    private LocalDateTime createdAt;
    private UUID messageId;
    private UUID senderId;
    private MessageStatus status;


}
