package com.jewelry.jewelry_management_system.model.chat_realTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomChatDTO {
    private UUID roomId;

    private UUID customerId;

    private String customerName;

    private String lastMessage;

    private int unreadCount;
}
