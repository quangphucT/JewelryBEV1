package com.jewelry.jewelry_management_system.config;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

@Component
public class WebSocketInterceptor implements ChannelInterceptor {

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String userId = accessor.getFirstNativeHeader("userId");

            if (accessor.getSessionAttributes() == null) {
                accessor.setSessionAttributes(new java.util.HashMap<>());
            }

            if (userId != null) {
                accessor.getSessionAttributes().put("userId", userId);

                // QUAN TRỌNG: set Principal
                accessor.setUser(new java.security.Principal() {
                    @Override
                    public String getName() {
                        return userId;
                    }
                });
                System.out.println("Set userId: " + userId);
            }
        }
        return message;
    }
}