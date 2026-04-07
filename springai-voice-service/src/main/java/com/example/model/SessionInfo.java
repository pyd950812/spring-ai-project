package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 会话信息摘要（用于会话列表展示）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionInfo {

    private String sessionId;
    private String userId;
    private LocalDateTime createdAt;
    private LocalDateTime lastActiveAt;
    private int turnCount;
    private boolean closed;


    public static SessionInfo from(ChatSession session) {
        return SessionInfo.builder()
                .sessionId(session.getSessionId())
                .userId(session.getUserId())
                .createdAt(session.getCreatedAt())
                .lastActiveAt(session.getLastActiveAt())
                .turnCount(session.getTurnCount())
                .closed(session.isClosed())
                .build();
    }
}