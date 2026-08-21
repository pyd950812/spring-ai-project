package com.example.controller;

import com.alibaba.dashscope.audio.ttsv2.SpeechSynthesisParam;
import com.alibaba.dashscope.audio.ttsv2.SpeechSynthesizer;
import com.alibaba.dashscope.utils.Constants;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

@RestController
@RequestMapping("/api/tts")
public class TextToSpeechController {

    private static final String MODEL = "cosyvoice-v3-flash";
    private static final String DEFAULT_VOICE = "longanyang";

    // @Value("${spring.ai.dashscope.api-key}")
    // private String apiKey;

    /**
     * 基础合成：文字转语音，返回 mp3 字节流，同时保存到当前目录
     */
    @GetMapping(value = "/synthesize", produces = "audio/mpeg")
    public ResponseEntity<byte[]> synthesize(@RequestParam String text) throws Exception {
        Constants.baseWebsocketApiUrl = "wss://dashscope.aliyuncs.com/api-ws/v1/inference";

        SpeechSynthesisParam param = SpeechSynthesisParam.builder()
                .apiKey("sk-ws-H.EYDEXPR.87MC.MEUCIEz5goSE14mWHlS-bFX7TIRiXAP2OcGzx2N50oVB5O9BAiEA7h_rm3R1xJyBGk03QxUbNHR9Qg9B1VoGgRKyWdEZisA")
                .model(MODEL)
                .voice(DEFAULT_VOICE)
                .build();

        SpeechSynthesizer synthesizer = new SpeechSynthesizer(param, null);
        ByteBuffer audio = callAndClose(synthesizer, text);

        byte[] audioBytes = readAudio(audio, synthesizer, DEFAULT_VOICE);

        // 保存到项目根目录（Spring Boot 运行时工作目录）
        Files.write(Path.of("speech.mp3"), audioBytes);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"speech.mp3\"")
                .body(audioBytes);
    }

    /**
     * 自定义参数：指定音色和语速
     */
    @GetMapping(value = "/synthesize-custom", produces = "audio/mpeg")
    public ResponseEntity<byte[]> synthesizeCustom(
            @RequestParam String text,
            @RequestParam(defaultValue = "longanyang") String voice,
            @RequestParam(defaultValue = "1.0") float speed) throws Exception {

        String normalizedVoice = validateVoice(voice);
        validateSpeed(speed);

        Constants.baseWebsocketApiUrl = "wss://dashscope.aliyuncs.com/api-ws/v1/inference";

        SpeechSynthesisParam param = SpeechSynthesisParam.builder()
                .apiKey("sk-ws-H.EYDEXPR.87MC.MEUCIEz5goSE14mWHlS-bFX7TIRiXAP2OcGzx2N50oVB5O9BAiEA7h_rm3R1xJyBGk03QxUbNHR9Qg9B1VoGgRKyWdEZisA")
                .model(MODEL)
                .voice(normalizedVoice)
                .speechRate(speed)   // 语速：0.5（慢）- 2.0（快），1.0 正常
                .build();

        SpeechSynthesizer synthesizer = new SpeechSynthesizer(param, null);
        ByteBuffer audio = callAndClose(synthesizer, text);

        byte[] audioBytes = readAudio(audio, synthesizer, normalizedVoice);
        Files.write(Path.of("speech-custom.mp3"), audioBytes);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(audioBytes);
    }

    private static ByteBuffer callAndClose(SpeechSynthesizer synthesizer, String text) {
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "text 不能为空");
        }

        try {
            return synthesizer.call(text);
        } finally {
            if (synthesizer.getDuplexApi() != null) {
                synthesizer.getDuplexApi().close(1000, "bye");
            }
        }
    }

    private static byte[] readAudio(ByteBuffer audio, SpeechSynthesizer synthesizer, String voice) {
        if (audio == null || !audio.hasRemaining()) {
            String requestId = synthesizer.getLastRequestId();
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "DashScope 语音合成失败：请确认音色 " + voice
                            + " 与模型 " + MODEL + " 匹配，requestId=" + requestId);
        }

        ByteBuffer readableAudio = audio.slice();
        byte[] audioBytes = new byte[readableAudio.remaining()];
        readableAudio.get(audioBytes);
        return audioBytes;
    }

    private static String validateVoice(String voice) {
        String normalizedVoice = voice == null ? DEFAULT_VOICE : voice.trim();
        if (normalizedVoice.isEmpty()) {
            return DEFAULT_VOICE;
        }

        String lowerCaseVoice = normalizedVoice.toLowerCase(Locale.ROOT);
        if (lowerCaseVoice.endsWith("_v2")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "当前模型是 " + MODEL + "，不能使用 v2 音色：" + normalizedVoice);
        }
        if (!normalizedVoice.matches("[A-Za-z0-9_-]{1,128}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "voice 必须使用音色参数值，例如 longanyang，不能填写中文音色名称");
        }
        return normalizedVoice;
    }

    private static void validateSpeed(float speed) {
        if (!Float.isFinite(speed) || speed < 0.5f || speed > 2.0f) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "speed 必须在 0.5 到 2.0 之间");
        }
    }
}
