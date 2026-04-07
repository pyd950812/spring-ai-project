package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 客服会话，存储会话元数据和对话历史
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatSession {

    /** 会话 ID */
    private String sessionId;

    /** 用户 ID（可选） */
    private String userId;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 最后活跃时间 */
    private LocalDateTime lastActiveAt;

    /** 对话历史（用于展示，不用于 AI 记忆管理） */
    @Builder.Default
    private List<ConversationTurn> history = new ArrayList<>();

    /** 对话轮次计数 */
    @Builder.Default
    private AtomicInteger turnCount = new AtomicInteger(0);

    /** 会话是否已结束 */
    @Builder.Default
    private boolean closed = false;

    public int incrementTurn() {
        return turnCount.incrementAndGet();
    }

    public int getTurnCount() {
        return turnCount.get();
    }

    public void addTurn(ConversationTurn turn) {
        history.add(turn);
        lastActiveAt = LocalDateTime.now();
    }
}