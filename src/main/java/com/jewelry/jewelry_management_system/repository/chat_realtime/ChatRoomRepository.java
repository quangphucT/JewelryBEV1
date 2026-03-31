package com.jewelry.jewelry_management_system.repository.chat_realtime;

import com.jewelry.jewelry_management_system.entity.chat_realTime.ChatRoom;
import com.jewelry.jewelry_management_system.model.chat_realTime.ChatRoomProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, UUID> {
   Optional<ChatRoom> findByCustomerId(UUID customerId);
    @Query(value = """
SELECT 
    cr.id AS roomId,
    cr.customer_id AS userId,
    u.full_name AS username,
    u.role AS role,

    lm.content AS lastMessage,
    lm.created_at AS createdAt,

    (
        SELECT COUNT(*)
        FROM messages m
        WHERE m.chat_room_id = cr.id
          AND m.sender_id = cr.customer_id
          AND m.status <> 'SEEN'
    ) AS unreadCount

FROM chat_rooms cr
JOIN accounts u ON u.id = cr.customer_id
JOIN messages lm ON lm.id = (
    SELECT TOP 1 m2.id
    FROM messages m2
    WHERE m2.chat_room_id = cr.id
    ORDER BY m2.created_at DESC
)

ORDER BY lm.created_at DESC
OFFSET :#{#pageable.offset} ROWS
FETCH NEXT :#{#pageable.pageSize} ROWS ONLY
""",
            countQuery = "SELECT COUNT(*) FROM chat_rooms",
            nativeQuery = true)
    Page<ChatRoomProjection> getChatRoomsDashboard(Pageable pageable);


}
