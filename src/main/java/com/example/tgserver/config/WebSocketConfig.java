package com.example.tgserver.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Префикс для сообщений от сервера к клиенту (рассылка)
        config.enableSimpleBroker("/topic", "/queue");
        // Префикс для сообщений от клиента к серверу (отправка)
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Точка подключения WebSocket, клиенты будут стучаться сюда
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*"); // в учебном проекте разрешим все источники
        // .withSockJS() // можно включить, если нужен fallback
    }
}
