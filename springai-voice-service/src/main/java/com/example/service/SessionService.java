package com.example.service;

import com.example.model.ChatSession;
import com.example.model.SessionInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 会话管理服务
 * <p>
 * 负责客服会话的创建、查询、关闭及自动清理。
 * 使用内存存储（生产环境可替换为 Redis）。
 */
@Slf4j
@Service
public class SessionService {

    /** 活跃会话存储，key=sessionId */
    private final Map<String, ChatSession> sessions = new ConcurrentHashMap<>();

    /**
     * 创建新会话
     *
     * @param userId 用户 ID（可为 null）
     * @return 新建的会话
     */
    public ChatSession createSession(String userId) {
        String sessionId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        ChatSession session = ChatSession.builder()
                .sessionId(sessionId)
                .userId(userId)
                .createdAt(LocalDateTime.now())
                .lastActiveAt(LocalDateTime.now())
                .build();
        sessions.put(sessionId, session);
        log.info("新建客服会话: sessionId={}, userId={}", sessionId, userId);
        return session;
    }

    /**
     * 获取会话，不存在时自动创建
     */
    public ChatSession getOrCreate(String sessionId, String userId) {
        if (sessionId == null || sessionId.isBlank()) {
            return createSession(userId);
        }
        return sessions.computeIfAbsent(sessionId, id -> {
            log.info("会话不存在，自动创建: sessionId={}", id);
            return ChatSession.builder()
                    .sessionId(id)
                    .userId(userId)
                    .createdAt(LocalDateTime.now())
                    .lastActiveAt(LocalDateTime.now())
                    .build();
        });
    }

    /**
     * 获取会话（不存在返回 null）
     */
    public ChatSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    /**
     * 关闭会话
     */
    public boolean closeSession(String sessionId) {
        ChatSession session = sessions.get(sessionId);
        if (session == null) {
            return false;
        }
        session.setClosed(true);
        log.info("关闭客服会话: sessionId={}, 共 {} 轮对话", sessionId, session.getTurnCount());
        return true;
    }

    /**
     * 删除会话（关闭后可调用清理）
     */
    public boolean removeSession(String sessionId) {
        return sessions.remove(sessionId) != null;
    }

    /**
     * 获取所有活跃会话摘要
     */
    public List<SessionInfo> listActiveSessions() {
        return sessions.values().stream()
                .filter(s -> !s.isClosed())
                .map(SessionInfo::from)
                .collect(Collectors.toList());
    }

    /**
     * 获取所有会话摘要（包含已关闭的）
     */
    public List<SessionInfo> listAllSessions() {
        return sessions.values().stream()
                .map(SessionInfo::from)
                .collect(Collectors.toList());
    }

    public int getActiveSessionCount() {
        return (int) sessions.values().stream().filter(s -> !s.isClosed()).count();
    }
}