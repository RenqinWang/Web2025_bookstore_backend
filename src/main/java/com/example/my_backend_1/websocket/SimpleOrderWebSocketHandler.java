package com.example.my_backend_1.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SimpleOrderWebSocketHandler extends TextWebSocketHandler {

    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final Map<String, Set<WebSocketSession>> userIdToSessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        // 简单鉴权：从查询参数 user 读取用户标识，无则仅加入公共集合
        String userId = extractUserFromQuery(session);
        if (userId != null && !userId.isEmpty()) {
            userIdToSessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
        }
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // echo 简单回显，保持最小实现
        session.sendMessage(new TextMessage("echo: " + message.getPayload()));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        String userId = extractUserFromQuery(session);
        if (userId != null) {
            Set<WebSocketSession> set = userIdToSessions.get(userId);
            if (set != null) {
                set.remove(session);
                if (set.isEmpty()) {
                    userIdToSessions.remove(userId);
                }
            }
        }
    }

    public void broadcast(String content) {
        TextMessage textMessage = new TextMessage(content);
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException ignored) {
                }
            }
        }
    }

    public void sendToUser(String userId, String content) {
        Set<WebSocketSession> targetSessions = userIdToSessions.get(userId);
        if (targetSessions == null || targetSessions.isEmpty()) {
            return;
        }
        TextMessage textMessage = new TextMessage(content);
        for (WebSocketSession session : targetSessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException ignored) {
                }
            }
        }
    }

    private String extractUserFromQuery(WebSocketSession session) {
        // 期望链接形如 ws://host/api/ws?user=alice
        String query = session.getUri() != null ? session.getUri().getQuery() : null;
        if (query == null || query.isEmpty()) return null;
        String[] parts = query.split("&");
        for (String p : parts) {
            int idx = p.indexOf('=');
            if (idx > 0) {
                String key = p.substring(0, idx);
                String val = p.substring(idx + 1);
                if ("user".equals(key)) {
                    return val;
                }
            }
        }
        return null;
    }
}


