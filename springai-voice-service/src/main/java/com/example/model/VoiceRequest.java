package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客服对话请求（模拟语音输入转文本后的请求体）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoiceRequest {

    /**
     * 会话 ID，首次调用时可不传，系统自动创建
     */
    private String sessionId;

    /**
     * 用户消息（模拟语音识别 ASR 转换后的文本）
     */
    private String message;

    /**
     * 用户 ID（可选，用于标识用户）
     */
    private String userId;
}