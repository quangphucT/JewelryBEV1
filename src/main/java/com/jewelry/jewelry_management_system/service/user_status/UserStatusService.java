package com.jewelry.jewelry_management_system.service.user_status;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserStatusService {
    private final Map<UUID, Boolean> onlineUsers = new ConcurrentHashMap<>();

    public void setOnline(UUID userId) {
        onlineUsers.put(userId, true);
    }

    public void setOffline(UUID userId) {
        onlineUsers.remove(userId);
    }

    public boolean isOnline(UUID userId) {
        return onlineUsers.containsKey(userId);
    }

    public Map<UUID, Boolean> getAll() {
        return onlineUsers;
    }
}
