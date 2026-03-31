package com.jewelry.jewelry_management_system.api.chat_realTime;

import com.jewelry.jewelry_management_system.entity.chat_realTime.ChatRoom;
import com.jewelry.jewelry_management_system.model.chat_realTime.*;
import com.jewelry.jewelry_management_system.service.Chat.ChatService;
import com.jewelry.jewelry_management_system.service.RoomChat.RoomChatService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@CrossOrigin("*")
@SecurityRequirement(name = "api")
public class RoomAPI {
    @Autowired
    ChatService  chatService;
    @Autowired
    RoomChatService  roomChatService;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @GetMapping("/api/rooms/{roomId}/messages")
    public ResponseEntity<?> getMessages(
            @PathVariable UUID roomId,
            @RequestParam(required = false) String before,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ResponseEntity.ok(
                chatService.getListMessageHistory(roomId, before, limit)
        );
    }
    @PostMapping("/api/rooms/checking")
    public ResponseEntity<?> checkingRoom(@RequestParam UUID customerId) {
    CheckingRoomResponse res = roomChatService.checkingRoom(customerId);
        return ResponseEntity.ok(res);
    }
    @PostMapping("/api/rooms/creating")
    public ResponseEntity<?> creatingRoom(@RequestParam UUID customerId) {
        CreatingRoomResponse res = roomChatService.creatingRoom(customerId);
        return ResponseEntity.ok(res);
    }
    @PutMapping("/api/rooms/{roomId}/assign")
    public ResponseEntity<?> assignRoom(@PathVariable UUID roomId, @RequestParam UUID adminId) {
        ChatRoom cr = roomChatService.assignAdminToRoom(roomId, adminId);
        return ResponseEntity.ok(cr);
    }
    @GetMapping("/api/active_rooms")
    public ResponseEntity<?> getRooms(  @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "2") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ChatRoomDTO> res = roomChatService.getAllChatRooms(pageable);

        ActiveRoomsPaginationResponse<ChatRoomDTO> response = new ActiveRoomsPaginationResponse<>(
                res.getContent(),
                res.getNumber(),
                res.getSize(),
                res.getTotalElements(),
                res.getTotalPages()
        );
        return ResponseEntity.ok(response);
    }
}
