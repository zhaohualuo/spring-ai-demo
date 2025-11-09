package com.example.spring_ai_demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/prompt")
public class PromptController {

    private final ChatClient chatClient;

    public PromptController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/simple/chat")
    public String chat(String question) {
        return chatClient.prompt()
                .user(question)  // 用户提问
                .call()          // 调用AI
                .content();      // 获取回答
    }

    @GetMapping("/expert/chat")
    public String expertChat(String question) {
        return chatClient.prompt()
                .system("你是一位资深的Java开发专家，用简单易懂的方式回答技术问题。")
                .user(question)
                .call()
                .content();
    }

    @GetMapping("/template/chat")
    public String templateChat(String name, String topic) {
        // 创建模板
        String template = "为{name}用故事的方式讲解{topic}，故事要生动有趣。";

        // 设置变量
        Map<String, Object> variables = Map.of(
                "name", name,
                "topic", topic
        );

        // 生成提示词
        PromptTemplate promptTemplate = new PromptTemplate(template);
        Prompt prompt = promptTemplate.create(variables);

        return chatClient.prompt(prompt).call().content();
    }
}
