package com.jewelry.jewelry_management_system.model.chat_realTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.w3c.dom.Text;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageRequest {
    private UUID roomId;
    private UUID senderId;
    private String content;
}
