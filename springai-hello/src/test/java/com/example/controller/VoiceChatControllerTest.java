package com.example.controller;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class VoiceChatControllerTest {

    @Test
    @DisplayName("能够注入 DashScopeChatModel 创建语音聊天控制器")
    void shouldCreateControllerWithDashScopeChatModel() {
        DashScopeChatModel dashScopeChatModel = mock(DashScopeChatModel.class);

        VoiceChatController controller = new VoiceChatController(dashScopeChatModel);

        assertThat(controller).isNotNull();
        System.out.println("\n========== DashScopeChatModel 注入验证 ==========");
        System.out.println("模型类型: " + DashScopeChatModel.class.getName());
        System.out.println("控制器创建: 成功");
        System.out.println("断言验证: 通过");
    }
}
