package com.example.my_backend_1.config;

import com.example.my_backend_1.websocket.SimpleOrderWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final SimpleOrderWebSocketHandler simpleOrderWebSocketHandler;

    public WebSocketConfig(SimpleOrderWebSocketHandler simpleOrderWebSocketHandler) {
        this.simpleOrderWebSocketHandler = simpleOrderWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(simpleOrderWebSocketHandler, "/ws")
                .setAllowedOriginPatterns("*");
    }
}


