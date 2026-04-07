package com.example.controller;

import com.example.model.ChatSession;
import com.example.model.ConversationTurn;
import com.example.model.SessionInfo;
import com.example.model.VoiceRequest;
import com.example.model.VoiceResponse;
import com.example.service.CustomerServiceAIService;
import com.example.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * 智能语音客服 REST 控制器
 *
 * <p>API 端点概览：
 * <pre>
 *  POST   /api/voice/session/start          创建新会话
 *  DELETE /api/voice/session/{sessionId}    关闭会话
 *  GET    /api/voice/session/{sessionId}    查询会话信息
 *  GET    /api/voice/sessions               获取所有活跃会话列表
 *  POST   /api/voice/chat                   发送消息（阻塞式）
 *  GET    /api/voice/chat/stream            发送消息（流式 SSE）
 *  GET    /api/voice/session/{sessionId}/history  获取对话历史
 *  GET    /api/voice/health                 服务健康检查
 * </pre>
 */
@Slf4j
@RestController
@RequestMapping("/api/voice")
@RequiredArgsConstructor
public class VoiceServiceController {

    private final CustomerServiceAIService aiService;
    private final SessionService sessionService;

    // -----------------------------------------------------------------------
    // 会话管理
    // -----------------------------------------------------------------------

    /**
     * 创建新会话
     * <p>
     * POST /api/voice/session/start?userId=xxx
     */
    @PostMapping("/session/start")
    public ResponseEntity<SessionInfo> startSession(
            @RequestParam(required = false) String userId) {
        ChatSession session = sessionService.createSession(userId);
        return ResponseEntity.ok(SessionInfo.from(session));
    }

    /**
     * 关闭会话
     * <p>
     * DELETE /api/voice/session/{sessionId}
     */
    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> closeSession(
            @PathVariable String sessionId) {
        boolean success = sessionService.closeSession(sessionId);
        if (!success) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "status", "CLOSED",
                "message", "会话已关闭，感谢您的使用！"
        ));
    }

    /**
     * 查询会话信息
     * <p>
     * GET /api/voice/session/{sessionId}
     */
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<SessionInfo> getSession(@PathVariable String sessionId) {
        ChatSession session = sessionService.getSession(sessionId);
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(SessionInfo.from(session));
    }

    /**
     * 获取所有活跃会话列表
     * <p>
     * GET /api/voice/sessions
     */
    @GetMapping("/sessions")
    public ResponseEntity<List<SessionInfo>> listSessions() {
        return ResponseEntity.ok(sessionService.listActiveSessions());
    }

    // -----------------------------------------------------------------------
    // 对话接口
    // -----------------------------------------------------------------------

    /**
     * 阻塞式对话（模拟语音输入 → AI 处理 → 语音输出）
     *
     * <p>请求体示例：
     * <pre>
     * {
     *   "sessionId": "abc123",   // 可选，不传则自动创建
     *   "message": "我要查询订单",
     *   "userId": "user001"      // 可选
     * }
     * </pre>
     *
     * POST /api/voice/chat
     */
    @PostMapping("/chat")
    public ResponseEntity<VoiceResponse> chat(@RequestBody VoiceRequest request) {
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().body(
                    VoiceResponse.error(request.getSessionId(), "消息内容不能为空"));
        }

        ChatSession session = sessionService.getOrCreate(request.getSessionId(), request.getUserId());

        if (session.isClosed()) {
            return ResponseEntity.badRequest().body(
                    VoiceResponse.error(session.getSessionId(), "该会话已关闭，请重新开始会话。"));
        }

        VoiceResponse response = aiService.chat(session, request.getMessage());
        return ResponseEntity.ok(response);
    }

    /**
     * 流式对话（Server-Sent Events），适用于实时语音播放场景
     *
     * <p>使用方式：
     * GET /api/voice/chat/stream?message=xxx&sessionId=xxx&userId=xxx
     */
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(
            @RequestParam String message,
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false) String userId) {

        if (message == null || message.isBlank()) {
            return Flux.just("消息内容不能为空");
        }

        ChatSession session = sessionService.getOrCreate(sessionId, userId);

        if (session.isClosed()) {
            return Flux.just("该会话已关闭，请重新开始会话。");
        }

        return aiService.chatStream(session, message);
    }

    // -----------------------------------------------------------------------
    // 历史记录
    // -----------------------------------------------------------------------

    /**
     * 获取指定会话的对话历史
     * <p>
     * GET /api/voice/session/{sessionId}/history
     */
    @GetMapping("/session/{sessionId}/history")
    public ResponseEntity<List<ConversationTurn>> getHistory(@PathVariable String sessionId) {
        ChatSession session = sessionService.getSession(sessionId);
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(session.getHistory());
    }

    // -----------------------------------------------------------------------
    // 健康检查
    // -----------------------------------------------------------------------

    /**
     * 服务健康检查
     * <p>
     * GET /api/voice/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "智能语音客服系统",
                "model", "通义千问（qwen-turbo）",
                "activeSessions", sessionService.getActiveSessionCount()
        ));
    }
}