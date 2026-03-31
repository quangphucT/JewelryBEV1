package com.jewelry.jewelry_management_system.config;

import com.jewelry.jewelry_management_system.entity.for_authentication.Role;
import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import com.jewelry.jewelry_management_system.repository.Authentication.AuthenticationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Component
@RequiredArgsConstructor
public class WebSocketEventListener {
    @Autowired
    AuthenticationRepository authenticationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
//    private static final String ADMIN_ONLINE_KEY = "adminOnline";
//    private static final String ONLINE_CUSTOMERS_KEY = "onlineCustomers";

    @EventListener
    public void handleConnect(SessionConnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Map<String, Object> sessionAttrs = accessor.getSessionAttributes();
        if (sessionAttrs == null) return;
        String userIdStr = (String) sessionAttrs.get("userId");
        if (userIdStr == null) return;
        //  xoá lastOnline khi user online lại
        stringRedisTemplate.delete("lastOnline:" + userIdStr);
        UUID userId = UUID.fromString(userIdStr);
        User user = authenticationRepository.findUserById(userId);
        if (user.getRole() == Role.CUSTOMER) {
            stringRedisTemplate.opsForSet().add(RedisKeys.ONLINE_CUSTOMERS_KEY, userIdStr.toLowerCase());
            Map<String, Object> payload = new HashMap<>();
            payload.put("userId", userId);
            payload.put("online", true);
            messagingTemplate.convertAndSend("/topic/admin/customerStatus", (Object) payload);

        } else if (user.getRole() == Role.ADMIN) {
            stringRedisTemplate.opsForValue().set(RedisKeys.ADMIN_ONLINE_KEY, "true");
            // Lấy toàn bộ customer đang online
            Set<String> onlineCustomers = stringRedisTemplate.opsForSet().members(RedisKeys.ONLINE_CUSTOMERS_KEY);

            // Broadcast admin online cho tất cả customer đang online
            Map<String, Object> payload = new HashMap<>();
            payload.put("adminOnline", true);

            for (Object customerId : onlineCustomers) {
                messagingTemplate.convertAndSendToUser(
                        (String) customerId,
                        "/queue/customer/adminStatus",
                        payload
                );
            }
        }
    }

//    @MessageMapping("/admin.getOnlineCustomers")
//    public void getOnlineCustomers(SimpMessageHeaderAccessor accessor) {
//
//        Map<String, Object> sessionAttrs = accessor.getSessionAttributes();
//        String userIdStr = (String) sessionAttrs.get("userId");
//        System.out.println("UserIdStr:" + userIdStr);
//        Map<Object, Object> onlineCustomers =
//                stringRedisTemplate.opsForHash().entries(ONLINE_CUSTOMERS_KEY);
//
//        List<String> customerIds = new ArrayList<>();
//
//        for (Object key : onlineCustomers.keySet()) {
//            customerIds.add((String) key);
//        }
//
//        messagingTemplate.convertAndSendToUser(
//                userIdStr, // 🔥 dùng cái này thay vì principal
//                "/queue/admin.onlineCustomers",
//                customerIds
//        );
//    }
    // dùng cho trạng thái ban đầu
    @EventListener
    public void handleSubscribe(SessionSubscribeEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = accessor.getDestination();
        if (!"/user/queue/customer/adminStatus".equals(destination)) return;

        Map<String, Object> sessionAttrs = accessor.getSessionAttributes();
        String userIdStr = (String) sessionAttrs.get("userId");
        String adminOnline = stringRedisTemplate.opsForValue().get(RedisKeys.ADMIN_ONLINE_KEY);
        boolean isOnline = "true".equals(adminOnline);
        Map<String, Object> statusPayload = new HashMap<>();
        statusPayload.put("adminOnline", isOnline);
        if (!isOnline) {
            String lastOnline = stringRedisTemplate.opsForValue()
                    .get("lastOnline:admin");

            statusPayload.put("lastOnline", lastOnline);
        }

        messagingTemplate.convertAndSendToUser(userIdStr, "/queue/customer/adminStatus", statusPayload);
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Map<String, Object> sessionAttrs = accessor.getSessionAttributes();
        if (sessionAttrs == null) return;
        String userIdStr = (String) sessionAttrs.get("userId");
        if (userIdStr == null) return;
        UUID userId = UUID.fromString(userIdStr);
        String now = LocalDateTime.now().toString();
        User user = authenticationRepository.findUserById(userId);
        Map<String, Object> payload = new HashMap<>();
        if (user.getRole() == Role.ADMIN) {
            //  1. lưu lastOnline riêng cho admin
            stringRedisTemplate.opsForValue()
                    .set("lastOnline:admin", now, Duration.ofDays(7));
            // Admin offline
            stringRedisTemplate.delete(RedisKeys.ADMIN_ONLINE_KEY);
            // Broadcast cho tất cả customer
            payload.put("adminOnline", false);
            payload.put("lastOnline", now);
            messagingTemplate.convertAndSend("/topic/customer/adminStatus", (Object) payload);

        } else if (user.getRole() == Role.CUSTOMER) {
            String userKey = userIdStr.toLowerCase();
            //  1. lưu lastOnline cho customer
            stringRedisTemplate.opsForValue()
                    .set("lastOnline:" + userKey, now, Duration.ofDays(7));

            // Customer offline
            stringRedisTemplate.opsForSet().remove(RedisKeys.ONLINE_CUSTOMERS_KEY, userIdStr);
            // Broadcast cho admin
            payload.put("userId", userId);
            payload.put("online", false);
            payload.put("lastOnline", now);
            messagingTemplate.convertAndSend("/topic/admin/customerStatus", (Object) payload);
        }
    }

}