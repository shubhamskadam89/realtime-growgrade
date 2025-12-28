package com.spring.boot.realtimebackend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS(); // ✅ THIS LINE
    }


    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Client → Server
        registry.setApplicationDestinationPrefixes("/app");

        // Server → Client
        registry.enableSimpleBroker("/topic");
    }
}
