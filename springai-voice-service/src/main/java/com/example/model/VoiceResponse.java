package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 客服对话响应（最终会转成语音 TTS 播放给用户）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoiceResponse {

    /** 会话 ID */
    private String sessionId;

    /** AI 响应文本（模拟 TTS 输出内容） */
    private String message;

    /** 识别到的用户意图 */
    private IntentType intent;

    /** 响应时间戳 */
    private LocalDateTime timestamp;

    /** 当前对话轮次 */
    private int turnCount;

    /** 是否需要转接人工客服 */
    private boolean needTransfer;

    /** 响应状态 */
    private String status;

    public static VoiceResponse success(String sessionId, String message, IntentType intent, int turnCount) {
        return VoiceResponse.builder()
                .sessionId(sessionId)
                .message(message)
                .intent(intent)
                .timestamp(LocalDateTime.now())
                .turnCount(turnCount)
                .needTransfer(intent == IntentType.TRANSFER_HUMAN)
                .status("SUCCESS")
                .build();
    }

    public static VoiceResponse error(String sessionId, String errorMessage) {
        return VoiceResponse.builder()
                .sessionId(sessionId)
                .message(errorMessage)
                .intent(IntentType.OTHER)
                .timestamp(LocalDateTime.now())
                .turnCount(1)
                .needTransfer(false)
                .status("ERROR")
                .build();
    }
}