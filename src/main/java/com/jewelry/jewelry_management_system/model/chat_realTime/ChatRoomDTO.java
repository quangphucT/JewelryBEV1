package com.jewelry.jewelry_management_system.model.chat_realTime;

import com.jewelry.jewelry_management_system.entity.for_authentication.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRoomDTO {
    private UUID roomId;
    private UUID userId;
    private String username;
    Role role;
    private String lastMessage;
    private int unreadCount;
    private Boolean online;
}
