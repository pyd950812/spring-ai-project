package com.example.service;

import com.example.model.ChatSession;
import com.example.model.ConversationTurn;
import com.example.model.IntentType;
import com.example.model.VoiceResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 智能语音客服 AI 核心服务
 * <p>
 * 基于 Spring AI Alibaba（通义千问 / DashScope）实现：
 * - 多轮对话记忆（InMemoryChatMemory + MessageChatMemoryAdvisor）
 * - 意图识别（通过 AI 返回结构化标签解析）
 * - 流式响应
 * - 转接人工判断
 */
@Slf4j
@Service
public class CustomerServiceAIService {

    /** 用于从 AI 回复中提取意图标签，格式：[INTENT:ORDER_QUERY] */
    private static final Pattern INTENT_PATTERN = Pattern.compile("\\[INTENT:(\\w+)]");

    /** 共享的内存存储，按 conversationId 隔离各会话记忆 */
    private final InMemoryChatMemory chatMemory = new InMemoryChatMemory();

    private final ChatClient chatClient;

    public CustomerServiceAIService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * 阻塞式对话（适用于普通请求）
     *
     * @param session 当前会话
     * @param userMessage 用户消息
     * @return 包含意图和回复的响应对象
     */
    public VoiceResponse chat(ChatSession session, String userMessage) {
        String sessionId = session.getSessionId();
        log.info("[{}] 用户说: {}", sessionId, userMessage);


        // 记录用户消息到会话历史（展示用）
        session.addTurn(ConversationTurn.builder()
                .role("user")
                .content(userMessage)
                .timestamp(LocalDateTime.now())
                .build());

        try {
            // 调用 AI，每个 session 独立记忆（使用 sessionId 作为 conversationId）
            String rawReply = chatClient.prompt()
                    .user(userMessage)
                    .advisors(new MessageChatMemoryAdvisor(chatMemory, sessionId, 20))
                    .call()
                    .content();

            // 解析意图标签
            IntentType intent = extractIntent(rawReply);
            // 清洗掉意图标签，保留干净的回复文本
            String cleanReply = rawReply.replaceAll("\\[INTENT:\\w+]\\s*", "").trim();

            log.info("[{}] AI 回复 (意图={}): {}", sessionId, intent, cleanReply);

            // 记录 AI 回复到会话历史
            session.addTurn(ConversationTurn.builder()
                    .role("assistant")
                    .content(cleanReply)
                    .intent(intent)
                    .timestamp(LocalDateTime.now())
                    .build());

            int turn = session.incrementTurn();
            return VoiceResponse.success(sessionId, cleanReply, intent, turn);

        } catch (Exception e) {
            log.error("[{}] AI 调用失败: {}", sessionId, e.getMessage(), e);
            return VoiceResponse.error(sessionId, "非常抱歉，系统暂时出现问题，请稍后再试或拨打人工热线。");
        }
    }

    /**
     * 流式对话（适用于 SSE 实时推送）
     * <p>
     * 流式场景下意图在首个 chunk 解析，适合长回答场景。
     *
     * @param session     当前会话
     * @param userMessage 用户消息
     * @return Flux<String> 流式文本片段
     */
    public Flux<String> chatStream(ChatSession session, String userMessage) {
        String sessionId = session.getSessionId();
        log.info("[{}] 用户(流式): {}", sessionId, userMessage);

        session.addTurn(ConversationTurn.builder()
                .role("user")
                .content(userMessage)
                .timestamp(LocalDateTime.now())
                .build());

        // 收集完整回复用于历史记录
        StringBuilder fullReply = new StringBuilder();

        return chatClient.prompt()
                .user(userMessage)
                .advisors(new MessageChatMemoryAdvisor(chatMemory, sessionId, 20))
                .stream()
                .content()
                .doOnNext(chunk -> {
                    fullReply.append(chunk);
                })
                .doOnComplete(() -> {
                    String raw = fullReply.toString();
                    IntentType intent = extractIntent(raw);
                    String clean = raw.replaceAll("\\[INTENT:\\w+]\\s*", "").trim();
                    session.addTurn(ConversationTurn.builder()
                            .role("assistant")
                            .content(clean)
                            .intent(intent)
                            .timestamp(LocalDateTime.now())
                            .build());
                    session.incrementTurn();
                    log.info("[{}] 流式回复完成 (意图={})", sessionId, intent);
                })
                // 清洗意图标签后推送给客户端
                .map(chunk -> chunk.replaceAll("\\[INTENT:\\w+]\\s*", ""))
                .doOnError(e -> log.error("[{}] 流式调用失败: {}", sessionId, e.getMessage()));
    }

    /**
     * 从 AI 原始回复中提取意图标签
     * <p>
     * 要求 AI 在回复开头添加 [INTENT:XXX] 标记
     */
    private IntentType extractIntent(String rawReply) {
        if (rawReply == null) return IntentType.OTHER;
        Matcher matcher = INTENT_PATTERN.matcher(rawReply);
        if (matcher.find()) {
            return IntentType.fromTag(matcher.group(1));
        }
        return IntentType.OTHER;
    }
}