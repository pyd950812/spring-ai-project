package com.example.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movie")
public class MovieController {

    record MovieRecommendation(
            String title,
            String director,
            int year,
            String genre,
            String reason
    ) {}


    record BookSummary(String title, String author, String oneLinerSummary) {}


    @GetMapping("/list")
    public List<BookSummary> list() {
        return chatClient.prompt()
                .user("列出 5 本经典的 Java 技术书籍")
                .call()
                .entity(new ParameterizedTypeReference<List<BookSummary>>() {});
    }
    private final ChatClient chatClient;

    public MovieController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/recommend")
    public MovieRecommendation recommend() {
        return chatClient.prompt()
                .user("推荐一部经典科幻电影")
                .call()
                .entity(MovieRecommendation.class);
    }


    record SkillLevel(String name, String level) {}

    record ResumeAnalysis(
            String name,
            String email,
            String summary,
            List<SkillLevel> technicalSkills,
            List<String> workHistory,
            String overallAssessment
    ) {}

    record ResumeRequest(String content) {}

    @PostMapping("/analyze")
    public ResumeAnalysis analyze(@RequestBody ResumeRequest request) {
        return chatClient.prompt()
                .system("你是一个专业的HR，帮助分析候选人简历。字段为空时填null，技能等级只能是：入门/熟练/精通。")
                .user("分析这份简历：\n" + request.content())
                .call()
                .entity(ResumeAnalysis.class);
    }
}