package com.jewelry.jewelry_management_system.entity.chat_realTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private UUID chatRoomId;
    private UUID senderId;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String content;
    @Enumerated(EnumType.STRING)
    private MessageStatus status;
    private LocalDateTime createdAt;
}
