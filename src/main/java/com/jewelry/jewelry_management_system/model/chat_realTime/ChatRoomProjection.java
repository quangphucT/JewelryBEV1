package com.jewelry.jewelry_management_system.model.chat_realTime;

import com.jewelry.jewelry_management_system.entity.for_authentication.Role;

import java.time.LocalDateTime;

public interface ChatRoomProjection {
    String getRoomId();
    String getUserId();
    String getUsername();
    Role getRole();
    String getLastMessage();
    LocalDateTime getCreatedAt();
    int getUnreadCount();
}