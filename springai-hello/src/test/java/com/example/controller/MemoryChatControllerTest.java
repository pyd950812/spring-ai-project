package com.example.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MemoryChatControllerTest {

    @Mock
    private ChatModel chatModel;

    private MemoryChatController controller;

    @BeforeEach
    void setUp() {
        controller = new MemoryChatController(ChatClient.builder(chatModel));
    }

    @Test
    @Order(1)
    @DisplayName("首次对话：发送系统消息和用户消息，并返回模型结果")
    void shouldReturnModelResponseAndSendSystemAndUserMessages() {
        when(chatModel.call(any(Prompt.class))).thenReturn(response("Spring AI 是一个 AI 应用框架"));

        String result = controller.chat("Spring AI 是什么？", "conversation-1");

        assertThat(result).isEqualTo("Spring AI 是一个 AI 应用框架");

        ArgumentCaptor<Prompt> promptCaptor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(promptCaptor.capture());

        List<Message> messages = promptCaptor.getValue().getInstructions();
        assertThat(messages)
                .anySatisfy(message -> {
                    assertThat(message.getMessageType()).isEqualTo(MessageType.SYSTEM);
                    assertThat(message.getText()).isEqualTo("你是一个 Java 技术助手");
                })
                .anySatisfy(message -> {
                    assertThat(message.getMessageType()).isEqualTo(MessageType.USER);
                    assertThat(message.getText()).isEqualTo("Spring AI 是什么？");
                });

        printVerification("首次对话", "conversation-1", "Spring AI 是什么？", result, messages);
    }

    @Test
    @Order(2)
    @DisplayName("同一会话：第二次请求能够读取第一次对话记录")
    void shouldRememberPreviousMessagesInSameConversation() {
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(response("你好，小明"), response("你叫小明"));

        String firstResult = controller.chat("我叫小明", "same-conversation");
        String result = controller.chat("我叫什么？", "same-conversation");

        assertThat(result).isEqualTo("你叫小明");

        ArgumentCaptor<Prompt> promptCaptor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel, times(2)).call(promptCaptor.capture());

        List<Message> firstPromptMessages = promptCaptor.getAllValues().get(0).getInstructions();
        List<Message> secondPromptMessages = promptCaptor.getAllValues().get(1).getInstructions();
        List<String> secondPromptContents = secondPromptMessages
                .stream()
                .map(Message::getText)
                .toList();

        assertThat(secondPromptContents)
                .contains("我叫小明", "你好，小明", "我叫什么？");

        printVerification("同一会话 - 第一次请求", "same-conversation", "我叫小明", firstResult,
                firstPromptMessages);
        printVerification("同一会话 - 第二次请求", "same-conversation", "我叫什么？", result,
                secondPromptMessages);
    }

    @Test
    @Order(3)
    @DisplayName("不同会话：历史消息不会相互泄漏")
    void shouldIsolateMessagesFromDifferentConversations() {
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(response("已记住 A 的秘密"), response("我不知道"));

        String conversationAResult = controller.chat("A 的秘密是 123", "conversation-a");
        String conversationBResult = controller.chat("A 的秘密是什么？", "conversation-b");

        ArgumentCaptor<Prompt> promptCaptor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel, times(2)).call(promptCaptor.capture());

        List<Message> conversationAMessages = promptCaptor.getAllValues().get(0).getInstructions();
        List<Message> conversationBMessages = promptCaptor.getAllValues().get(1).getInstructions();
        List<String> conversationBContents = conversationBMessages
                .stream()
                .map(Message::getText)
                .toList();

        assertThat(conversationBContents)
                .contains("A 的秘密是什么？")
                .doesNotContain("A 的秘密是 123", "已记住 A 的秘密");

        printVerification("会话隔离 - 会话 A", "conversation-a", "A 的秘密是 123",
                conversationAResult, conversationAMessages);
        printVerification("会话隔离 - 会话 B", "conversation-b", "A 的秘密是什么？",
                conversationBResult, conversationBMessages);
    }

    @Test
    @Order(4)
    @DisplayName("消息窗口：只向模型发送最近 10 条历史消息")
    void shouldOnlyLoadTheLatestTenMemoryMessages() {
        when(chatModel.call(any(Prompt.class))).thenAnswer(invocation -> response("模型回复"));

        for (int i = 1; i <= 6; i++) {
            controller.chat("第 " + i + " 个问题", "limited-conversation");
        }
        String result = controller.chat("最后一个问题", "limited-conversation");

        ArgumentCaptor<Prompt> promptCaptor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel, times(7)).call(promptCaptor.capture());

        List<Message> lastPromptMessages = promptCaptor.getAllValues().get(6).getInstructions();
        List<String> lastPromptContents = lastPromptMessages
                .stream()
                .map(Message::getText)
                .toList();

        assertThat(lastPromptContents)
                .doesNotContain("第 1 个问题")
                .contains("第 2 个问题", "第 6 个问题", "最后一个问题");

        printVerification("最近 10 条消息窗口", "limited-conversation", "最后一个问题", result,
                lastPromptMessages);
    }

    private void printVerification(String testCase, String conversationId, String input,
                                   String output, List<Message> messages) {
        System.out.printf("%n========== %s ==========%n", testCase);
        System.out.println("conversationId: " + conversationId);
        System.out.println("用户输入: " + input);
        System.out.println("模型返回: " + output);
        System.out.println("最终发送给模型的消息:");
        for (int i = 0; i < messages.size(); i++) {
            Message message = messages.get(i);
            System.out.printf("  %02d. %-9s | %s%n", i + 1, message.getMessageType(), message.getText());
        }
        System.out.println("断言验证: 通过");
    }

    private ChatResponse response(String content) {
        return new ChatResponse(List.of(new Generation(new AssistantMessage(content))));
    }
}
