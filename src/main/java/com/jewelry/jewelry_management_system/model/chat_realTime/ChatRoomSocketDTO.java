package com.jewelry.jewelry_management_system.model.chat_realTime;

import lombok.Data;

import java.util.UUID;
@Data
public class ChatRoomSocketDTO {
    private UUID messageId;
    private UUID roomId;
    private String username;
    private String lastMessage;
    private int unreadCount;
    private String avatar;
    private boolean online;
}