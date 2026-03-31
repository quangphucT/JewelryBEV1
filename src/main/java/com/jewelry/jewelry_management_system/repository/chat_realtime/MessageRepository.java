package com.jewelry.jewelry_management_system.repository.chat_realtime;

import com.jewelry.jewelry_management_system.entity.chat_realTime.Message;
import com.jewelry.jewelry_management_system.entity.chat_realTime.MessageStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
public interface MessageRepository extends JpaRepository<Message, UUID> {
    List<Message> findByChatRoomIdOrderByCreatedAtAsc(UUID chatRoomId);
    List<Message> findByChatRoomIdAndSenderIdNotAndStatusNot(UUID chatRoomId,UUID senderId, MessageStatus status);
    List<Message> findAllByStatus(MessageStatus status);

    @Query("""
    SELECT m FROM Message m
    WHERE m.chatRoomId = :roomId
    ORDER BY m.createdAt DESC
""")
    List<Message> findMessages(
            @Param("roomId") UUID roomId,
            Pageable pageable
    );
    @Query("""
    SELECT m FROM Message m
    WHERE m.chatRoomId = :roomId
      AND m.createdAt < :before
    ORDER BY m.createdAt DESC
""")
    List<Message> findMessagesBefore(
            @Param("roomId") UUID roomId,
            @Param("before") LocalDateTime before,
            Pageable pageable
    );
}

