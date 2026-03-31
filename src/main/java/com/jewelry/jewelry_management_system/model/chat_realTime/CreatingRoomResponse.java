package com.jewelry.jewelry_management_system.model.chat_realTime;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;
@Data
public class CreatingRoomResponse {
    private UUID roomId;
    private UUID customerId;
    private UUID adminId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isNew;
}
