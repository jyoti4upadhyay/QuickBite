package com.quickbite.delivery.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configures the STOMP WebSocket message broker used for
 * pushing live GPS location updates from delivery agents to customers.
 *
 * Connection flow:
 *   1. Client (customer browser) connects via SockJS: ws://host:8087/ws
 *   2. Client subscribes to: /topic/location/{orderId}
 *   3. Agent's app calls POST /api/v1/delivery/agents/{agentId}/location/{orderId}
 *   4. DeliveryServiceImpl calls messagingTemplate.convertAndSend("/topic/location/{orderId}", payload)
 *   5. Customer's browser receives real-time GPS coordinates
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // In-memory broker for /topic/** — for production swap to RabbitMQ STOMP plugin
        registry.enableSimpleBroker("/topic", "/queue");

        // Prefix for messages FROM clients TO server (not used for GPS push, but kept for chat use cases)
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry
            // WebSocket endpoint — clients connect to this
            .addEndpoint("/ws")
            // SockJS fallback for browsers that don't support native WebSocket
            .withSockJS()
            // Allow all origins (restrict to your frontend domain in production)
            .setInterceptors();
    }
}
