package com.example.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class TextToSpeechControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new TextToSpeechController()).build();
    }

    @Test
    @DisplayName("v3 模型拒绝 v2 音色")
    void shouldRejectV2VoiceForV3Model() throws Exception {
        mockMvc.perform(get("/api/tts/synthesize-custom")
                        .param("text", "你好")
                        .param("voice", "longxiaochun_v2")
                        .param("speed", "1.0"))
                .andExpect(status().isBadRequest());

        printVerification("v2 音色版本不匹配", "longxiaochun_v2", "1.0", 400);
    }

    @Test
    @DisplayName("voice 必须使用音色参数值")
    void shouldRejectChineseVoiceName() throws Exception {
        mockMvc.perform(get("/api/tts/synthesize-custom")
                        .param("text", "你好")
                        .param("voice", "龙安阳")
                        .param("speed", "1.0"))
                .andExpect(status().isBadRequest());

        printVerification("中文音色名称无效", "龙安阳", "1.0", 400);
    }

    @Test
    @DisplayName("语速必须在 0.5 到 2.0 之间")
    void shouldRejectSpeedOutsideSupportedRange() throws Exception {
        mockMvc.perform(get("/api/tts/synthesize-custom")
                        .param("text", "你好")
                        .param("voice", "longanyang")
                        .param("speed", "2.5"))
                .andExpect(status().isBadRequest());

        printVerification("语速越界", "longanyang", "2.5", 400);
    }

    private void printVerification(String testCase, String voice, String speed, int expectedStatus) {
        System.out.printf("%n========== %s ==========%n", testCase);
        System.out.println("model: cosyvoice-v3-flash");
        System.out.println("voice: " + voice);
        System.out.println("speed: " + speed);
        System.out.println("预期 HTTP 状态: " + expectedStatus);
        System.out.println("断言验证: 通过");
    }
}
