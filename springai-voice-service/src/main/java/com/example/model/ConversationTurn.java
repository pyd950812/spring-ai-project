package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 单轮对话记录
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationTurn {

    /** 角色：user / assistant */
    private String role;

    /** 消息内容 */
    private String content;

    /** 意图（仅用户消息有） */
    private IntentType intent;

    /** 时间戳 */
    private LocalDateTime timestamp;
}