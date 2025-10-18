package com.example.my_backend_1.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Collections;
import java.util.Set;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SimpleOrderWebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(SimpleOrderWebSocketHandler.class);
    
    // private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet(); // 不再需要这个全局集合，除非你有广播给所有匿名用户的需求
    private final Map<String, Set<WebSocketSession>> userIdToSessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = extractUserFromQuery(session);
        String sessionId = session.getId();
        
        logger.info("WebSocket连接建立 - SessionId: {}, UserId: {}, RemoteAddress: {}", 
                   sessionId, userId, session.getRemoteAddress());
        
        if (userId != null && !userId.isEmpty()) {
            // 修正点 1: 将 userId 存入 session 的 attributes 中
            // 这是最关键的一步，它将用户身份和会话本身绑定在一起。
            session.getAttributes().put("user", userId);

            // 将会话添加到该用户的会话集合中
            userIdToSessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
            
            int userSessionCount = userIdToSessions.get(userId).size();
            int totalUsers = userIdToSessions.size();
            int totalSessions = userIdToSessions.values().stream().mapToInt(Set::size).sum();
            
            logger.info("用户会话统计 - UserId: {}, 该用户会话数: {}, 总用户数: {}, 总会话数: {}", 
                       userId, userSessionCount, totalUsers, totalSessions);
        } else {
            logger.warn("WebSocket连接建立但未提供用户标识 - SessionId: {}", sessionId);
        }
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        session.sendMessage(new TextMessage("echo: " + message.getPayload()));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // 修正点 2: 直接从 session attributes 中获取 userId
        // 这比重新解析 URI 更快、更可靠，因为它读取的是内存中的状态。
        final String userId = (String) session.getAttributes().get("user");
        String sessionId = session.getId();
        
        logger.info("WebSocket连接关闭 - SessionId: {}, UserId: {}, CloseStatus: {}", 
                   sessionId, userId, status);

        if (userId != null && !userId.isEmpty()) {
            Set<WebSocketSession> userSessions = userIdToSessions.get(userId);
            if (userSessions != null) {
                // 从该用户的会话集合中移除当前会话
                userSessions.remove(session);
                
                int remainingSessions = userSessions.size();
                int totalUsers = userIdToSessions.size();
                int totalSessions = userIdToSessions.values().stream().mapToInt(Set::size).sum();
                
                logger.info("用户会话统计 - UserId: {}, 剩余会话数: {}, 总用户数: {}, 总会话数: {}", 
                           userId, remainingSessions, totalUsers, totalSessions);

                // 如果该用户已无任何活动会话，则从 map 中移除该用户条目，防止内存泄漏
                if (userSessions.isEmpty()) {
                    userIdToSessions.remove(userId);
                    logger.info("用户已无活跃会话，从会话映射中移除 - UserId: {}", userId);
                }
            }
        } else {
            logger.warn("WebSocket连接关闭但未找到用户标识 - SessionId: {}", sessionId);
        }
    }

    public void sendToUser(String userId, String content) {
        Set<WebSocketSession> targetSessions = userIdToSessions.get(userId);
        if (targetSessions == null || targetSessions.isEmpty()) {
            logger.warn("尝试向用户发送消息但用户无活跃会话 - UserId: {}", userId);
            return;
        }
        
        TextMessage textMessage = new TextMessage(content);
        int successCount = 0;
        int failCount = 0;
        
        // 为了防止在遍历时集合被修改，可以创建一个副本
        for (WebSocketSession session : Set.copyOf(targetSessions)) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                    successCount++;
                } catch (IOException e) {
                    failCount++;
                    logger.error("向用户发送消息失败 - UserId: {}, SessionId: {}, Error: {}", 
                                userId, session.getId(), e.getMessage());
                    // 在这里也可以加入清理逻辑，如果发送失败，说明连接可能已失效
                }
            } else {
                failCount++;
                logger.warn("尝试向已关闭的会话发送消息 - UserId: {}, SessionId: {}", 
                           userId, session.getId());
            }
        }
        
        logger.info("用户消息发送完成 - UserId: {}, 成功: {}, 失败: {}, 总会话数: {}", 
                   userId, successCount, failCount, targetSessions.size());
    }

    private String extractUserFromQuery(WebSocketSession session) {
        String query = session.getUri() != null ? session.getUri().getQuery() : null;
        if (query == null || query.isEmpty()) {
            logger.debug("WebSocket连接未提供查询参数 - SessionId: {}", session.getId());
            return null;
        }
        
        for (String param : query.split("&")) {
            String[] pair = param.split("=");
            if (pair.length > 1 && "user".equals(pair[0])) {
                // Spring Boot 会自动处理 URL 解码，但手动处理更安全
                try {
                    String userId = java.net.URLDecoder.decode(pair[1], "UTF-8");
                    logger.debug("从查询参数中提取用户标识 - SessionId: {}, UserId: {}", session.getId(), userId);
                    return userId;
                } catch (java.io.UnsupportedEncodingException e) {
                    logger.warn("URL解码失败，使用原始值 - SessionId: {}, RawValue: {}", session.getId(), pair[1]);
                    return pair[1];
                }
            }
        }
        
        logger.debug("查询参数中未找到user字段 - SessionId: {}, Query: {}", session.getId(), query);
        return null;
    }
}