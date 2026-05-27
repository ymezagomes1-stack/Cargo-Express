package com.example.guias.config;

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
        // Habilitar un broker simple en memoria.
        // /topic será usado para que los clientes se suscriban y escuchen la ubicación.
        config.enableSimpleBroker("/topic");
        
        // Prefijo para los mensajes que van del cliente al servidor (emisor al servidor).
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint al que se conectarán los clientes WebSocket (repartidor y cliente de rastreo).
        registry.addEndpoint("/ws-tracking")
                .setAllowedOriginPatterns("*") // Permitir cualquier origen (ideal para mobile web/Flutter)
                .withSockJS(); // Fallback para navegadores o clientes que no soporten WebSockets nativos
    }
}
