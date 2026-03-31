package com.jewelry.jewelry_management_system.service.RoomChat;

import com.jewelry.jewelry_management_system.entity.chat_realTime.ChatRoom;
import com.jewelry.jewelry_management_system.model.chat_realTime.ChatRoomDTO;
import com.jewelry.jewelry_management_system.model.chat_realTime.ChatRoomProjection;
import com.jewelry.jewelry_management_system.model.chat_realTime.CheckingRoomResponse;
import com.jewelry.jewelry_management_system.model.chat_realTime.CreatingRoomResponse;
import com.jewelry.jewelry_management_system.repository.Authentication.AuthenticationRepository;
import com.jewelry.jewelry_management_system.repository.chat_realtime.ChatRoomRepository;
import com.jewelry.jewelry_management_system.repository.chat_realtime.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class RoomChatService {
    @Autowired
    ChatRoomRepository chatRoomRepository;
    @Autowired
    MessageRepository messageRepository;
    @Autowired
    AuthenticationRepository authenticationRepository;
    @Autowired
    StringRedisTemplate stringRedisTemplate;
    public CheckingRoomResponse checkingRoom(UUID customerId) {
        Optional<ChatRoom> roomOpt = chatRoomRepository.findByCustomerId(customerId);
        CheckingRoomResponse res = new CheckingRoomResponse();
        if (roomOpt.isPresent()) {
            ChatRoom room = roomOpt.get();
            res.setRoomId(room.getId());
            res.setCustomerId(room.getCustomerId());
            res.setAdminId(room.getAdminId());
            res.setCreatedAt(room.getCreatedAt());
            res.setUpdatedAt(room.getUpdatedAt());
            return res;
        }else{
            res.setRoomId(null);
            res.setCustomerId(customerId);
        }
       return res;
    }
    public CreatingRoomResponse creatingRoom(UUID customerId) {
        Optional<ChatRoom> roomOpt = chatRoomRepository.findByCustomerId(customerId);
        ChatRoom room;
        boolean isNew = false;
        if (roomOpt.isPresent()) {
            room = roomOpt.get();
        }else{
            room = new ChatRoom();
            room.setCustomerId(customerId);
            room.setCreatedAt(LocalDateTime.now());
            room.setUpdatedAt(LocalDateTime.now());
            room = chatRoomRepository.save(room);
            isNew = true;
        }
        CreatingRoomResponse res = new CreatingRoomResponse();
        res.setRoomId(room.getId());
        res.setCustomerId(room.getCustomerId());
        res.setAdminId(room.getAdminId());
        res.setCreatedAt(room.getCreatedAt());
        res.setUpdatedAt(room.getUpdatedAt());
        res.setNew(isNew);
        return res;
    }

    public ChatRoom assignAdminToRoom(UUID adminId, UUID roomId) {
             ChatRoom room = chatRoomRepository.findById(roomId).orElseThrow();
             room.setAdminId(adminId);
             return  chatRoomRepository.save(room);
    }

    // B1.Lấy data
    // B2. Gom userId
    // pineline redis
    // map DTO + mergeOnline

    public Page<ChatRoomDTO> getAllChatRooms(Pageable pageable) {
        // Lấy lên danh sách
        Page<ChatRoomProjection> data = chatRoomRepository.getChatRoomsDashboard(pageable);
        List<ChatRoomProjection> list = data.getContent();
        // gom userIds
        List<String> userIds = list.stream()
                .map(ChatRoomProjection::getUserId)
                .toList();
        // pineline redis
        var serializer = stringRedisTemplate.getStringSerializer();
        byte[] key = serializer.serialize("onlineCustomers");

        List<Object> results = stringRedisTemplate.executePipelined(
                (RedisCallback<Object>) connection -> {
                    for (String userId : userIds) {
                        String normalized = userId.toLowerCase();
                        connection.sIsMember(
                                key,
                                serializer.serialize(normalized)
                        );
                    }
                    return null;
                }
        );
        // map kết quả
        Map<String, Boolean> onlineMap = new HashMap<>();

        for (int i = 0; i < userIds.size(); i++) {
            onlineMap.put(userIds.get(i), (Boolean) results.get(i));
        }

        List<ChatRoomDTO> dtoList = list.stream().map(item -> {
            ChatRoomDTO dto = new ChatRoomDTO();

            dto.setRoomId(UUID.fromString(item.getRoomId()));
            dto.setUserId(UUID.fromString(item.getUserId()));
            dto.setUsername(item.getUsername());
            dto.setRole(item.getRole());
            dto.setLastMessage(item.getLastMessage());
            dto.setUnreadCount(item.getUnreadCount());
            //  quan trọng nhất
            dto.setOnline(
                    onlineMap.getOrDefault(item.getUserId(), false)
            );

            return dto;
        }).toList();

        return new PageImpl<>(dtoList, pageable, data.getTotalElements());
    }
}
